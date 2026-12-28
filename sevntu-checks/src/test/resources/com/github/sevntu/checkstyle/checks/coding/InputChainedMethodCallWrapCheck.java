/*
ChainedMethodCallWrap
identifierPattern = (default)^$
maxCallsInMultiLine = (default)1
maxCallsInSingleLine = (default)1

*/

package com.github.sevntu.checkstyle.checks.coding;

import static com.google.common.truth.Truth.assertWithMessage;

public class InputChainedMethodCallWrapCheck {

    void method() {
        assertWithMessage("").that(1).isEqualTo(1);
        assertWithMessage("")
                .that(1).isEqualTo(1);
    }

}
