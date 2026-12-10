package io.aetherium.api;
import java.util.Objects;
import java.util.logging.Logger;
/** Minimal shared context supplied to a module during lifecycle callbacks. */
public record ModuleContext(Logger logger) {
    public ModuleContext { Objects.requireNonNull(logger, "logger"); }
}
