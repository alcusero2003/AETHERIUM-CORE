# Multi-account GitHub setup

This guide defines how AETHERIUM projects hosted under more than one GitHub owner
(user accounts or organizations) join one ecosystem without moving repositories.

## 1. Core rule

A GitHub owner is an administrative location, not a project category. Any owner
may host Paper plugins, Fabric client/server mods, tools, libraries and passive
resource packs. Never infer trust, platform, compatibility or capabilities from
the owner name, repository name or GitHub URL.

Every project must carry its own `aetherium-project.yml` manifest. Its stable
`id`, `type`, `version`, supported platforms, Core compatibility range,
dependencies and declared capabilities are the source of project identity.
The manifest is metadata; it does not grant permissions or cause code to load.

## 2. Recommended ownership layout

- Keep existing repositories under their current owner unless there is a
  deliberate reason to transfer them.
- New repositories may be created under another personal account or under an
  optional AETHERIUM GitHub organization.
- Use an organization as a shared administrative home only if desired. It is
  not a technical requirement and does not need to own every repository.
- Keep each repository independently buildable and versioned. Cross-repository
  integration happens through published APIs, manifests and compatible
  protocols, not by assuming a shared GitHub owner.

Example (illustrative; owners can differ):

| Owner | Repositories | Role |
| --- | --- | --- |
| Personal account A | AETHERIUM-CORE, AETHERIUM-AI, existing projects | Existing ecosystem foundations |
| Personal account B | New plugins, mods, tools and packs | Additional development space |
| Optional AETHERIUM organization | Shared SDKs, templates or selected canonical projects | Shared administration |

## 3. Granting access across accounts

For a private repository, the owner must explicitly grant access to the people
or automation that need it. Prefer, in order:

1. A GitHub App installed only on the required repositories, with the minimum
   permissions needed (for example, Contents: read and Pull requests: read/write
   only when automation must open PRs).
2. A collaborator or team with the minimum repository role needed.
3. A fine-grained personal access token only for a narrowly scoped manual
   workflow when the first two options are not practical.

Do not put personal access tokens, private keys or provider API keys in source
code, manifests, client mods, resource packs, build logs or committed workflow
files. Store CI credentials as protected repository or organization secrets.
Never share one account's password or token with another account.

Public repositories can be read without cross-account membership. Writing,
creating branches, opening PRs and accessing private repositories still require
the corresponding GitHub permissions.

## 4. How projects connect at runtime

1. A plugin, mod or tool starts independently.
2. It reads its own manifest and validates its declared metadata.
3. It detects AETHERIUM-CORE and/or AETHERIUM-AI through the platform adapter
   or optional API boundary.
4. It negotiates API and protocol compatibility.
5. It enables only the integrations whose required versions and capabilities
   are available. Missing or incompatible integrations produce a clear
   diagnostic; essential standalone functionality remains available.
6. The server remains authoritative for server-side actions. A client mod
   cannot grant itself server permissions.

Resource packs remain passive assets. Their manifests can describe pack
identity, version and compatibility, but packs never execute code or AI tools.

## 5. Registry and discovery

The universal manifest is the portable identity record for every project.
A future central catalog may index manifest locations, repository URLs and
release versions, but it must be treated as a discovery index, not as the
authority for permissions or runtime trust.

Do not assume CORE can enumerate every repository in every GitHub account.
Cross-account repository discovery requires an explicit catalog or an
authorized GitHub App installation on the relevant repositories. Runtime
compatibility must still be validated from the manifest and API contracts.

Recommended catalog entry fields:

- `projectId`: stable manifest ID
- `repository`: canonical HTTPS repository URL
- `manifestPath`: normally `aetherium-project.yml`
- `releaseVersion`: latest published version (informational)
- `owner`: GitHub owner/organization (administrative metadata only)

Catalog entries must not contain credentials, private tokens or secrets.

## 6. Safe change and release flow

- Work in a feature branch; do not develop directly on the stable branch.
- Open a PR in the repository that owns the project.
- Run that project's build and tests, then compatibility checks against the
  supported CORE/API versions.
- For shared contract changes, update the contract version and compatibility
  documentation, then migrate dependent projects through separate PRs.
- Publish immutable versioned releases only after CI and real platform tests
  pass. Do not silently replace an already published artifact.
- Keep a compatibility matrix of project ID, release version, required CORE
  range, API/protocol version and tested Minecraft/platform versions.

## 7. Current implementation boundary

The current CORE 0.2.0 work provides the universal manifest contract and
schema, version-aware module registration and initial Paper/Fabric transport.
It does not yet provide automatic cross-account repository discovery, a hosted
catalog service, automatic dependency installation or arbitrary JAR loading.
Those require separate, permission-scoped implementations and tests.

AETHERIUM-AI is a separate optional service layer. It does not replace CORE's
module registry, and projects must remain usable when AI is absent.
