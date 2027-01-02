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

import java.util.regex.Pattern;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import com.puppycrawl.tools.checkstyle.utils.TokenUtil;

/**
 * <p>
 * Checks whether chained method calls selected by {@code identifierPattern} are wrapped
 * onto the subsequent lines. Line wrapping means to insert line breaks in code to make it
 * more readable and adhere to line length standards.
 * </p>
 * <p>
 * Rationale: Long chained method calls are difficult to read and comprehend, and sometimes
 * require horizontal scrolling to read the complete method call chain. Wrapping method calls
 * onto the following lines enhances readability.
 * </p>
 * <p>
 * <b>Which chains are checked.</b> For every chain of method calls, the check builds an
 * identifier: the names in the chain, from left to right, joined with dots. Arguments, type
 * arguments, casts and parentheses are left out, and {@code new Type()} contributes the type
 * name. The chain is checked only if {@code identifierPattern} matches this whole identifier.
 * A chain starts at a name, a constructor call or a parenthesized cast; method calls inside
 * any other parenthesized expression, such as {@code (a + b.c().d()).e()}, form a separate
 * chain.
 * </p>
 * <table>
 * <caption>Identifiers of chains</caption>
 * <tr><th>Chain</th><th>Identifier</th></tr>
 * <tr><td>{@code assertThat(actual).isNotNull().isEqualTo(expected)}</td>
 * <td>{@code assertThat.isNotNull.isEqualTo}</td></tr>
 * <tr><td>{@code Assertions.assertThat(actual).isNotNull().isEqualTo(expected)}</td>
 * <td>{@code Assertions.assertThat.isNotNull.isEqualTo}</td></tr>
 * <tr><td>{@code new Pizza.Builder().cheese().bacon().build()}</td>
 * <td>{@code Pizza.Builder.cheese.bacon.build}</td></tr>
 * <tr><td>{@code map.values().stream().map(String::trim).toList()}</td>
 * <td>{@code map.values.stream.map.toList}</td></tr>
 * <tr><td>{@code ((StringBuilder) builder).append(1).append(2)}</td>
 * <td>{@code builder.append.append}</td></tr>
 * </table>
 * <p>
 * The whole chain is checked, including calls before the part that the pattern is aimed at:
 * with {@code identifierPattern} set to {@code .*\.stream\..*}, the chain
 * {@code map.values().stream().map(String::trim).toList()} has four method calls, and
 * {@code values()} counts as one of them.
 * </p>
 * <p>
 * Chains that start with an array class literal, such as {@code String[].class.getName()},
 * or with an array creation, such as {@code new int[2].clone()}, get identifiers that do not
 * follow these rules.
 * </p>
 * <p>
 * <b>How a checked chain is counted.</b> Each method call in the chain counts as one call;
 * a constructor call ({@code new Type()}) does not count. If the whole chain is on one line,
 * it may have at most {@code maxCallsInSingleLine} calls. If the chain is wrapped over
 * several lines, each line may have at most {@code maxCallsInMultiLine} calls. A single-line
 * violation is reported at the start of the chain. A wrapping violation is reported at the
 * {@code (} of the first call on the line that has too many calls.
 * </p>
 * <ul>
 * <li>
 * Property {@code identifierPattern} - Specify method calls to be checked. The pattern must
 * match the whole identifier of the chain, for example {@code assertThat.isNotNull.isEqualTo}
 * for {@code assertThat(actual).isNotNull().isEqualTo(expected)}. By default,
 * identifierPattern matches nothing, so no method calls are checked. This property must be
 * set in order to use the check.
 * Type is {@code java.util.regex.Pattern}.
 * Default value is {@code "^$"}.
 * </li>
 * <li>
 * Property {@code maxCallsInMultiLine} - Specify maximum number of method calls per lines if we
 * are wrapping the method calls. If all the method calls span over a single line then this
 * property has no effect.
 * Type is {@code int}.
 * Default value is {@code 1}.
 * </li>
 * <li>
 * Property {@code maxCallsInSingleLine} - Specify maximum number of method calls if all chained
 * method calls span over a single line. If chained method calls span over multiple lines then
 * this property has no effect.
 * Type is {@code int}.
 * Default value is {@code 1}.
 * </li>
 * </ul>
 * <p>
 * <b>identifierPattern.</b> To check chains that start with a call to a method whose name
 * starts with {@code assert}:
 * </p>
 * <pre>
 * &lt;module name=&quot;ChainedMethodCallWrap&quot;&gt;
 *   &lt;property name=&quot;identifierPattern&quot; value=&quot;^assert.*$&quot;/&gt;
 * &lt;/module&gt;
 * </pre>
 * <p>Before:</p>
 * <pre>
 * assertThat(actual).isNotNull().isEqualTo(expected);
 *     // violation above, '3 method calls on single line, max allowed is 1'
 * assertThat(actual)
 *     .isNotNull().isEqualTo(expected);
 *     // violation above, 'Wrap chained method call, max allowed on a line is 1'
 * Assertions.assertThat(actual).isNotNull().isEqualTo(expected);
 *     // ok, identifier 'Assertions.assertThat.isNotNull.isEqualTo' does not match
 * </pre>
 * <p>After:</p>
 * <pre>
 * assertThat(actual)
 *     .isNotNull()
 *     .isEqualTo(expected);
 * </pre>
 * <p>
 * To check the same chains also when they are written with the class name, the pattern has to
 * allow the prefix, as in {@code ^(Assertions\.)?assert.*$}.
 * </p>
 * <p>
 * <b>maxCallsInSingleLine.</b> To allow chains of up to 3 calls on one line:
 * </p>
 * <pre>
 * &lt;module name=&quot;ChainedMethodCallWrap&quot;&gt;
 *   &lt;property name=&quot;identifierPattern&quot; value=&quot;^Request\.builder\..*$&quot;/&gt;
 *   &lt;property name=&quot;maxCallsInSingleLine&quot; value=&quot;3&quot;/&gt;
 * &lt;/module&gt;
 * </pre>
 * <p>Before:</p>
 * <pre>
 * Request.builder().url(url).build(); // ok, 3 calls
 * Request.builder().url(url).timeout(5).build();
 *     // violation above, '4 method calls on single line, max allowed is 3'
 * </pre>
 * <p>After:</p>
 * <pre>
 * Request.builder().url(url).build();
 * Request.builder()
 *     .url(url)
 *     .timeout(5)
 *     .build();
 * </pre>
 * <p>
 * <b>maxCallsInMultiLine.</b> To allow 2 calls on each line of a wrapped chain:
 * </p>
 * <pre>
 * &lt;module name=&quot;ChainedMethodCallWrap&quot;&gt;
 *   &lt;property name=&quot;identifierPattern&quot; value=&quot;^Order\.builder\..*$&quot;/&gt;
 *   &lt;property name=&quot;maxCallsInMultiLine&quot; value=&quot;2&quot;/&gt;
 * &lt;/module&gt;
 * </pre>
 * <p>Before:</p>
 * <pre>
 * Order.builder()
 *     .url(url).build(); // ok, 2 calls on this line
 * Order.builder().url(url)
 *     .header("a", "b").timeout(5).build();
 *     // violation above, 'Wrap chained method call, max allowed on a line is 2'
 * </pre>
 * <p>After:</p>
 * <pre>
 * Order.builder().url(url)
 *     .header("a", "b").timeout(5)
 *     .build();
 * </pre>
 *
 * @since 1.46.0
 */
