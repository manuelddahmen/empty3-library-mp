/*
 *
 *  *
 *  *  * Copyright (c) 2025. Manuel Daniel Dahmen
 *  *  *
 *  *  *
 *  *  *    Copyright 2024 Manuel Daniel Dahmen
 *  *  *
 *  *  *    Licensed under the Apache License, Version 2.0 (the "License");
 *  *  *    you may not use this file except in compliance with the License.
 *  *  *    You may obtain a copy of the License at
 *  *  *
 *  *  *        http://www.apache.org/licenses/LICENSE-2.0
 *  *  *
 *  *  *    Unless required by applicable law or agreed to in writing, software
 *  *  *    distributed under the License is distributed on an "AS IS" BASIS,
 *  *  *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  *  *    See the License for the specific language governing permissions and
 *  *  *    limitations under the License.
 *  *
 *  *
 *
 *
 *
 *  * Created by Manuel D Dahmen 2026
 *
 *
 */

package one.empty3.library1.tree;

import java.util.ArrayList;
import java.util.List;


public class StringAnalyzerJava1 extends StringAnalyzer3 {


    public class TokenType2 extends TokenExpression2 {
        private int bracketsCount;

        public TokenType2() {
            super();
        }

        public int getBracketsCount() {
            return bracketsCount;
        }

        public void setBracketsCount(int bracketsCount) {
            this.bracketsCount = bracketsCount;
        }

        @Override
        public int parse(String input, int position) {
            reinit();
            bracketsCount = 0;
            if (position >= input.length() || input.substring(position).trim().isEmpty()) {
                mPosition = position;
                setSuccessful(false);
                return position;
            }
            position = skipBlanks(input, position);
            if (position >= input.length()) {
                mPosition = position;
                setSuccessful(false);
                return position;
            }
            int i = position;
            if (!(Character.isLetter(input.charAt(i)) || input.charAt(i) == '_' || input.charAt(i) == '$')) {
                setSuccessful(false);
                return position;
            }
            StringBuilder typeBuilder = new StringBuilder();
            while (i < input.length()) {
                char c = input.charAt(i);
                if (Character.isLetterOrDigit(c) || c == '_' || c == '$') {
                    typeBuilder.append(c);
                    i++;
                } else if (c == '.' && i + 1 < input.length()
                        && (Character.isLetter(input.charAt(i + 1)) || input.charAt(i + 1) == '_' || input.charAt(i + 1) == '$')) {
                    typeBuilder.append(c);
                    i++;
                } else {
                    break;
                }
            }
            String baseName = typeBuilder.toString();
            if (baseName.isEmpty() || !containsNoKeyword(baseName) || "new".equals(baseName) || "return".equals(baseName)) {
                setSuccessful(false);
                return position;
            }
            // Optional generic arguments <...>
            if (i < input.length() && input.charAt(i) == '<') {
                int depth = 1;
                int g = i + 1;
                boolean validGeneric = true;
                while (g < input.length() && depth > 0) {
                    char gc = input.charAt(g);
                    if (gc == ';' || gc == '{' || gc == '}') {
                        validGeneric = false;
                        break;
                    }
                    if (gc == '<') depth++;
                    else if (gc == '>') depth--;
                    g++;
                }
                if (validGeneric && depth == 0) {
                    typeBuilder.append(input, i, g);
                    i = g;
                }
            }
            // Repeatable empty array brackets [] (allowing whitespace before/between)
            while (i < input.length()) {
                int scan = i;
                while (scan < input.length() && (input.charAt(scan) == ' ' || input.charAt(scan) == '\t')) {
                    scan++;
                }
                if (scan < input.length() && input.charAt(scan) == '[') {
                    int inner = scan + 1;
                    while (inner < input.length() && Character.isWhitespace(input.charAt(inner))) {
                        inner++;
                    }
                    if (inner < input.length() && input.charAt(inner) == ']') {
                        if (bracketsCount < brackets.length) {
                            brackets[bracketsCount] = "[]";
                        }
                        bracketsCount++;
                        passBrackets += 2;
                        typeBuilder.append("[]");
                        i = inner + 1;
                        continue;
                    }
                }
                break;
            }
            // Optional Kotlin nullable suffix '?'
            if (i < input.length() && input.charAt(i) == '?') {
                typeBuilder.append('?');
                i++;
            }
            String fullType = typeBuilder.toString();
            setName(fullType);
            expressions.add(new DataExpression(classNameReference, fullType));
            mPosition = i;
            setSuccessful(true);
            return processNext(input, i);
        }

