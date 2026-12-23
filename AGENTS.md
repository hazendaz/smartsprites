# Repository Guidance for Coding Agents

## Project purpose

SmartSprites is a Java-based CSS sprite-generation engine for development and build-time use. It combines individual images into sprite assets and updates the corresponding CSS references. Generated CSS and sprite images should be tested, versioned, packaged, and deployed with the application.

This is a build tool, not a production runtime service or application-level image-generation API. Maven is the supported integration and execution mechanism.

## Architecture

- The core project in this repository provides the reusable SmartSprites implementation and public Java API.
- `smartsprites-maven-plugin`, maintained separately at https://github.com/hazendaz/smartsprites-maven-plugin, is the intended consumer-facing Maven integration.
- Applications consume the generated CSS and sprite assets; they do not normally use the core engine as a runtime service.

The core artifact remains independently publishable. Its Maven coordinates are `com.github.hazendaz:smartsprites`. The Maven plugin depends on this core artifact. Do not confuse the core library with a standalone application.

## Development conventions

- Java 11 is the compatibility baseline: the POM sets both `java.version` and `java.release.version` to `11`.
- Use Maven for builds. The Maven Wrapper is preferred:
  - Unix-like systems: `./mvnw`
  - Windows: `mvnw.cmd`
- The wrapper is configured for Maven 3.10.3. Do not require a globally installed Maven command.
- Follow the existing four-space indentation convention in Java and XML. The repository license header is SPDX BSD-3-Clause with Hazendaz copyright and original Stanisław Osiński attribution.
- Preserve package names such as `org.carrot2.labs.smartsprites`; this project has a long public API history.
- Preserve public classes, methods, signatures, and behavior unless a compatibility break is intentional and explicitly required.
- Prefer small, focused changes. Do not introduce Gradle or alternative build systems.
- Do not add dependencies or plugins without a compelling requirement. Use Java, Maven, or an existing dependency when it already provides the needed functionality.
- Keep changes to relevant files only.

## Testing

- Use JUnit Jupiter 6 through the normal Maven lifecycle, together with AssertJ and the repository's custom assertions under `org.carrot2.labs.test`.
- Existing tests include unit tests and fixture-based sprite generation tests under `src/test`.
- Add meaningful automated tests for behavior changes; retain strong assertions and do not weaken them to make a failing build pass.
- Prefer `@TempDir`, fixture files, and existing test helpers over machine-specific paths or external software.
- Tests must be repeatable and must not depend on execution order.
- Preserve existing behavior unless the change is intentional and documented.
- Use the existing Maven wrapper and run the relevant tests after code changes:
  - `./mvnw test --batch-mode --no-transfer-progress --show-version -Dlicense.skip=true`
  - `./mvnw verify --batch-mode --no-transfer-progress --show-version -Dlicense.skip=true`

## Compatibility and dependencies

- Preserve the core API where practical. Inspect consumers and public usage before removing classes or changing public signatures.
- Keep dependencies only where they provide actual value, and avoid unnecessary runtime dependencies.
- Do not reintroduce standalone CLI, Ant, launcher, distribution, or downloadable-bundle functionality.
- Do not add shading or bundled dependency distributions.
- For Maven POM changes, inspect the effective impact on dependencies, plugins, and lifecycle bindings instead of making superficial edits.

## Documentation and maintenance

- Keep documentation aligned with the functionality actually present in this repository and in the Maven plugin project.
- Verify commands, Maven coordinates, links, and configuration examples before publishing documentation.
- Remove obsolete instructions when functionality is retired.
- Preserve original author attribution and licensing; attribute the original SmartSprites project without implying that the original authors maintain this fork.
- Treat this as a Hazendaz-maintained project with more than 600 historical commits, not a temporary patch against upstream.
