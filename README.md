# SmartSprites

[![Java CI](https://github.com/hazendaz/smartsprites/actions/workflows/ci.yaml/badge.svg)](https://github.com/hazendaz/smartsprites/actions/workflows/ci.yaml)
[![Coverage Status](https://coveralls.io/repos/github/hazendaz/smartsprites/badge.svg?branch=master)](https://coveralls.io/github/hazendaz/smartsprites?branch=master)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.hazendaz/smartsprites.svg)](https://central.sonatype.com/artifact/com.github.hazendaz/smartsprites)
[![Documentation](https://img.shields.io/badge/docs-SmartSprites-blue)](https://hazendaz.github.io/smartsprites/)
[![License](https://img.shields.io/badge/License-BSD_3--Clause-blue.svg)](https://opensource.org/licenses/BSD-3-Clause)

![hazendaz](src/site/resources/images/hazendaz-banner.jpg)

SmartSprites automatically generates CSS sprites from individual images and updates the corresponding CSS references. It eliminates manual sprite assembly and coordinate maintenance in development and build workflows.

## Purpose and usage

SmartSprites is a build-time tool. Its generated sprite images and CSS should be tested, versioned, packaged, and deployed with the application. It is not a production runtime service or application-level image-generation API.

Maven is the supported integration mechanism. Use the [SmartSprites Maven plugin](https://github.com/hazendaz/smartsprites-maven-plugin) to run the core engine as part of a Maven project.

The core project provides the reusable Java implementation and is published as `com.github.hazendaz:smartsprites`. The Maven plugin consumes that core engine and provides the supported, consumer-facing build integration. Configuration details and plugin usage are documented in the [smartsprites-maven-plugin repository](https://github.com/hazendaz/smartsprites-maven-plugin).

## Project status and ownership

This project is maintained by [Hazendaz](https://github.com/hazendaz). It is a long-maintained fork of the original SmartSprites project, with more than 600 commits added by the fork.

SmartSprites was originally created by Stanisław Osiński and developed under Carrot Search. The original authorship and `2007-2009` copyright attribution are preserved; this fork's maintenance began in 2021. The original upstream project is inactive, and its former infrastructure is not the maintained project source of support.

## Building from source

Requirements:

- JDK 11 or newer
- No globally installed Maven; builds use the Maven Wrapper

The repository wrapper is configured for Maven 3.10.3.

Clone and enter the repository:

```shell
git clone https://github.com/hazendaz/smartsprites.git
cd smartsprites
```

Build and verify the project:

```shell
./mvnw verify --batch-mode --no-transfer-progress --show-version -Dlicense.skip=true
```

Run the test suite:

```shell
./mvnw test --batch-mode --no-transfer-progress --show-version -Dlicense.skip=true
```

Package the core artifact:

```shell
./mvnw package --batch-mode --no-transfer-progress --show-version -Dlicense.skip=true
```

The packaged core JAR is written under `target/`. On Windows, use `mvnw.cmd` instead of `./mvnw`.

## License and attribution

SmartSprites is licensed under the [BSD 3-Clause License](LICENSE). The current copyright and the original Stanisław Osiński copyright remain in [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).