        @Override
        public String toString() {
            return name != null ? name : "";
        }

        @Override
        public Token copy(Token token) {
            TokenType2 copy = new TokenType2();
            copy.setName(this.name);
            copy.bracketsCount = this.bracketsCount;
            copy.passBrackets = this.passBrackets;
            return super.copy(copy);
        }
    }

    public class TokenName2 extends TokenExpression2 {
        public TokenName2() {
            super();
        }

        @Override
        public int parse(String input, int position) {
            reinit();
            if (position >= input.length() || input.substring(position).trim().isEmpty()) {
                mPosition = position;
                setSuccessful(false);
                return position;
            }
            position = skipBlanks(input, position);
            if (position >= input.length()) {
                mPosition = position;
                setSuccessful(false);
                return position;
            }
            int i = position;
            if (!(Character.isLetter(input.charAt(i)) || input.charAt(i) == '_' || input.charAt(i) == '$')) {
                setSuccessful(false);
                return position;
            }
            while (i < input.length()) {
                char c = input.charAt(i);
                if (Character.isLetterOrDigit(c) || c == '_' || c == '$') {
                    i++;
                } else if (c == '.' && i + 1 < input.length()
                        && (Character.isLetter(input.charAt(i + 1)) || input.charAt(i + 1) == '_' || input.charAt(i + 1) == '$')) {
                    i++;
                } else {
                    break;
                }
            }
            String parsed = input.substring(position, i);
            if (parsed.isEmpty() || !containsNoKeyword(parsed) || "new".equals(parsed) || "return".equals(parsed)) {
                setSuccessful(false);
                return position;
            }
            setName(parsed);
            expressions.add(new DataExpression(variable, parsed));
            mPosition = i;
            setSuccessful(true);
            return processNext(input, i);
        }

        @Override
        public String toString() {
            return name != null ? name : "";
        }

        @Override
        public Token copy(Token token) {
            TokenName2 copy = new TokenName2();
            copy.setName(this.name);
            return super.copy(copy);
        }
    }


    public class TokenTypeArrayOrNot extends Token {
        public TokenTypeArrayOrNot() {
            super();
        }
    }

    public class TokenArrayAccessor extends Token {
        public TokenArrayAccessor() {

        }
    }

    public class TokenConstructorArray extends Token {
        public TokenConstructorArray() {
            super();
        }
    }

    public class TokenMethodCall extends Token {
        public TokenMethodCall() {
            super();
        }
    }

    public class TokenConstructorCall extends Token {
        public TokenConstructorCall() {
            super();
        }
    }

    public class TokenConstructor extends Token {
        public TokenConstructor() {

        }

    }

    public class MultiTokenSequence extends Token {
        private final Token start;
        private final Token end;
        private final Token separator;
        private final Token tokenType;

        public MultiTokenSequence(Token start, Token end, Token separator, Token tokenType) {
            this.start = start;
            this.end = end;
            this.separator = separator;
            this.tokenType = tokenType;
        }

        @Override
        public int parse(String input, int position) {
            if (position >= input.length() || input.substring(position).trim().isEmpty()) {
                mPosition = position;
                setSuccessful(false);
                return position;
            }
            int position1 = start.parse(input, position);
            if (!start.isSuccessful()) {
                setSuccessful(false);
                return position;
            }
            int betweenTokens = 1;
            int safety = 0;
            while (betweenTokens > 0 && safety++ < input.length() + 10) {
                int iterStart = position1;
                int nextPos = end.parse(input, position1);
                if (end.isSuccessful()) {
                    betweenTokens--;
                    position1 = nextPos;
                    if (betweenTokens == 0) {
                        break;
                    }
                    continue;
                }
                nextPos = start.parse(input, position1);
                if (start.isSuccessful()) {
                    betweenTokens++;
                    position1 = nextPos;
                    continue;
                }
                nextPos = tokenType.parse(input, position1);
                if (tokenType.isSuccessful() && nextPos > position1) {
                    position1 = nextPos;
                    nextPos = separator.parse(input, position1);
                    if (separator.isSuccessful() && nextPos > position1) {
                        position1 = nextPos;
                    }
                    continue;
                }
                nextPos = separator.parse(input, position1);
                if (separator.isSuccessful() && nextPos > position1) {
                    position1 = nextPos;
                    continue;
                }
                if (position1 <= iterStart) {
                    setSuccessful(false);
                    return position;
                }
            }
            if (betweenTokens == 0) {
                setSuccessful(true);
                return processNext(input, position1);
            }
            setSuccessful(false);
            return position;
        }
    }


