# GitHub Copilot Repository Instructions

## Before changing code

- Read the relevant implementation and tests before proposing or making a change.
- Understand the existing behavior, public API, package structure, and fixture conventions before refactoring.
- Follow the repository's existing Java naming, four-space formatting, Javadoc, XML formatting, and license-header conventions.
- Prefer the smallest reasonable implementation and do not create abstractions or helper classes unless they solve a clear existing need.
- Do not modify unrelated files.
- Do not modify generated files unless the task explicitly requires it.
- Do not modify the separate Maven plugin project unless the task explicitly requests it.

## Implementation constraints

- Preserve Java 11 compatibility and existing core public API behavior where practical.
- Use Maven Wrapper commands; the wrapper configuration uses Maven 3.10.3.
- Do not introduce Gradle or another build system.
- Do not add dependencies to solve problems already handled by Java, Maven, or existing dependencies.
- Do not reintroduce standalone CLI, Ant, launcher, or distribution functionality.
- Do not add shading or bundled dependency distributions.
- Do not remove historical attribution or licensing information.
- Keep the core artifact independently publishable as `com.github.hazendaz:smartsprites`; the separate `smartsprites-maven-plugin` is the supported Maven integration.

## Maven changes

- Inspect the current POM and parent POM implications before editing Maven dependencies or plugins.
- Verify the effective dependency scope, plugin execution, lifecycle phase, and compatibility impact of any POM change.
- Do not make superficial dependency or plugin edits without understanding inherited configuration.
- Preserve Java release settings unless the task explicitly changes and documents the compatibility baseline.

## Tests

- Use JUnit Jupiter and AssertJ through the normal Maven lifecycle, retaining the repository's meaningful and custom assertions.
- Understand the behavior covered by each test and fixture before changing it.
- Add focused automated tests for behavior changes and keep assertions strong.
- Use repeatable fixtures and temporary directories rather than machine-specific paths or execution-order assumptions.
- Run relevant tests with `./mvnw test --batch-mode --no-transfer-progress --show-version -Dlicense.skip=true`.
- Run broader verification with `./mvnw verify --batch-mode --no-transfer-progress --show-version -Dlicense.skip=true` when the change affects build or integration behavior.
- Never invent test results or claim that a build passed unless it was actually run.

## Documentation

- Verify every command, Maven coordinate, link, and configuration example against the current repository or the [Maven plugin repository](https://github.com/hazendaz/smartsprites-maven-plugin).
- Do not invent supported Java versions, Maven versions, plugin parameters, or build commands.
- Keep the README focused on build-time Maven usage and do not advertise CLI, Ant, launch scripts, standalone distributions, or runtime image generation.
- Remove obsolete documentation, but preserve original author attribution and the BSD 3-Clause license text.
