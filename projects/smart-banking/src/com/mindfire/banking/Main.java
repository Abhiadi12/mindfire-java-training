package com.mindfire.banking;

public final class Main {

    private static final String APP_NAME = "Smart Banking System";

    private Main() {
        // no instances: Main only holds the entry point
    }

    public static void main(String[] args) {
        System.out.println(banner());
    }

    private static String banner() {
        String line = "=".repeat(APP_NAME.length() + 4);
        return line + System.lineSeparator()
                + "  " + APP_NAME + System.lineSeparator()
                + line;
    }
}