    private boolean nextTokenCharsListConditionTrue(String input, int i) {
        return i >= input.length() || ((input.charAt(i) == '}'
                || input.charAt(i) == ';' || input.charAt(i) == ','));
    }

    public class TokenExpression2 extends TokenName {
        protected List<DataExpression> expressions = new ArrayList<DataExpression>();
        protected List<DataExpression> bracketsExpressions = new ArrayList<DataExpression>();
        public String[] brackets = new String[7];
        public static final int methodCallArgument = 1;
        public static final int variable = 2;
        public static final int memberVariable = 4;
        public static final int dotCall = 8;
        public static final int classNameReference = 16;
        public static final int classArrayAccess = 32;
        public static final int classArrayNew = 64;
        public static final int classClassNew = 128;
        public static final int methodName = 256;
        public static final int argumentValue = 512;
        public static final int operatorToken = 2048;
        public boolean operator;
        public boolean numberDouble;
        public boolean numberFloat;
        public boolean numberBoolean;
        public boolean numberString;
        public boolean numberChar;
        protected int passBrackets;
        private int current = -1;


        public TokenExpression2() {
            super();
        }

        void reinit() {
            expressions = new ArrayList<DataExpression>();
            bracketsExpressions = new ArrayList<DataExpression>();
            brackets = new String[7];
            this.passBrackets = 0;
            name = null;
            operator = false;
            numberDouble = false;
            numberFloat = false;
            numberBoolean = false;
            numberString = false;
            numberChar = false;
            current = -1;
        }

        protected int findMatchingDelimiter(String input, int openPos, char openChar, char closeChar) {
            int depth = 1;
            int idx = openPos + 1;
            boolean inStr = false;
            boolean inChr = false;
            while (idx < input.length() && depth > 0) {
                char ch = input.charAt(idx);
                if (inStr) {
                    if (ch == '\\' && idx + 1 < input.length()) {
                        idx += 2;
                        continue;
                    }
                    if (ch == '"') inStr = false;
                } else if (inChr) {
                    if (ch == '\\' && idx + 1 < input.length()) {
                        idx += 2;
                        continue;
                    }
                    if (ch == '\'') inChr = false;
                } else {
                    if (ch == '"') inStr = true;
                    else if (ch == '\'') inChr = true;
                    else if (ch == openChar) depth++;
                    else if (ch == closeChar) depth--;
                }
                idx++;
            }
            return depth == 0 ? idx - 1 : -1;
        }

        protected String matchOperatorAt(String input, int pos) {
            if (pos >= input.length()) return null;
            String[] twoCharOps = {"==", "!=", "<=", ">=", "&&", "||", "+=", "-=", "*=", "/=", "%="};
            for (String op : twoCharOps) {
                if (input.startsWith(op, pos)) {
                    return op;
                }
            }
            char c = input.charAt(pos);
            if ("+-*/%<>=".indexOf(c) >= 0) {
                return String.valueOf(c);
            }
            return null;
        }