@StatelessCheck
public class ChainedMethodCallWrapCheck extends AbstractCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TOO_MANY_SINGLE_LINE = "too.many.single.line";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_WRAP_METHOD_CALL = "wrap.method.call";

    /**
     * Default string regex used by identifierPattern. This does not match any method chain.
     */
    private static final String DEFAULT_PATTERN = "^$";

    /**
     * Relevant parent nodes of {@link TokenTypes#METHOD_CALL}.
     */
    private static final int[] PARENT_OF_METHOD_CALL = {
        TokenTypes.EXPR,
        TokenTypes.METHOD_CALL,
        TokenTypes.LITERAL_CASE,
    };

    /**
     * Nodes that continue the chained method call.
     */
    private static final int[] METHOD_CHAIN_CONTINUATION_NODES = {
        TokenTypes.METHOD_CALL,
        TokenTypes.DOT,
        TokenTypes.INDEX_OP,
    };

    /**
     * Specify method calls to be checked. The pattern must match the whole identifier of the
     * chain, for example {@code assertThat.isNotNull.isEqualTo}. By default, identifierPattern
     * matches nothing, so no method calls are checked. This property must be set in order to use
     * the check.
     */
    private Pattern identifierPattern = Pattern.compile(DEFAULT_PATTERN);

    /**
     * Specify maximum number of method calls per lines if we are wrapping the method calls.
     * If all the method calls span over a single line then this property has no effect.
     */
    private int maxCallsInMultiLine = 1;

    /**
     * Specify maximum number of method calls if all chained method calls span over a single
     * line. If chained method calls span over multiple lines then this property has no effect.
     */
    private int maxCallsInSingleLine = 1;

    /**
     * Setter to specify method calls to be checked. The pattern must match the whole identifier of
     * the chain, for example {@code assertThat.isNotNull.isEqualTo}. By default, identifierPattern
     * matches nothing, so no method calls are checked. This property must be set in order to use
     * the check.
     *
     * @param identifierPattern pattern to specify methods to be checked
     */
    public void setIdentifierPattern(Pattern identifierPattern) {
        this.identifierPattern = identifierPattern;
    }

    /**
     * Setter to specify maximum number of method calls per lines if we are wrapping the method
     * calls. If all the method calls span over a single line then this property has no effect.
     *
     * @param maxCallsInMultiLine maximum number of method calls per lines if we are wrapping
     *                            the method calls
     */
    public void setMaxCallsInMultiLine(int maxCallsInMultiLine) {
        this.maxCallsInMultiLine = maxCallsInMultiLine;
    }

    /**
     * Setter to specify maximum number of method calls if all chained method calls span over a
     * single line. If chained method calls span over multiple lines then this property has no
     * effect.
     *
     * @param maxCallsInSingleLine maximum number of method calls if all chained method calls span
     *                             over a single line
     */
    public void setMaxCallsInSingleLine(int maxCallsInSingleLine) {
        this.maxCallsInSingleLine = maxCallsInSingleLine;
    }

    @Override
    public int[] getDefaultTokens() {
        return new int[] {
            TokenTypes.METHOD_CALL,
        };
    }

    @Override
    public int[] getAcceptableTokens() {
        return getDefaultTokens();
    }

    @Override
    public int[] getRequiredTokens() {
        return getAcceptableTokens();
    }

    @Override
    public void visitToken(DetailAST ast) {
        if (isTopMostMethodCall(ast)
                && matchesIdentifierPattern(ast)) {
            if (isSingleLineMethodChain(ast)) {
                checkMethodChainingSingleLine(ast);
            }
            else {
                checkMethodChainingMultiLine(ast);
            }
        }
    }

    /**
     * Whether {@code methodCallAst} is the top most method call in the
     * abstract syntax tree.
     *
     * @param methodCallAst ast node of type {@link TokenTypes#METHOD_CALL}
     * @return {@code true} if {@code methodCallAst} is the top most method call in the
     *         abstract syntax tree
     */
    private static boolean isTopMostMethodCall(DetailAST methodCallAst) {
        boolean result = false;
        DetailAST ancestorAst = methodCallAst.getParent();
        while (!TokenUtil.isOfType(ancestorAst, PARENT_OF_METHOD_CALL)) {
            final DetailAST ancestorAstPrevSibling = ancestorAst.getPreviousSibling();
            if (ancestorAstPrevSibling != null
                    && !TokenUtil.isOfType(ancestorAst, TokenTypes.TYPECAST, TokenTypes.INDEX_OP)) {
                result = true;
                break;
            }
            ancestorAst = ancestorAst.getParent();
        }
        return result || TokenUtil.isOfType(ancestorAst, TokenTypes.EXPR, TokenTypes.LITERAL_CASE);
    }

    /**
     * Whether the chained method calls match the
     * {@link ChainedMethodCallWrapCheck#identifierPattern}.
     *
     * @param methodCallAst ast node of type {@link TokenTypes#METHOD_CALL}
     * @return {@code true} if the chained method calls match the identifier pattern
     */
    private boolean matchesIdentifierPattern(DetailAST methodCallAst) {
        final String completeMethodChainName = getChainIdentifier(methodCallAst);
        return identifierPattern.matcher(completeMethodChainName).matches();
    }

    /**
     * Checks if a complete chain of method calls spans exactly one line.
     *
     * @param methodCallAst ast node of type {@link TokenTypes#METHOD_CALL}
     * @return {@code true} if a complete chain of method calls spans exactly one line
     */
    private static boolean isSingleLineMethodChain(DetailAST methodCallAst) {
        DetailAST childAst = methodCallAst;
        while (TokenUtil.isOfType(childAst, METHOD_CHAIN_CONTINUATION_NODES)) {
            childAst = getMethodCallDescendantAst(childAst);
        }
        return TokenUtil.areOnSameLine(childAst, methodCallAst);
    }

    /**
     * Check the number of method calls that span a single line, and log a violation if the number
     * exceeds {@link ChainedMethodCallWrapCheck#maxCallsInSingleLine}.
     *
     * @param methodCallAst ast node of type {@link TokenTypes#METHOD_CALL}
     */
    private void checkMethodChainingSingleLine(DetailAST methodCallAst) {
        DetailAST childAst = methodCallAst.getFirstChild();
        int methodCallCount = 1;
        while (TokenUtil.isOfType(childAst, METHOD_CHAIN_CONTINUATION_NODES)) {
            if (childAst.getType() == TokenTypes.METHOD_CALL) {
                methodCallCount++;
            }
            childAst = getMethodCallDescendantAst(childAst);
        }
        if (methodCallCount > maxCallsInSingleLine) {
            log(childAst, MSG_TOO_MANY_SINGLE_LINE, methodCallCount, maxCallsInSingleLine);
        }
    }

    /**
     * Check chained method calls spanning over multiple lines, logs violations for every
     * method call exceeding {@link ChainedMethodCallWrapCheck#maxCallsInMultiLine}.
     *
     * @param methodCallAst ast node of type {@link TokenTypes#METHOD_CALL}
     */
    private void checkMethodChainingMultiLine(DetailAST methodCallAst) {
        DetailAST childAst = methodCallAst.getFirstChild();
        DetailAST currentLineOuterMostMethodAst = methodCallAst;
        int methodCallCount = 1;
        while (TokenUtil.isOfType(childAst, METHOD_CHAIN_CONTINUATION_NODES)) {
            if (childAst.getType() == TokenTypes.METHOD_CALL) {
                final int methodCallLineNo = childAst.getLineNo();
                if (currentLineOuterMostMethodAst.getLineNo() == methodCallLineNo) {
                    methodCallCount++;
                    if (methodCallCount > maxCallsInMultiLine) {
                        log(currentLineOuterMostMethodAst, MSG_WRAP_METHOD_CALL,
                            maxCallsInMultiLine);
                        currentLineOuterMostMethodAst = childAst;
                    }
                }
                else {
                    currentLineOuterMostMethodAst = childAst;
                    methodCallCount = 1;
                }
            }
            childAst = getMethodCallDescendantAst(childAst);
        }
    }

    /**
     * Get the required descendant ast of method call ast.
     *
     * @param ast ast
     * @return required descendant ast of method call ast.
     */
    private static DetailAST getMethodCallDescendantAst(DetailAST ast) {
        DetailAST childAst = ast.getFirstChild();
        while (childAst.getType() == TokenTypes.LPAREN) {
            childAst = childAst.getNextSibling();
            if (!TokenUtil.isOfType(childAst, METHOD_CHAIN_CONTINUATION_NODES)) {
                childAst = getMethodCallDescendantAfterLparen(childAst);
            }
        }
        return childAst;
    }

    /**
     * Get method call descendant after encountering {@link TokenTypes#LPAREN}
     * as the previous sibling of {@code ast}.
     *
     * <p>If node of type {@code TokenTypes.LPAREN} is encountered as a previous sibling, then the
     * chain continues only through a typecast: the next method chain continuation node is one of
     * the children of the {@link TokenTypes#TYPECAST}. Any other parenthesized expression, such
     * as {@code (a + b.c())} or {@code (x ? b.c() : d)}, ends the chain, and the method calls
     * inside it are checked as separate chains.
     *
     * @param ast ast
     * @return method call descendant after encountering {@code TokenTypes.LPAREN}
     *         as the previous sibling of {@code ast}
     */
    private static DetailAST getMethodCallDescendantAfterLparen(DetailAST ast) {
        DetailAST result = ast;
        DetailAST childAst = null;
        if (ast.getType() == TokenTypes.TYPECAST) {
            childAst = ast.getFirstChild();
        }
        while (childAst != null) {
            result = childAst;
            if (TokenUtil.isOfType(childAst, METHOD_CHAIN_CONTINUATION_NODES)) {
                break;
            }
            childAst = childAst.getNextSibling();
        }
        return result;
    }

    /**
     * Gets the identifier of a method call chain: the names in the chain joined with dots,
     * without arguments, type arguments, casts and parentheses. This is the part of
     * Checkstyle's {@code FullIdent} that this check needs, with the extensions for method
     * calls, casts and array access.
     *
     * @param methodCallAst ast node of type {@link TokenTypes#METHOD_CALL}
     * @return the identifier of the method call chain
     */
    private static String getChainIdentifier(DetailAST methodCallAst) {
        final StringBuilder identifier = new StringBuilder(64);
        appendIdentifier(identifier, methodCallAst);
        return identifier.toString();
    }

    /**
     * Recursively appends the identifier of {@code ast}.
     *
     * @param identifier the identifier to append to
     * @param ast the node to recurse from
     */
    private static void appendIdentifier(StringBuilder identifier, DetailAST ast) {
        switch (ast.getType()) {
            case TokenTypes.DOT:
                appendDotIdentifier(identifier, ast);
                break;
            case TokenTypes.TYPECAST:
                appendTypecastIdentifier(identifier, ast);
                break;
            case TokenTypes.LITERAL_NEW:
                appendNewIdentifier(identifier, ast);
                break;
            case TokenTypes.METHOD_CALL:
            case TokenTypes.INDEX_OP:
                appendIdentifier(identifier, ast.getFirstChild());
                break;
            default:
                identifier.append(ast.getText());
                if (isArrayTypeDeclarationStart(ast.getNextSibling())) {
                    appendBrackets(identifier, ast);
                }
                break;
        }
    }

    /**
     * Appends the identifier of a constructor call: the type name, without the type annotations.
     *
     * @param identifier the identifier to append to
     * @param newAst ast node of type {@link TokenTypes#LITERAL_NEW}
     */
    private static void appendNewIdentifier(StringBuilder identifier, DetailAST newAst) {
        DetailAST typeAst = newAst.getFirstChild();
        if (typeAst.getType() == TokenTypes.ANNOTATIONS) {
            typeAst = typeAst.getNextSibling();
        }
        appendIdentifier(identifier, typeAst);
    }

    /**
     * Appends the identifier of a dot ast.
     *
     * @param identifier the identifier to append to
     * @param dotAst ast node of type {@link TokenTypes#DOT}
     */
    private static void appendDotIdentifier(StringBuilder identifier, DetailAST dotAst) {
        DetailAST firstChildToExtract = dotAst.getFirstChild();
        while (firstChildToExtract.getType() == TokenTypes.LPAREN) {
            firstChildToExtract = firstChildToExtract.getNextSibling();
        }
        appendIdentifier(identifier, firstChildToExtract);
        identifier.append('.');
        DetailAST secondChildToExtract = firstChildToExtract.getNextSibling();
        while (secondChildToExtract.getType() == TokenTypes.RPAREN
                || secondChildToExtract.getType() == TokenTypes.TYPE_ARGUMENTS
                || secondChildToExtract.getType() == TokenTypes.ANNOTATIONS) {
            secondChildToExtract = secondChildToExtract.getNextSibling();
        }
        appendIdentifier(identifier, secondChildToExtract);
        appendBrackets(identifier, dotAst);
    }

    /**
     * Appends the identifier of a typecast ast, which is the identifier of the expression
     * that is cast.
     *
     * @param identifier the identifier to append to
     * @param typecastAst ast node of type {@link TokenTypes#TYPECAST}
     */
    private static void appendTypecastIdentifier(StringBuilder identifier,
            DetailAST typecastAst) {
        DetailAST childAst = typecastAst.getFirstChild().getNextSibling();
        while (childAst.getType() == TokenTypes.LPAREN
                || childAst.getType() == TokenTypes.RPAREN) {
            childAst = childAst.getNextSibling();
        }
        appendIdentifier(identifier, childAst);
    }

    /**
     * Whether {@code ast} starts an array type declaration.
     *
     * @param ast the next sibling of the type ast we are building an identifier for
     * @return {@code true} if it is array type declaration start
     */
    private static boolean isArrayTypeDeclarationStart(DetailAST ast) {
        return ast != null
                && (ast.getType() == TokenTypes.ARRAY_DECLARATOR
                    || ast.getType() == TokenTypes.ANNOTATIONS)
                && isArrayTypeDeclaration(ast);
    }

    /**
     * Checks an {@code ARRAY_DECLARATOR} ast to verify that it is not an
     * array initialization, i.e. 'new int [2][2]'. We do this by
     * making sure that no 'EXPR' token exists in this branch.
     *
     * @param arrayDeclarator the first ARRAY_DECLARATOR token in the ast
     * @return true if ast is an array type declaration
     */
    private static boolean isArrayTypeDeclaration(DetailAST arrayDeclarator) {
        DetailAST expression = arrayDeclarator;
        while (expression != null) {
            if (expression.getType() == TokenTypes.EXPR) {
                break;
            }
            expression = expression.getFirstChild();
        }
        return expression == null;
    }

    /**
     * Appends the brackets of an array type to an identifier.
     *
     * @param identifier the identifier to append brackets to
     * @param ast the type ast we are building an identifier for
     */
    private static void appendBrackets(StringBuilder identifier, DetailAST ast) {
        final int bracketCount =
                ast.getParent().getChildCount(TokenTypes.ARRAY_DECLARATOR);
        for (int index = 0; index < bracketCount; index++) {
            identifier.append("[]");
        }
    }

}
