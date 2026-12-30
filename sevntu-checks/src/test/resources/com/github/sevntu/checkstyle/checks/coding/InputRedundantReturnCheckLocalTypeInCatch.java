package com.github.sevntu.checkstyle.checks.coding;

public class InputRedundantReturnCheckLocalTypeInCatch {

    void localClassLast(String input) {
        try {
            input.length();
        }
        catch (IllegalStateException exception) {
            class LocalClass {
            }
        }
    }

    void finalLocalClassLast(String input) {
        try {
            input.length();
        }
        catch (IllegalStateException exception) {
            final class FinalLocalClass {
            }
        }
    }

    void localClassWithFieldLast(String input) {
        try {
            input.length();
        }
        catch (IllegalStateException exception) {
            class LocalClassWithField {
                int value;
            }
        }
    }

    void abstractLocalClassLast(String input) {
        try {
            input.length();
        }
        catch (IllegalStateException exception) {
            abstract class AbstractLocalClass {
            }
        }
    }

    void localClassWithReturnLast(String input) {
        try {
            input.length();
        }
        catch (IllegalStateException exception) {
            class LocalAction {
                void run() {
                    input.trim();
                    return;
                }
            }
        }
    }
}
