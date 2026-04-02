package com.hotel;

/**
 * A workaround Launcher class to avoid "JavaFX runtime components are missing" error.
 * When running a JavaFX 11+ application from an IDE without setting up VM arguments,
 * running a class that doesn't extend Application avoids the module path checks.
 */
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}