        protected int parseExpressionInto(String input, int pos, List<DataExpression> out) {
            pos = skipBlanks(input, pos);
            if (pos >= input.length()) {
                return -1;
            }
            char first = input.charAt(pos);
            if (first == '{' || first == '}' || first == ',' || first == ')' || first == ']' || first == ';') {
                return -1;
            }
            int i = pos;

            // Prefix unary operator(s): -, +, !, ~, ++, --
            while (i < input.length()) {
                if (input.startsWith("++", i) || input.startsWith("--", i)) {
                    out.add(new DataExpression(operatorToken, input.substring(i, i + 2)));
                    operator = true;
                    i = skipBlanks(input, i + 2);
                } else if (i < input.length() && "+-!~".indexOf(input.charAt(i)) >= 0) {
                    out.add(new DataExpression(operatorToken, String.valueOf(input.charAt(i))));
                    operator = true;
                    i = skipBlanks(input, i + 1);
                } else {
                    break;
                }
            }
            if (i >= input.length()) {
                return -1;
            }

            char c = input.charAt(i);
            // Primary term
            if (c == '[') {
                // Standalone array bracket pair e.g. "[]"
                int closeIdx = findMatchingDelimiter(input, i, '[', ']');
                if (closeIdx < 0) return -1;
                out.add(new DataExpression(classArrayAccess, input.substring(i + 1, closeIdx).trim()));
                i = closeIdx + 1;
            } else if (c == '(') {
                int closeIdx = findMatchingDelimiter(input, i, '(', ')');
                if (closeIdx < 0) return -1;
                out.add(new DataExpression(methodCallArgument, input.substring(i + 1, closeIdx).trim()));
                i = closeIdx + 1;
            } else if (c == '"') {
                int endStr = i + 1;
                while (endStr < input.length()) {
                    char sc = input.charAt(endStr);
                    if (sc == '\\' && endStr + 1 < input.length()) {
                        endStr += 2;
                        continue;
                    }
                    if (sc == '"') {
                        endStr++;
                        break;
                    }
                    endStr++;
                }
                out.add(new DataExpression(argumentValue, input.substring(i, endStr)));
                numberString = true;
                i = endStr;
            } else if (c == '\'') {
                int endChr = i + 1;
                while (endChr < input.length()) {
                    char cc = input.charAt(endChr);
                    if (cc == '\\' && endChr + 1 < input.length()) {
                        endChr += 2;
                        continue;
                    }
                    if (cc == '\'') {
                        endChr++;
                        break;
                    }
                    endChr++;
                }
                out.add(new DataExpression(argumentValue, input.substring(i, endChr)));
                numberChar = true;
                i = endChr;
            } else if (input.startsWith("new", i) && i + 3 < input.length() && Character.isWhitespace(input.charAt(i + 3))) {
                int afterNew = skipBlanks(input, i + 3);
                int tEnd = afterNew;
                while (tEnd < input.length() && (Character.isLetterOrDigit(input.charAt(tEnd)) || input.charAt(tEnd) == '_' || input.charAt(tEnd) == '.' || input.charAt(tEnd) == '$')) {
                    tEnd++;
                }
                if (tEnd == afterNew) return -1;
                String typeName = input.substring(afterNew, tEnd);
                int afterType = skipBlanks(input, tEnd);
                if (afterType < input.length() && input.charAt(afterType) == '[') {
                    int bEnd = findMatchingDelimiter(input, afterType, '[', ']');
                    if (bEnd < 0) return -1;
                    String sizeExpr = input.substring(afterType + 1, bEnd).trim();
                    out.add(new DataExpression(classArrayNew, "new " + typeName + "[" + sizeExpr + "]"));
                    i = bEnd + 1;
                } else if (afterType < input.length() && input.charAt(afterType) == '(') {
                    int pEnd = findMatchingDelimiter(input, afterType, '(', ')');
                    if (pEnd < 0) return -1;
                    String ctorArgs = input.substring(afterType + 1, pEnd).trim();
                    out.add(new DataExpression(classClassNew, "new " + typeName + "(" + ctorArgs + ")"));
                    i = pEnd + 1;
                } else {
                    out.add(new DataExpression(classClassNew, "new " + typeName));
                    i = tEnd;
                }
            } else if (Character.isDigit(c)) {
                int nEnd = i;
                while (nEnd < input.length() && (Character.isDigit(input.charAt(nEnd)) || input.charAt(nEnd) == '.')) {
                    nEnd++;
                }
                if (nEnd < input.length() && "fFdDlL".indexOf(input.charAt(nEnd)) >= 0) {
                    nEnd++;
                }
                out.add(new DataExpression(argumentValue, input.substring(i, nEnd)));
                numberDouble = true;
                i = nEnd;
            } else if (Character.isLetter(c) || c == '_' || c == '$') {
                boolean parsingChain = true;
                while (parsingChain && i < input.length()) {
                    int wStart = i;
                    while (i < input.length() && (Character.isLetterOrDigit(input.charAt(i)) || input.charAt(i) == '_' || input.charAt(i) == '$')) {
                        i++;
                    }
                    String ident = input.substring(wStart, i);
                    if (ident.isEmpty()) break;
                    if (name == null) {
                        setName(ident);
                    }
                    if (i < input.length() && input.charAt(i) == '(') {
                        out.add(new DataExpression(methodName, ident));
                        int pEnd = findMatchingDelimiter(input, i, '(', ')');
                        if (pEnd < 0) return -1;
                        String argSub = input.substring(i + 1, pEnd).trim();
                        out.add(new DataExpression(methodCallArgument, argSub));
                        i = pEnd + 1;
                        // Allow chained [idx] or (args) after method call
                        while (i < input.length() && input.charAt(i) == '[') {
                            int bEnd = findMatchingDelimiter(input, i, '[', ']');
                            if (bEnd < 0) return -1;
                            out.add(new DataExpression(classArrayAccess, input.substring(i + 1, bEnd).trim()));
                            i = bEnd + 1;
                        }
                    } else if (i < input.length() && input.charAt(i) == '[') {
                        out.add(new DataExpression(variable, ident));
                        while (i < input.length() && input.charAt(i) == '[') {
                            int bEnd = findMatchingDelimiter(input, i, '[', ']');
                            if (bEnd < 0) return -1;
                            out.add(new DataExpression(classArrayAccess, input.substring(i + 1, bEnd).trim()));
                            i = bEnd + 1;
                        }
                    } else {
                        out.add(new DataExpression(variable, ident));
                    }

                    // Trailing postfix ++ or --
                    if (input.startsWith("++", i) || input.startsWith("--", i)) {
                        out.add(new DataExpression(operatorToken, input.substring(i, i + 2)));
                        operator = true;
                        i += 2;
                    }

                    if (i < input.length() && input.charAt(i) == '.') {
                        i++;
                    } else {
                        parsingChain = false;
                    }
                }
            } else {
                return -1;
            }

            // Binary operator continuation (e.g. "c + b / a", "1+1", "i = i + 1")
            while (i < input.length()) {
                int j = i;
                while (j < input.length() && (input.charAt(j) == ' ' || input.charAt(j) == '\t')) {
                    j++;
                }
                String op = matchOperatorAt(input, j);
                if (op == null) {
                    break;
                }
                List<DataExpression> rhs = new ArrayList<>();
                int afterRhs = parseExpressionInto(input, j + op.length(), rhs);
                if (afterRhs > j + op.length() && !rhs.isEmpty()) {
                    out.add(new DataExpression(operatorToken, op));
                    out.addAll(rhs);
                    operator = true;
                    i = afterRhs;
                } else {
                    break;
                }
            }
            return i;
        }

