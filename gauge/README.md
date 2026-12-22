# Gauge

The Gauge plugin adds support for [Gauge](https://gauge.org) tests with steps in Java.
It parses and highlights the specification (`*.spec`) and concept (`*.cpt`) files, completes and navigates steps, creates step implementations, runs and debugs specifications, and creates Gauge projects with Maven or Gradle.

The plugin is obsolete. JetBrains does not build or release it with IntelliJ IDEA.
The source code came from `contrib/gauge` of the IntelliJ IDEA Ultimate repository.

## Compatibility

- The build compiles against IntelliJ IDEA 2026.3.1 (build 263.8311.190).
- The plugin supports builds 263 and later. It has no upper limit.
- The plugin ID is `com.thoughtworks.gauge`, the same ID as the plugin on JetBrains Marketplace. Installed copies thus get updates from JetBrains Marketplace.
- The monorepo published the plugin with the IDE build number as its version. Thus the plugin version must stay above `263.*`. The current version is `271.0.0`. It is set in `gradle.properties`, which the release workflow also reads.
- The plugin requires the bundled Java, JSON, Properties, Test Runner, Maven and Gradle plugins.
- The build needs JDK 25. Gradle gets it through the toolchain resolver.

## Build

```shell
./gradlew buildPlugin
```

The plugin archive is in `build/distributions/`.

Other tasks:

| Task           | Description                                          |
|----------------|------------------------------------------------------|
| `runIde`       | Starts IntelliJ IDEA with the plugin in a sandbox.   |
| `test`         | Runs the tests.                                      |
| `verifyPlugin` | Checks the binary compatibility with the IDE builds. |

The `.run` directory has a run configuration for each task.

## Project structure

```
.
├── .run/                    Run configurations
├── docs/                    Developer guide of the original plugin
├── gradle/                  Gradle Wrapper and version catalog
├── src
│   ├── main
│   │   ├── gen/             Generated lexers, parsers, PSI and icon class
│   │   ├── grammar/         Grammar-Kit and JFlex grammars
│   │   ├── java/            Java and Kotlin sources
│   │   └── resources/       plugin.xml, icons, templates and the message bundle
│   └── test
│       ├── java/            Tests
│       └── testData/        Parser test data
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Libraries

The plugin bundles `com.thoughtworks.gauge:gauge-java` and its dependencies: Reflections, Javassist, JavaParser, Commons Lang and JSON-java.
The build excludes the dependencies that the IDE provides: Protobuf, gRPC, Guava, Commons IO, AssertJ and `javax.annotation`.

## Lexer and parser

The grammars are `src/main/grammar/specification.bnf` and `src/main/grammar/concept.bnf` (Grammar-Kit), and `_SpecLexer.flex` and `_ConceptLexer.flex` (JFlex).
The generated code is in `src/main/gen/`. The build does not run Grammar-Kit or JFlex. Commit the generated code together with the grammar change.

To regenerate the code, use the Grammar-Kit plugin in the IDE:

1. Open a `*.bnf` file and run **Generate Parser Code**. Set the output to `src/main/gen`.
2. Open a `*.flex` file and run **Run JFlex Generator**. Set the output to `src/main/gen/com/thoughtworks/gauge/lexer`.

## GUI forms

The `*.form` files keep the GUI Designer layout. The layout code is already in the Java sources, so the build does not instrument the forms (`instrumentCode = false`).
After a change of a form, regenerate the layout code in the IDE.

## Internal API

`verifyPlugin` fails only on compatibility problems and invalid plugin structure. The plugin uses internal and override-only API, as it did in the monorepo:

- `ModuleManager.getModuleGroupPath`, `Module.getModuleTypeName`, `Module.setModuleType` and `Module.getModuleFilePath`
- `StartupManager.runAfterOpened`
- `FindBundle` and `ExecutionBundle`
- `IconManager.loadRasterizedIcon` in the generated `GaugeIcons` class
- `PluginManagerCore.getPlugin`
- A call of `CreateFromTemplateAction.actionPerformed` (override-only)

## Differences from the monorepo version

The Maven and Gradle integrations were the content modules `intellij.gauge.maven` and `intellij.gauge.gradle`.
Their importers `GaugeMavenImporter` and `GaugeGradleImporter` are now in the `com.thoughtworks.gauge.wizard` package of the main plugin, and the plugin depends on the Maven and Gradle plugins.

The monorepo master targets the 271 platform. These changes depend on 271 and are not in this repository:

- `plugin.xml` uses the `colorSettingsPage` extension point. The `colorSettings` extension point of IJPL-257460 is only in 271.
- `plugin.xml` has `<depends>` elements instead of the generated `<dependencies>` block.
- `GaugeRunProcessHandler` sets the public fields of `RemoteConfiguration`. The setters of IJPL-265583 are only in 271.
- `GaugeIcons` loads the icon with the flags of 263.

The parser tests read their data from `src/test/testData`.
