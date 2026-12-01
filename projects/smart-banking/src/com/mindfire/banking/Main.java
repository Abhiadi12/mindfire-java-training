package com.mindfire.banking;

/**
 * Entry point and composition root of the Smart Banking System.
 *
 * <p>This is the one place where objects are created and wired together.
 * The class only holds static methods, so it cannot be instantiated.
 */
public final class Main {

    private static final String APP_NAME = "Smart Banking System";

    private Main() {
    }

    /**
     * Starts the application.
     *
     * @param args command-line arguments, not used
     */
    public static void main(String[] args) {
        System.out.println(banner());
    }

    /**
     * Builds the start-up banner: the app name framed by lines that match its width.
     *
     * @return the three-line banner
     */
    private static String banner() {
        String line = "=".repeat(APP_NAME.length() + 4);
        return line + System.lineSeparator()
                + "  " + APP_NAME + System.lineSeparator()
                + line;
    }
}
