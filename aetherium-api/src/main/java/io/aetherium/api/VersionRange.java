package io.aetherium.api;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Small, deterministic version-range evaluator.
 * Supports *, exact versions, comparator intersections, caret (^) and tilde (~) ranges.
 */
public final class VersionRange {
    private enum Operator { LT, LTE, GT, GTE, EQ }

    private record Constraint(Operator operator, SemanticVersion version) {
        boolean accepts(SemanticVersion candidate) {
            int comparison = candidate.compareTo(version);
            return switch (operator) {
                case LT -> comparison < 0;
                case LTE -> comparison <= 0;
                case GT -> comparison > 0;
                case GTE -> comparison >= 0;
                case EQ -> comparison == 0;
            };
        }
    }

    private final boolean any;
    private final List<Constraint> constraints;

    private VersionRange(boolean any, List<Constraint> constraints) {
        this.any = any;
        this.constraints = List.copyOf(constraints);
    }

    public static VersionRange parse(String expression) {
        Objects.requireNonNull(expression, "version range");
        String value = expression.trim();
        if (value.equals("*")) return new VersionRange(true, List.of());
        if (value.isEmpty()) throw new IllegalArgumentException("Version range must not be blank");

        String[] tokens = value.split("[ ,]+");
        List<Constraint> constraints = new ArrayList<>();
        for (String token : tokens) {
            if (token.isBlank()) continue;
            if (token.startsWith("^") || token.startsWith("~")) {
                SemanticVersion base = SemanticVersion.parse(token.substring(1));
                constraints.add(new Constraint(Operator.GTE, base));
                SemanticVersion upper;
                if (token.charAt(0) == '~') {
                    upper = new SemanticVersion(base.major(), base.minor() + 1, 0);
                } else if (base.major() > 0) {
                    upper = new SemanticVersion(base.major() + 1, 0, 0);
                } else if (base.minor() > 0) {
                    upper = new SemanticVersion(0, base.minor() + 1, 0);
                } else {
                    upper = new SemanticVersion(0, 0, base.patch() + 1);
                }
                constraints.add(new Constraint(Operator.LT, upper));
                continue;
            }

            Operator operator = Operator.EQ;
            String version = token;
            if (token.startsWith(">=")) {
                operator = Operator.GTE;
                version = token.substring(2);
            } else if (token.startsWith("<=")) {
                operator = Operator.LTE;
                version = token.substring(2);
            } else if (token.startsWith(">")) {
                operator = Operator.GT;
                version = token.substring(1);
            } else if (token.startsWith("<")) {
                operator = Operator.LT;
                version = token.substring(1);
            } else if (token.startsWith("=")) {
                version = token.substring(1);
            }
            constraints.add(new Constraint(operator, SemanticVersion.parse(version)));
        }
        if (constraints.isEmpty()) throw new IllegalArgumentException("Invalid version range: " + expression);
        return new VersionRange(false, constraints);
    }

    public boolean includes(String version) {
        return includes(SemanticVersion.parse(version));
    }

    public boolean includes(SemanticVersion version) {
        return any || constraints.stream().allMatch(constraint -> constraint.accepts(version));
    }

    @Override
    public String toString() {
        return any ? "*" : constraints.toString();
    }
}
