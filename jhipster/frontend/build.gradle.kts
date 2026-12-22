// UI that runs in the frontend IDE.

dependencies {
    intellijPlatform {
        bundledModule("intellij.platform.frontend")
        bundledPlugin("com.intellij.structureView")
    }

    implementation(project(":shared"))
}
