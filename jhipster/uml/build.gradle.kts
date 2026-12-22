// The UML preview of JDL files. Loads only in IDEs with the Diagrams plugin.

dependencies {
    intellijPlatform {
        bundledPlugin("com.intellij.diagram")
    }

    implementation(project(":shared"))
    implementation(project(":backend"))
}
