# JHipster JDL

The JHipster JDL plugin adds editor support for the [JHipster Domain Language](https://www.jhipster.tech/jdl/intro) (`*.jdl` and `*.jh` files).
It highlights, completes, formats and checks JDL files, navigates to and finds usages of entities and enums, shows the structure view and a UML preview, and runs the JHipster generator with a run configuration.

The plugin is obsolete. JetBrains does not build or release it with IntelliJ IDEA.
The source code came from `contrib/jhipster` of the IntelliJ IDEA Ultimate repository.

## Compatibility

- The build compiles against IntelliJ IDEA 2026.3.1 (build 263.8311.190).
- The plugin supports builds 263 and later. It has no upper limit.
- The plugin ID is `org.strangeway.jdl`, the same ID as the plugin on JetBrains Marketplace. Installed copies thus get updates from JetBrains Marketplace.
- The monorepo published the plugin with the IDE build number as its version. Thus the plugin version must stay above `263.*`. The current version is `271.0.0`. It is set in `gradle.properties`, which the release workflow also reads.
- The plugin works in split mode (remote development). Install it into both the backend IDE and JetBrains Client.
- The code insight needs the bundled Java plugin, and the UML preview needs the Diagrams plugin, on the backend. Without them, the IDE loads only the language support.
- The build needs JDK 25. Gradle gets it through the toolchain resolver.

## Build

```shell
./gradlew buildPlugin
```

The plugin archive is in `build/distributions/`.

Other tasks:

| Task              | Description                                                                   |
|-------------------|-------------------------------------------------------------------------------|
| `runIde`          | Starts IntelliJ IDEA with the plugin in a sandbox.                            |
| `runIdeSplitMode` | Starts the backend IDE and JetBrains Client with the plugin, in split mode.  |
| `runIdeBackend`   | Starts only the backend IDE of split mode.                                    |
| `runIdeFrontend`  | Starts only JetBrains Client of split mode.                                   |
| `test`            | Runs the tests.                                                               |
| `verifyPlugin`    | Checks the binary compatibility with the IDE builds.                          |

## Project structure

The project follows the modular plugin template.
Each subproject is a content module of the plugin, and its descriptor declares the dependencies that decide where the module loads.

| Module     | Content module      | Loads in                                    | Content                                                                                       |
|------------|---------------------|---------------------------------------------|-----------------------------------------------------------------------------------------------|
| `shared`   | `jhipster.shared`   | Frontend and backend (required)             | File type, lexer, parser, PSI, highlighting, formatting, code style, color settings, the model |
| `frontend` | `jhipster.frontend` | Frontend (JetBrains Client or monolith IDE) | Navigation bar                                                                                |
| `backend`  | `jhipster.backend`  | Backend (with the Java plugin)              | Completion, annotator, inspections, find usages, structure view, rename, live templates, run configuration |
| `uml`      | `jhipster.uml`      | Backend (with the Diagrams plugin)          | UML diagram and the split editor with the UML preview                                         |

The modules do not exchange data through RPC: in split mode, the platform sends the results of the backend features to the frontend.

```
.
├── gradle/                  Gradle Wrapper and version catalog
├── shared/                  jhipster.shared
│   └── src/main
│       ├── gen/             Generated lexer, parser, PSI and icon class
│       ├── grammar/         Grammar-Kit and JFlex grammars
│       ├── java/
│       └── resources/       jhipster.shared.xml, icons, templates, inspection descriptions, message bundle
├── frontend/                jhipster.frontend
├── backend/                 jhipster.backend, with live templates
├── uml/                     jhipster.uml
├── src
│   ├── main/resources/      plugin.xml and the plugin icon
│   └── test
│       ├── java/            Tests
│       └── testData/        Parser, completion, highlighting and inspection test data
├── build.gradle.kts         Assembles the plugin from the modules
├── gradle.properties
└── settings.gradle.kts
```

The tests are in the root project. They run in a monolithic IDE, where all modules load.

## Lexer and parser

The grammars are `shared/src/main/grammar/jdl.bnf` (Grammar-Kit) and `shared/src/main/grammar/jdl.flex` (JFlex).
The generated code is in `shared/src/main/gen/`. The build does not run Grammar-Kit or JFlex. Commit the generated code together with the grammar change.

To regenerate the code, use the Grammar-Kit plugin in the IDE:

1. Open `jdl.bnf` and run **Generate Parser Code**. Set the output to `shared/src/main/gen`.
2. Open `jdl.flex` and run **Run JFlex Generator**. Set the output to `shared/src/main/gen/com/intellij/jhipster/lexer`.

## Internal API

`verifyPlugin` fails only on compatibility problems and invalid plugin structure. The plugin uses internal API, as it did in the monorepo:

- `ExecutorRegistryImpl.RunnerHelper.run` in `JdlRunFloatingAction`
- `CharsetToolkit.getDefaultSystemCharset` in `JdlRunConfiguration`
- `IconManager.loadRasterizedIcon` in the generated `JhipsterIcons` class

## Differences from the monorepo version

The modules match the monorepo content modules `intellij.jhipster`, `intellij.jhipster.frontend`, `intellij.jhipster.backend` and `intellij.jhipster.uml`, with the names of the template.
`JdlNavbarExtension` moved from the core module to `frontend`, and `JdlPsiStructureViewFactory` moved to `backend`, the modules that register them.
The 263 platform has no `intellij.diagram` content modules, so `jhipster.uml` depends on the `com.intellij.diagram` plugin.

The monorepo master targets the 271 platform. These changes depend on 271 and are not in this repository:

- `plugin.xml` uses the `colorSettingsPage` extension point. The `colorSettings` extension point of IJPL-257460 is only in 271.
- The module descriptors list the 263 module names by hand instead of the generated `<dependencies>` blocks.

The code insight tests extend `BasePlatformTestCase` and run on the JUnit Vintage engine, because the JUnit 5 code insight fixture of the monorepo is not published for 263.
The tests read their data from `src/test/testData`.
