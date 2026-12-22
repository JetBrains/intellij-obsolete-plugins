# CFML

The CFML plugin adds support for ColdFusion Markup Language (CFML) to IntelliJ IDEA Ultimate.

The plugin is obsolete. JetBrains does not build or release it with IntelliJ IDEA.
The source code came from `contrib/CFML` of the IntelliJ IDEA Ultimate repository.

## Compatibility

- The build compiles against IntelliJ IDEA 2026.3.1 (build 263.8311.190).
- The plugin supports builds 263 and later. It has no upper limit.
- The plugin ID is `CFML Support`, the same ID as the bundled plugin. Installed copies thus get updates from JetBrains Marketplace.
- IntelliJ IDEA 2026.3 still bundles CFML as version `263.8311.190`. The IDE keeps the bundled copy when the bundled version is newer. Thus the plugin version must stay above the bundled version. The current version is `271.0.0`. It is set in `gradle.properties`, which the release workflow also reads.
- The build needs JDK 25. Gradle gets it through the toolchain resolver.

## Build

```shell
./gradlew buildPlugin
```

The plugin archive is in `build/distributions/`.

Other tasks:

| Task           | Description                                                |
|----------------|------------------------------------------------------------|
| `runIde`       | Starts IntelliJ IDEA with the plugin in a sandbox.         |
| `test`         | Runs the tests.                                            |
| `verifyPlugin` | Checks the binary compatibility with the IDE builds.       |

The `.run` directory has a run configuration for each task.

## Project structure

```
.
├── gradle/                  Gradle Wrapper and version catalog
├── src
│   ├── main
│   │   ├── gen/             Generated lexers and icon class
│   │   ├── java/            Java sources, JFlex grammars, GUI Designer forms
│   │   ├── kotlin/          Kotlin sources
│   │   └── resources/       plugin.xml, bundles, tag descriptions, icons
│   └── test
│       ├── java/            Java tests
│       ├── kotlin/          Kotlin tests
│       └── testData/        Test data
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Lexers

The `*.flex` grammars are in `src/main/java/com/intellij/coldFusion/model/lexer/`.
The generated lexers are in `src/main/gen/com/intellij/coldFusion/model/lexer/`.
The build does not run JFlex. Commit the generated lexer together with the grammar change.

To generate a lexer, download the IntelliJ fork of JFlex from
`https://cache-redirector.jetbrains.com/intellij-dependencies/org/jetbrains/intellij/deps/jflex/jflex/1.9.1/jflex-1.9.1.jar`.
The current lexers came from JFlex 1.9.1. Run JFlex with the CFML skeleton:

```shell
java -jar jflex-1.9.1.jar \
  -skel src/main/resources/com/intellij/coldFusion/model/lexer/cfml.skeleton \
  -d src/main/gen/com/intellij/coldFusion/model/lexer \
  src/main/java/com/intellij/coldFusion/model/lexer/ColdFusion.flex
```

Do the same for `ColdFusionScript.flex` and `ColdFusionScript8.flex`.

## GUI Designer forms

The `*.form` files keep the layouts of the run configuration editors.
The Java classes of the forms already contain the generated layout code, so the build does not instrument the forms.
To edit a form, set **Settings | Editor | GUI Designer | Generate GUI into** to **Java source code**.

## Tests

The tests use the IntelliJ Platform test framework, JUnit 3, JUnit 4, and JUnit 5 (Jupiter 6.x).
The SQL injection tests need the bundled Database Tools and SQL plugin.
`CfmlDatabaseTestUtil` copies two helpers from the Database test framework, because JetBrains does not publish that framework.

## Plugin verification

`verifyPlugin` fails on compatibility problems and on an invalid plugin. It does not fail on internal API usage.
The code uses internal API, as it did in the monorepo:

- `com.intellij.ui.PlatformIcons` and `IconManager.getPlatformIcon()`. `AllIcons.Nodes` has public replacements.
- `IconManager.loadRasterizedIcon()` in the generated `CFMLIcons`. `IconLoader.getIcon()` is a public replacement.
- `Module.getModuleFile()` in `CfmlUtil.findFileByLibTag()`.

The verifier also reports one compatibility warning: IntelliJ IDEA 2026.3 bundles the `com.intellij.coldFusion` package. This is the bundled CFML plugin, which this plugin replaces.

## Differences from the monorepo version

The monorepo master targets the 271 platform. These changes depend on 271 and are not in this repository:

- `CfmlIndex` keeps its own recovery of a corrupted stub index. The platform recovery of IJPL-259208 is only in 271.
- `CfmlIndexRecoveryTest` is removed. It tests the platform recovery of IJPL-259208.
- `plugin.xml` uses the `colorSettingsPage` extension point. The `colorSettings` extension point of IJPL-257460 is only in 271.
