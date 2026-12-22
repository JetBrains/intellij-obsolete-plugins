# ToString Reader

The ToString Reader plugin adds the `ToString` language for files with the `.toString` extension.
It parses and highlights the common `toString()` formats of Java objects: objects with braces or parentheses, lists, maps, and object references.
It also gives folding, brace matching, and formatting for this output, for example for the diffs of `assertEquals` failures.

The plugin is obsolete. JetBrains does not build or release it with IntelliJ IDEA.
The source code came from `contrib/tostring-reader` of the IntelliJ IDEA Ultimate repository.

## Compatibility

- The build compiles against IntelliJ IDEA 2026.3.1 (build 263.8311.190).
- The plugin supports builds 263 and later. It has no upper limit.
- The plugin ID is `org.strangeway.tsr`, the same ID as the plugin on JetBrains Marketplace. Installed copies thus get updates from JetBrains Marketplace.
- The monorepo published the plugin with the IDE build number as its version. Thus the plugin version must stay above `263.*`. The current version is `271.0.0`. It is set in `gradle.properties`, which the release workflow also reads.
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
├── gradle/                  Gradle Wrapper and version catalog
├── src
│   ├── main
│   │   ├── gen/             Generated lexer, parser and PSI
│   │   ├── grammar/         Grammar-Kit and JFlex grammars
│   │   ├── java/            Java sources
│   │   └── resources/       plugin.xml and the message bundle
│   └── test
│       ├── java/            Sample classes and a test
│       └── resources/       Sample *.toString files
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Lexer and parser

The grammars are `src/main/grammar/toString.bnf` (Grammar-Kit) and `src/main/grammar/toString.flex` (JFlex).
The generated code is in `src/main/gen/`. The build does not run Grammar-Kit or JFlex. Commit the generated code together with the grammar change.

To regenerate the code, use the Grammar-Kit plugin in the IDE:

1. Open `toString.bnf` and run **Generate Parser Code**. Set the output to `src/main/gen`.
2. Open `toString.flex` and run **Run JFlex Generator**. Set the output to `src/main/gen/com/intellij/tsr/lexer`.

The current lexer came from JFlex 1.9.1.

## Tests

The test classes in `src/test/java` produce sample `toString()` output. The `*.toString` files in `src/test/resources` are such samples. Open them in the sandbox IDE to check the highlighting, folding and formatting.

## Differences from the monorepo version

The monorepo master targets the 271 platform. These changes depend on 271 and are not in this repository:

- `plugin.xml` uses the `colorSettingsPage` extension point. The `colorSettings` extension point of IJPL-257460 is only in 271.
- `plugin.xml` has no generated `<dependencies>` block and no `<content>` element. The plugin depends on `com.intellij.modules.platform`.
