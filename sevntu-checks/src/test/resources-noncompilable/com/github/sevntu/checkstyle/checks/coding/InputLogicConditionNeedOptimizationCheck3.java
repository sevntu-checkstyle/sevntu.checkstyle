package com.github.sevntu.checkstyle.checks.coding;

public class InputLogicConditionNeedOptimizationCheck3 {

    private int value;

    void testLoop(Object o) {
        for (int i = 0; o instanceof Integer myInt && myInt > 5;) {
        }
    }

    boolean testField(Object o) {
        return o instanceof InputLogicConditionNeedOptimizationCheck3 other
                && value == other.value;
    }

    boolean testNegated(Object o) {
        return !(o instanceof Integer myInt) || myInt > 5;
    }

    boolean testRecordPattern(Object o) {
        return o instanceof Point(int x, int y) && y > 5;
    }

    boolean testUsedLater(Object o, boolean flag) {
        return o instanceof Integer myInt
                && flag // violation
                && myInt > 5;
    }

    boolean testUsedLaterValid(Object o, boolean flag) {
        return flag
                && o instanceof Integer myInt
                && myInt > 5;
    }

    boolean testNotUsed(Object o, boolean flag) {
        return o instanceof Integer myInt && flag; // violation
    }

    boolean testNotUsedValid(Object o, boolean flag) {
        return flag && o instanceof Integer myInt;
    }

    boolean testFieldWithSameName(Object o) {
        return o instanceof Integer value && this.value > 5; // violation
    }

    boolean testFieldWithSameNameValid(Object o) {
        return this.value > 5 && o instanceof Integer value;
    }

    boolean testNoPatternVariable(Object o, boolean flag) {
        return o instanceof Integer && flag; // violation
    }

    boolean testNoPatternVariableValid(Object o, boolean flag) {
        return flag && o instanceof Integer;
    }

    record Point(int x, int y) {
    }

}
