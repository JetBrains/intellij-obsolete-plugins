// Code insight and the run configuration. They run in the backend IDE.

dependencies {
    intellijPlatform {
        bundledModule("intellij.platform.backend")
        bundledPlugin("com.intellij.java")
    }

    implementation(project(":shared"))
}
