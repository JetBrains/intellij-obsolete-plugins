// The JDL language. Loads in the frontend and the backend.

sourceSets {
    main {
        // The lexer, the parser, the PSI and the icon class generated from src/main/grammar and the icons.
        java.srcDir("src/main/gen")
    }
}