        @Override
        public int parse(String input, int position) {
            reinit();
            if (position >= input.length() || input.substring(position).trim().isEmpty()) {
                mPosition = position;
                setSuccessful(false);
                name = "";
                return position;
            }
            position = skipBlanks(input, position);
            if (position >= input.length()) {
                mPosition = position;
                setSuccessful(false);
                name = "";
                return position;
            }
            if (nextTokenCharsListConditionTrue(input, position)) {
                setSuccessful(false);
                return position;
            }
            int endPos = parseExpressionInto(input, position, expressions);
            if (endPos <= position || expressions.isEmpty()) {
                setSuccessful(false);
                return position;
            }
            if (name == null) {
                name = expressions.get(0).expression();
            }
            mPosition = endPos;
            setSuccessful(true);
            return processNext(input, endPos);
        }

        public boolean isNotName2OrType2() {
            return !(this instanceof TokenType2) && !(this instanceof TokenName2);
        }

        public boolean isNotName2() {
            return !(this instanceof TokenName2);
        }

        public boolean isNotType2() {
            return !(this instanceof TokenType2);
        }


        @Override
        public Token copy(Token token) {
            return new TokenExpression2();
        }

        public String[] getBrackets() {
            return brackets;
        }

        public void setBrackets(String[] brackets) {
            this.brackets = brackets;
        }

