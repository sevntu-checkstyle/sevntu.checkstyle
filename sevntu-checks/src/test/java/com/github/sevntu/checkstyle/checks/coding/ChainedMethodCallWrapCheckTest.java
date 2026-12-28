///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.github.sevntu.checkstyle.checks.coding;

import static com.github.sevntu.checkstyle.checks.coding.ChainedMethodCallWrapCheck.MSG_TOO_MANY_SINGLE_LINE;
import static com.github.sevntu.checkstyle.checks.coding.ChainedMethodCallWrapCheck.MSG_WRAP_METHOD_CALL;
import static com.google.common.truth.Truth.assertWithMessage;

import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.AbstractModuleTestSupport;
import com.puppycrawl.tools.checkstyle.DefaultConfiguration;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

public class ChainedMethodCallWrapCheckTest extends AbstractModuleTestSupport {

    @Override
    public String getPackageLocation() {
        return "com/github/sevntu/checkstyle/checks/coding";
    }

    @Test
    public void testDefaultTokens() {
        final ChainedMethodCallWrapCheck check = new ChainedMethodCallWrapCheck();
        final int[] requiredTokens = {
            TokenTypes.METHOD_CALL,
        };
        assertWithMessage("Required tokens are invalid")
                .that(check.getRequiredTokens())
                .isEqualTo(requiredTokens);
    }

    @Test
    public void testChainedMethodCall() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        final String[] expected = CommonUtil.EMPTY_STRING_ARRAY;

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheck.java"), expected);
    }

    @Test
    public void testChainedMethodCallWrapIdentifierPattern() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^Pizza.Builder.*$");
        final String[] expected = {
            "14:36: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
            "17:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "24:36: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
            "24:44: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
            "28:43: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
            "31:15: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 1),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckIdentifierPattern.java"),
                expected);
    }

    @Test
    public void testChainedMethodCallWrapMaxCallsInSingleLine() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^assert.*$");
        checkConfig.addProperty("maxCallsInMultiLine", "2");
        checkConfig.addProperty("maxCallsInSingleLine", "2");
        final String[] expected = {
            "19:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 2),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckMaxCallsInSingleLine.java"),
                expected);
    }

    @Test
    public void testMethodCallWrapNested() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^ClassUtil.*$");
        checkConfig.addProperty("maxCallsInMultiLine", "2");
        checkConfig.addProperty("maxCallsInSingleLine", "3");
        final String[] expected = {
            "16:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 4, 3),
            "20:55: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 2),
            "28:34: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 4, 3),
            "31:43: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 2),
            "37:58: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 2),
            "39:53: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 2),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckNested.java"), expected);
    }

    @Test
    public void testTypecastMethodCalls() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^obj\\.setVal1\\.setVal4.*$");
        final String[] expected = {
            "15:48: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 1),
            "19:32: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
            "27:22: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 1),
            "30:23: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 5, 1),
            "33:26: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 5, 1),
            "36:25: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 1),
            "40:22: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 1),
            "42:37: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
            "42:59: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
            "44:17: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 1),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckTypecast.java"), expected);
    }

    @Test
    public void testGenericMethodCalls() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^obj\\.get\\..*$");
        final String[] expected = {
            "16:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "19:50: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "22:37: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
            "26:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckGeneric.java"), expected);
    }

    @Test
    public void testArrayAndAnnotatedTypes() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^.*$");
        final String[] expected = {
            "21:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "22:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "23:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "24:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "25:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "27:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "28:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "32:19: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "35:19: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 1),
            "36:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckArrays.java"), expected);
    }

    @Test
    public void testAnnotatedConstructorIdentifier() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern",
                "^(InputChainedMethodCallWrapCheckArrays|java\\.lang\\.Object)\\.toString\\.trim$");
        final String[] expected = {
            "25:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
            "36:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckArrays.java"), expected);
    }

    @Test
    public void testDocExampleIdentifierPattern() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^assert.*$");
        final String[] expected = {
            "10:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 3, 1),
            "12:35: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 1),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckDocExamples.java"), expected);
    }

    @Test
    public void testDocExampleMaxCallsInSingleLine() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^Request\\.builder\\..*$");
        checkConfig.addProperty("maxCallsInSingleLine", "3");
        final String[] expected = {
            "21:9: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 4, 3),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckDocExamples.java"), expected);
    }

    @Test
    public void testDocExampleMaxCallsInMultiLine() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^Order\\.builder\\..*$");
        checkConfig.addProperty("maxCallsInMultiLine", "2");
        final String[] expected = {
            "32:47: " + getCheckMessage(MSG_WRAP_METHOD_CALL, 2),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckDocExamples.java"), expected);
    }

    @Test
    public void testDocExampleStream() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", ".*\\.stream\\..*");
        final String[] expected = {
            "39:31: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 4, 1),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckDocExamples.java"), expected);
    }

    @Test
    public void testDocExampleCast() throws Exception {
        final DefaultConfiguration checkConfig =
                createModuleConfig(ChainedMethodCallWrapCheck.class);
        checkConfig.addProperty("identifierPattern", "^builder\\.append\\.append$");
        final String[] expected = {
            "43:26: " + getCheckMessage(MSG_TOO_MANY_SINGLE_LINE, 2, 1),
        };

        verify(checkConfig, getPath("InputChainedMethodCallWrapCheckDocExamples.java"), expected);
    }

}
