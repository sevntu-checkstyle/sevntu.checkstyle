/*
ChainedMethodCallWrap
identifierPattern = ^obj\.get\..*$
maxCallsInMultiLine = (default)1
maxCallsInSingleLine = (default)1

*/

package com.github.sevntu.checkstyle.checks.coding;

public class InputChainedMethodCallWrapCheckGeneric {

    public void method() {
        InputChainedMethodCallWrapCheckGeneric obj = new InputChainedMethodCallWrapCheckGeneric();
        // violation below '2 method calls on single line, max allowed is 1'
        obj.<Integer>get(1).getClass();

        // violation below '2 method calls on single line, max allowed is 1'
        ((InputChainedMethodCallWrapCheckGeneric)obj.<InputChainedMethodCallWrapCheckGeneric>get(obj)).get();

        ((InputChainedMethodCallWrapCheckGeneric) obj.<InputChainedMethodCallWrapCheckGeneric>get(obj))
            .<Integer>get().getClass();
        // violation above 'Wrap chained method call, max allowed on a line is 1'

        // violation below '2 method calls on single line, max allowed is 1'
        obj.<Integer>get(1).<Integer>get(4);
    }

    private <T> InputChainedMethodCallWrapCheckGeneric get(T t) {
        return null;
    }

    private Object get() {
        return null;
    }

}