        public void next(StringBuilder sb, DataExpression it, StringAnalyzerJava1.TokenExpression2 current) {
            if (it.type() == StringAnalyzerJava1.TokenExpression2.methodName) {
                if (sb.length() == 0 || sb.charAt(sb.length() - 1) != ' ') {
                    sb.append(getConstruct().debugString(isDebug, "."));
                }
                sb.append(getConstruct().debugString(isDebug, it.expression()));
            } else if (it.type() == StringAnalyzerJava1.TokenExpression2.methodCallArgument) {
                sb.append(getConstruct().debugString(isDebug, "("));
                sb.append(getConstruct().debugString(isDebug, it.expression()));
                sb.append(getConstruct().debugString(isDebug, ")"));
            } else if (it.type() == StringAnalyzerJava1.TokenExpression2.classArrayAccess) {
                sb.append(getConstruct().debugString(isDebug, "[")).append(getConstruct().debugString(isDebug, it.expression())).append(getConstruct().debugString(isDebug, "]"));
                if (current.passBrackets > 0) {
                    for (int n = 0; n < current.passBrackets; n += 2) {
                        sb.append(getConstruct().debugString(isDebug, "["));
                        sb.append(getConstruct().debugString(isDebug, it.expression()));
                        sb.append(getConstruct().debugString(isDebug, "]"));
                    }
                }
            } else if (it.type() == StringAnalyzerJava1.TokenExpression2.variable
                    || it.type() == StringAnalyzerJava1.TokenExpression2.argumentValue
                    || it.type() == StringAnalyzerJava1.TokenExpression2.classArrayNew
                    || it.type() == StringAnalyzerJava1.TokenExpression2.classClassNew) {
                if (sb.length() == 0 || sb.charAt(sb.length() - 1) != ' ') {
                    sb.append(getConstruct().debugString(isDebug, "."));
                }
                sb.append(getConstruct().debugString(isDebug, it.expression()));
            } else if (it.type() == StringAnalyzerJava1.TokenExpression2.operatorToken) {
                String op = it.expression();
                if ("++".equals(op) || "--".equals(op)) {
                    sb.append(getConstruct().debugString(isDebug, op));
                } else {
                    if (sb.length() == 0) {
                        sb.append(".");
                    } else if (sb.charAt(sb.length() - 1) != ' ') {
                        sb.append(" ");
                    }
                    sb.append(getConstruct().debugString(isDebug, op)).append(" ");
                }
            } else if (it.type() == StringAnalyzerJava1.TokenExpression2.dotCall) {
                // dotCall handled in chain
            }
        }

        @Override
        public String toString() {
            TokenExpression2 te = this;
            StringBuilder sb = new StringBuilder();
            sb.append(isDebug ? "{" : "");
            te.expressions.forEach(it -> next(sb, it, te));
            sb.append(isDebug ? "}" : "");

            if (hasNextToken() && getNextToken().getElem(0) != null) {
                sb.append(getConstruct().debugString(isDebug, " "))
                        .append(getNextToken().getElem(0).toString());
            }
            if (sb.toString().isEmpty()) {
                return "";
            }
            return sb.toString();
        }
    }


    public class TokenNameDeclaration2 extends TokenName {
        private String[] brackets = new String[7];

        public TokenNameDeclaration2() {
            super();
        }

        /*

                @Override
                public int parse(String input, int position) {
                    if (position >= input.length() || input.substring(position).trim().isEmpty()) {
                        mPosition = position;
                        setSuccessful(false);
                        throw new RuntimeException(getClass() + " : position>=input.length()");
                    }
                    position = skipBlanks(input, position);
                    int position1 = position;
                    int i = position1;
                    int[] i1 = new int[14];
                    boolean passed = false;
                    int iWord = i;
                    int passBrackets = 0;
                    while (i < input.length() && (((Character.isLetterOrDigit(input.charAt(i))
                            || Character.isAlphabetic(input.charAt(i))
                            || input.charAt(i) == '_' || input.charAt(i) == '.' //|| Character.isWhitespace(input.charAt(i)
                            || input.charAt(i) == '[')))) {
                        passed = true;
                        i++;
                    }
                    if (i > position1 && Character.isLetter(input.charAt(position1)))
                        iWord = i;
                    boolean bStart = false;
                    while (i < input.length() && (((Character.isWhitespace(input.charAt(i))) || (input.charAt(i) == '[') || (input.charAt(i) == ']')))) {
                        if (input.charAt(i) == '[' && !bStart) {
                            bStart = true;
                            i1[passBrackets] = i;
                        }
                        if (input.charAt(i) == ']' && bStart) {
                            bStart = false;
                            i1[passBrackets + 1] = i;
                            passBrackets += 2;
                        }
                        i++;
                    }

                    if (passed && containsNoKeyword(input.substring(position1, iWord))) {
                        if (!input.substring(position1, iWord).isEmpty()) {
                            setName(input.substring(position1, iWord));

                        }
                    }
                    for (int j = 0; j < passBrackets; j += 2) {
                        brackets[j / 2] = input.substring(i1[j], i1[j + 1]);
                    }
                    if (i == position1 || name == null || name.isEmpty()) {
                        setSuccessful(false);
                        return position1;
                    } else {
                        setSuccessful(true);
                        return processNext(input, i);
                    }
                }
        */
        @Override
        public Token copy(Token token) {
            return new TokenQualifiedName();
        }

    }
}
