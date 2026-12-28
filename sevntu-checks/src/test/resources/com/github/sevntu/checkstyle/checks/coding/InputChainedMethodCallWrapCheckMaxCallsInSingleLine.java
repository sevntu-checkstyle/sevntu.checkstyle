/*
ChainedMethodCallWrap
identifierPattern = ^assert.*$
maxCallsInMultiLine = 2
maxCallsInSingleLine = 2

*/

package com.github.sevntu.checkstyle.checks.coding;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;

import com.google.common.truth.Truth;

public class InputChainedMethodCallWrapCheckMaxCallsInSingleLine {

    void method() {
        assertWithMessage("test").that(1).isEqualTo(1);
                           // violation above '3 method calls on single line, max allowed is 2'
        assertWithMessage("test")
                .that(1).isNotEqualTo(2);
        Truth.assertWithMessage("test").that(1).isNotEqualTo(2);
                                                       // ^---- ok, specified pattern is different
        new InputChainedMethodCallWrapCheckMaxCallsInSingleLine().method();

        assertThat(true).isNoneOf(true, false, true);

        assertWithMessage("").that(1).isEqualTo // ok, check analyzes on
                (2);                                         // basis of METHOD_CALL token
    }

    void anotherMethod() {
        assertWithMessage("SomeShortString".
                substring("".length()).toLowerCase().substring(4)).that
                (1).isEqualTo(2);
    }

}
