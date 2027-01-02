/*
ChainedMethodCallWrap
identifierPattern = ^.*$
maxCallsInMultiLine = (default)1
maxCallsInSingleLine = (default)1

*/

package com.github.sevntu.checkstyle.checks.coding;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

public class InputChainedMethodCallWrapCheckArrays {

    @Target(ElementType.TYPE_USE)
    @interface TypeUse {
    }

    void method() {
        String[].class.getName().trim(); // violation
        int[][].class.getName().trim(); // violation
        java.lang.String[].class.getName().trim(); // violation
        new int[2].clone().clone(); // violation
        new @TypeUse InputChainedMethodCallWrapCheckArrays().toString().trim(); // violation
        String[].class.getName(); // ok, single call
        new String @TypeUse [0].clone().clone(); // violation
        new String @TypeUse [] {}.clone().clone(); // violation
    }

    void parenthesized(String prefix, java.util.List<String> names, boolean c, String s) {
        (prefix + names.stream().count()).hashCode(); // violation, only the inner chain
        (c ? names.stream() : null).count(); // ok, two chains of one call each
        (s = names.toString()).trim(); // ok, two chains of one call each
        ((Object) names.stream().count()).hashCode(); // violation, the cast continues the chain
        new java.lang.@TypeUse Object().toString().trim(); // violation
    }
}
