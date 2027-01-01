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


public class StringAnalyzerJava2 extends StringAnalyzer3 {


    public class TokenType2 extends TokenExpression2 {
        private int bracketsCount;

        public TokenType2() {
            super(false);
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
            super(false);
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
                || input.charAt(i) == ','));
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
        public static final int endOfInstructionSemiColon = 1024;
        public static final int operatorToken = 2048;
        public boolean operator;
        public boolean numberDouble;
        public boolean numberFloat;
        public boolean numberBoolean;
        public boolean numberString;
        public boolean numberChar;
        protected int passBrackets;
        private int current = -1;
        protected boolean consumeSemiColon = true;


        public TokenExpression2() {
            super();
            this.consumeSemiColon = true;
        }

        public TokenExpression2(boolean consumeSemiColon) {
            super();
            this.consumeSemiColon = consumeSemiColon;
        }

        public boolean isConsumeSemiColon() {
            return consumeSemiColon;
        }

        public void setConsumeSemiColon(boolean consumeSemiColon) {
            this.consumeSemiColon = consumeSemiColon;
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
            if (c == '[') {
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
            if (consumeSemiColon && input.charAt(position) == ';') {
                expressions.add(new DataExpression(endOfInstructionSemiColon, ";"));
                name = ";";
                mPosition = position + 1;
                setSuccessful(true);
                return processNext(input, position + 1);
            }
            if (nextTokenCharsListConditionTrue(input, position) || (!consumeSemiColon && input.charAt(position) == ';')) {
                setSuccessful(false);
                return position;
            }
            int endPos = parseExpressionInto(input, position, expressions);
            if (endPos <= position || expressions.isEmpty()) {
                setSuccessful(false);
                return position;
            }
            if (consumeSemiColon) {
                int afterSpaces = endPos;
                while (afterSpaces < input.length() && (input.charAt(afterSpaces) == ' ' || input.charAt(afterSpaces) == '\t')) {
                    afterSpaces++;
                }
                if (afterSpaces < input.length() && input.charAt(afterSpaces) == ';') {
                    expressions.add(new DataExpression(endOfInstructionSemiColon, ";"));
                    endPos = afterSpaces + 1;
                }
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
            return new TokenExpression2(this.consumeSemiColon);
        }

        public String[] getBrackets() {
            return brackets;
        }

        public void setBrackets(String[] brackets) {
            this.brackets = brackets;
        }

        public void next(StringBuilder sb, DataExpression it, StringAnalyzerJava2
                .TokenExpression2 current) {
            if (it.type() == StringAnalyzerJava2.TokenExpression2.methodName) {
                if (sb.length() == 0 || sb.charAt(sb.length() - 1) != ' ') {
                    sb.append(getConstruct().debugString(isDebug, "."));
                }
                sb.append(getConstruct().debugString(isDebug, it.expression()));
            } else if (it.type() == StringAnalyzerJava2.TokenExpression2.methodCallArgument) {
                sb.append(getConstruct().debugString(isDebug, "("));
                sb.append(getConstruct().debugString(isDebug, it.expression()));
                sb.append(getConstruct().debugString(isDebug, ")"));
            } else if (it.type() == StringAnalyzerJava2.TokenExpression2.classArrayAccess) {
                sb.append(getConstruct().debugString(isDebug, "[")).append(getConstruct().debugString(isDebug, it.expression())).append(getConstruct().debugString(isDebug, "]"));
                if (current.passBrackets > 0) {
                    for (int n = 0; n < current.passBrackets; n += 2) {
                        sb.append(getConstruct().debugString(isDebug, "["));
                        sb.append(getConstruct().debugString(isDebug, it.expression()));
                        sb.append(getConstruct().debugString(isDebug, "]"));
                    }
                }
            } else if (it.type() == StringAnalyzerJava2.TokenExpression2.variable
                    || it.type() == StringAnalyzerJava2.TokenExpression2.argumentValue
                    || it.type() == StringAnalyzerJava2.TokenExpression2.classArrayNew
                    || it.type() == StringAnalyzerJava2.TokenExpression2.classClassNew) {
                if (sb.length() == 0 || sb.charAt(sb.length() - 1) != ' ') {
                    sb.append(getConstruct().debugString(isDebug, "."));
                }
                sb.append(getConstruct().debugString(isDebug, it.expression()));
            } else if (it.type() == StringAnalyzerJava2.TokenExpression2.operatorToken) {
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
            } else if (it.type() == TokenExpression2.endOfInstructionSemiColon) {
                sb.append(getConstruct().debugString(isDebug, ";"));
            } else if (it.type() == StringAnalyzerJava2.TokenExpression2.dotCall) {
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
            return sb.toString();
        }
    }


    public class TokenNameDeclaration2 extends TokenName {
        private String[] brackets = new String[7];

        public TokenNameDeclaration2() {
            super();
        }

        @Override
        public Token copy(Token token) {
            return new TokenNameDeclaration2();
        }

    }

    public class FirstTokenOrOneNext extends MultiTokenMandatory {
        public FirstTokenOrOneNext(Token... values) {
            super(values);
        }

        @Override
        public int parse(String input, int position) {
            if (position >= input.length() || input.substring(position).trim().isEmpty()) {
                mPosition = position;
                setSuccessful(false);
                return position;
            }
            if (choices.isEmpty()) {
                setSuccessful(false);
                return position;
            }
            position = skipBlanks(input, position);
            boolean anyOk = false;
            int position1 = position;
            for (int j = 0; j < choices.size(); j++) {
                Token token = choices.get(j);
                int candidatePos = token.parse(input, position1);
                if (token.isSuccessful()) {
                    position1 = candidatePos;
                    anyOk = true;
                }
            }
            if (anyOk) {
                action();
                setSuccessful(true);
                return processNext(input, position1);
            }
            setSuccessful(false);
            return position;
        }
    }

    /**
     * Word-boundary-aware keyword token (unlike TokenString, prevents "fun" from matching "func1").
     */
    public class TokenKeyword extends TokenString {
        public TokenKeyword(String keyword) {
            super(keyword);
        }

        @Override
        public int parse(String input, int position) {
            if (position >= input.length() || input.substring(position).trim().isEmpty()) {
                mPosition = position;
                setSuccessful(false);
                return position;
            }
            position = skipBlanks(input, position);
            if (position < input.length() && input.startsWith(name, position)) {
                int end = position + name.length();
                if (end >= input.length()
                        || !(Character.isLetterOrDigit(input.charAt(end)) || input.charAt(end) == '_' || input.charAt(end) == '$')) {
                    setSuccessful(true);
                    return processNext(input, end);
                }
            }
            setSuccessful(false);
            return position;
        }

        @Override
        public Token copy(Token token) {
            return new TokenKeyword(this.name);
        }
    }

    /**
     * Optional semicolon token for Kotlin (consumes ';' if present; otherwise succeeds at end of statement/block).
     */
    public class TokenOptionalSemiColon extends Token {
        @Override
        public int parse(String input, int position) {
            int pos = position;
            while (pos < input.length() && (input.charAt(pos) == ' ' || input.charAt(pos) == '\t')) {
                pos++;
            }
            if (pos < input.length() && input.charAt(pos) == ';') {
                pos++;
            }
            mPosition = pos;
            setSuccessful(true);
            return processNext(input, pos);
        }

        @Override
        public Token copy(Token token) {
            return new TokenOptionalSemiColon();
        }
    }

    /**
     * Parses a Kotlin source snippet into {@link #getConstruct()} supporting
     * package/import headers, classes, val/var properties, fun declarations,
     * if/else, while, for (item in iterable), return, and expressions.
     */
    public int parseKotlin(String input) {
        if (input == null) {
            return 0;
        }
        int pos = 0;
        Token commentSkipper = new Token() {
        };
        pos = commentSkipper.skipBlanks(input, pos);

        TokenKeyword pkgKw = new TokenKeyword("package");
        TokenQualifiedName pkgName = new TokenQualifiedName();
        pkgKw.addToken(pkgName);
        if (pos < input.length() && input.startsWith("package", pos)) {
            int nextPos = pkgKw.parse(input, pos);
            if (pkgKw.isSuccessful()) {
                getConstruct().packageName = pkgName.getName();
                getConstruct().currentClass.setPackageName(pkgName.getName());
                pos = new TokenOptionalSemiColon().parse(input, nextPos);
            }
        }

        while (pos < input.length()) {
            pos = commentSkipper.skipBlanks(input, pos);
            if (pos >= input.length()) break;
            TokenKeyword impKw = new TokenKeyword("import");
            TokenQualifiedName impName = new TokenQualifiedName();
            impKw.addToken(impName);
            int nextPos = impKw.parse(input, pos);
            if (impKw.isSuccessful()) {
                pos = new TokenOptionalSemiColon().parse(input, nextPos);
            } else {
                break;
            }
        }

        while (pos < input.length()) {
            pos = commentSkipper.skipBlanks(input, pos);
            if (pos >= input.length()) break;
            // Optional visibility/open/data modifiers before class
            for (String mod : List.of("public", "private", "internal", "open", "data", "abstract")) {
                TokenKeyword modTok = new TokenKeyword(mod);
                int mp = modTok.parse(input, pos);
                if (modTok.isSuccessful()) {
                    pos = commentSkipper.skipBlanks(input, mp);
                }
            }
            TokenKeyword classKw = new TokenKeyword("class");
            TokenName2 classNameTok = new TokenName2();
            classKw.addToken(classNameTok);
            int afterHeader = classKw.parse(input, pos);
            if (!classKw.isSuccessful()) {
                break;
            }
            Class ktClass = new Class();
            ktClass.setPackageName(getConstruct().packageName);
            ktClass.setName(classNameTok.getName());
            getConstruct().currentClass = ktClass;
            if (getConstruct().classesWithName(ktClass.getName()).isEmpty()) {
                getConstruct().classes.add(ktClass);
            }
            pos = commentSkipper.skipBlanks(input, afterHeader);

            // Optional primary constructor (...) before '{'
            if (pos < input.length() && input.charAt(pos) == '(') {
                TokenExpression2 helper = new TokenExpression2(false);
                int closeParen = helper.findMatchingDelimiter(input, pos, '(', ')');
                if (closeParen > pos) {
                    pos = commentSkipper.skipBlanks(input, closeParen + 1);
                }
            }
            // Optional ': SuperType'
            if (pos < input.length() && input.charAt(pos) == ':') {
                pos++;
                while (pos < input.length() && input.charAt(pos) != '{') {
                    pos++;
                }
            }
            if (pos < input.length() && input.charAt(pos) == '{') {
                pos++;
                pos = parseKotlinClassBody(input, pos, ktClass, commentSkipper);
            }
        }
        mPosition = pos;
        return pos;
    }

    private int parseKotlinClassBody(String input, int pos, Class ktClass, Token skipper) {
        while (pos < input.length()) {
            pos = skipper.skipBlanks(input, pos);
            if (pos >= input.length()) break;
            if (input.charAt(pos) == '}') {
                return pos + 1;
            }
            for (String mod : List.of("public", "private", "protected", "internal", "override", "open")) {
                TokenKeyword modTok = new TokenKeyword(mod);
                int mp = modTok.parse(input, pos);
                if (modTok.isSuccessful()) {
                    pos = skipper.skipBlanks(input, mp);
                }
            }
            TokenKeyword funKw = new TokenKeyword("fun");
            int afterFun = funKw.parse(input, pos);
            if (funKw.isSuccessful()) {
                TokenName2 fnName = new TokenName2();
                int afterName = fnName.parse(input, afterFun);
                if (!fnName.isSuccessful()) break;
                Method method = new Method();
                method.setName(fnName.getName());
                pos = skipper.skipBlanks(input, afterName);
                if (pos < input.length() && input.charAt(pos) == '(') {
                    TokenExpression2 helper = new TokenExpression2(false);
                    int pClose = helper.findMatchingDelimiter(input, pos, '(', ')');
                    if (pClose > pos) {
                        String paramsRaw = input.substring(pos + 1, pClose).trim();
                        if (!paramsRaw.isEmpty()) {
                            for (String paramDecl : paramsRaw.split(",")) {
                                String trimmed = paramDecl.trim();
                                int colonIdx = trimmed.indexOf(':');
                                if (colonIdx > 0) {
                                    Variable v = new Variable();
                                    String pName = trimmed.substring(0, colonIdx).trim();
                                    String pType = trimmed.substring(colonIdx + 1).trim();
                                    v.setName(pName);
                                    v.setClassStr(pType);
                                    method.getParameterList().add(v);
                                }
                            }
                        }
                        pos = skipper.skipBlanks(input, pClose + 1);
                    }
                }
                Variable returnVar = new Variable();
                if (pos < input.length() && input.charAt(pos) == ':') {
                    TokenType2 retType = new TokenType2();
                    int afterRet = retType.parse(input, pos + 1);
                    if (retType.isSuccessful()) {
                        returnVar.setClassStr(retType.getName());
                        pos = skipper.skipBlanks(input, afterRet);
                    }
                } else {
                    returnVar.setClassStr("Unit");
                }
                method.setOfClass(returnVar);
                getConstruct().currentMethod = method;
                if (pos < input.length() && input.charAt(pos) == '{') {
                    pos = parseKotlinInstructionBlock(input, pos + 1, method.getInstructions(), skipper);
                }
                ktClass.getMethodList().add(method);
                continue;
            }

            TokenKeyword valKw = new TokenKeyword("val");
            TokenKeyword varKw = new TokenKeyword("var");
            int afterDecl = valKw.parse(input, pos);
            boolean isDecl = valKw.isSuccessful();
            if (!isDecl) {
                afterDecl = varKw.parse(input, pos);
                isDecl = varKw.isSuccessful();
            }
            if (isDecl) {
                TokenName2 varName = new TokenName2();
                int afterVarName = varName.parse(input, afterDecl);
                if (varName.isSuccessful()) {
                    Variable field = new Variable();
                    field.setName(varName.getName());
                    pos = skipper.skipBlanks(input, afterVarName);
                    if (pos < input.length() && input.charAt(pos) == ':') {
                        TokenType2 fieldType = new TokenType2();
                        int afterType = fieldType.parse(input, pos + 1);
                        if (fieldType.isSuccessful()) {
                            field.setClassStr(fieldType.getName());
                            pos = skipper.skipBlanks(input, afterType);
                        }
                    }
                    if (pos < input.length() && input.charAt(pos) == '=') {
                        pos = consumeKotlinLineOrStatement(input, pos + 1);
                    } else {
                        pos = new TokenOptionalSemiColon().parse(input, pos);
                    }
                    ktClass.getVariableList().add(field);
                    continue;
                }
            }
            break;
        }
        return pos;
    }

    private int parseKotlinInstructionBlock(String input, int pos, InstructionBlock block, Token skipper) {
        while (pos < input.length()) {
            pos = skipper.skipBlanks(input, pos);
            if (pos >= input.length()) break;
            if (input.charAt(pos) == '}') {
                return pos + 1;
            }
            if (input.charAt(pos) == ';') {
                pos++;
                continue;
            }
            TokenKeyword ifKw = new TokenKeyword("if");
            int afterIf = ifKw.parse(input, pos);
            if (ifKw.isSuccessful()) {
                TokenLogicalExpression condTok = new TokenLogicalExpression();
                int afterCond = condTok.parse(input, afterIf);
                if (condTok.isSuccessful()) {
                    ControlledInstructions.If ifNode = new ControlledInstructions.If(condTok.expression);
                    pos = skipper.skipBlanks(input, afterCond);
                    if (pos < input.length() && input.charAt(pos) == '{') {
                        pos = parseKotlinInstructionBlock(input, pos + 1, ifNode, skipper);
                    } else {
                        pos = parseKotlinSingleInstruction(input, pos, ifNode, skipper);
                    }
                    pos = skipper.skipBlanks(input, pos);
                    TokenKeyword elseKw = new TokenKeyword("else");
                    int afterElse = elseKw.parse(input, pos);
                    if (elseKw.isSuccessful()) {
                        pos = skipper.skipBlanks(input, afterElse);
                        if (pos < input.length() && input.charAt(pos) == '{') {
                            pos = parseKotlinInstructionBlock(input, pos + 1, ifNode.instructionsElse, skipper);
                        } else {
                            pos = parseKotlinSingleInstruction(input, pos, ifNode.instructionsElse, skipper);
                        }
                    }
                    block.getInstructionList().add(ifNode);
                    continue;
                }
            }

            TokenKeyword whileKw = new TokenKeyword("while");
            int afterWhile = whileKw.parse(input, pos);
            if (whileKw.isSuccessful()) {
                TokenLogicalExpression condTok = new TokenLogicalExpression();
                int afterCond = condTok.parse(input, afterWhile);
                if (condTok.isSuccessful()) {
                    ControlledInstructions.While whileNode = new ControlledInstructions.While(condTok.expression);
                    pos = skipper.skipBlanks(input, afterCond);
                    if (pos < input.length() && input.charAt(pos) == '{') {
                        pos = parseKotlinInstructionBlock(input, pos + 1, whileNode, skipper);
                    } else {
                        pos = parseKotlinSingleInstruction(input, pos, whileNode, skipper);
                    }
                    block.getInstructionList().add(whileNode);
                    continue;
                }
            }

            TokenKeyword forKw = new TokenKeyword("for");
            int afterFor = forKw.parse(input, pos);
            if (forKw.isSuccessful()) {
                pos = skipper.skipBlanks(input, afterFor);
                if (pos < input.length() && input.charAt(pos) == '(') {
                    TokenExpression2 helper = new TokenExpression2(false);
                    int pClose = helper.findMatchingDelimiter(input, pos, '(', ')');
                    if (pClose > pos) {
                        String header = input.substring(pos + 1, pClose).trim();
                        int inIdx = header.indexOf(" in ");
                        Instruction loopVarInstr = new Instruction();
                        String iterExpr = header;
                        if (inIdx > 0) {
                            String vName = header.substring(0, inIdx).trim();
                            iterExpr = header.substring(inIdx + 4).trim();
                            loopVarInstr.setName(vName);
                            loopVarInstr.setType("val");
                            loopVarInstr.getExpression().setLeftHand(vName);
                        }
                        ControlledInstructions.For forNode = new ControlledInstructions.For(loopVarInstr, iterExpr);
                        pos = skipper.skipBlanks(input, pClose + 1);
                        if (pos < input.length() && input.charAt(pos) == '{') {
                            pos = parseKotlinInstructionBlock(input, pos + 1, forNode, skipper);
                        } else {
                            pos = parseKotlinSingleInstruction(input, pos, forNode, skipper);
                        }
                        block.getInstructionList().add(forNode);
                        continue;
                    }
                }
            }

            pos = parseKotlinSingleInstruction(input, pos, block, skipper);
        }
        return pos;
    }

    private int parseKotlinSingleInstruction(String input, int pos, InstructionBlock block, Token skipper) {
        pos = skipper.skipBlanks(input, pos);
        if (pos >= input.length() || input.charAt(pos) == '}') {
            return pos;
        }
        Instruction instr = new Instruction();
        TokenKeyword retKw = new TokenKeyword("return");
        int afterRet = retKw.parse(input, pos);
        if (retKw.isSuccessful()) {
            instr.setName("return");
            int nextPos = consumeKotlinLineOrStatement(input, afterRet);
            String expr = input.substring(afterRet, nextPos).replace(";", "").trim();
            instr.getExpression().setExpression(expr);
            block.getInstructionList().add(instr);
            return nextPos;
        }

        TokenKeyword valKw = new TokenKeyword("val");
        TokenKeyword varKw = new TokenKeyword("var");
        int afterDecl = valKw.parse(input, pos);
        String declKind = valKw.isSuccessful() ? "val" : null;
        if (declKind == null) {
            afterDecl = varKw.parse(input, pos);
            if (varKw.isSuccessful()) declKind = "var";
        }
        if (declKind != null) {
            TokenName2 varName = new TokenName2();
            int afterName = varName.parse(input, afterDecl);
            if (varName.isSuccessful()) {
                instr.setType(declKind);
                instr.setName(varName.getName());
                instr.getExpression().setLeftHand(varName.getName());
                pos = skipper.skipBlanks(input, afterName);
                if (pos < input.length() && input.charAt(pos) == ':') {
                    TokenType2 tTok = new TokenType2();
                    int afterType = tTok.parse(input, pos + 1);
                    if (tTok.isSuccessful()) {
                        instr.setType(tTok.getName());
                        pos = skipper.skipBlanks(input, afterType);
                    }
                }
                if (pos < input.length() && input.charAt(pos) == '=') {
                    int startExpr = skipper.skipBlanks(input, pos + 1);
                    int endStmt = consumeKotlinLineOrStatement(input, startExpr);
                    String expr = input.substring(startExpr, endStmt).replace(";", "").trim();
                    instr.getExpression().setExpression(expr);
                    block.getInstructionList().add(instr);
                    return endStmt;
                }
                pos = new TokenOptionalSemiColon().parse(input, pos);
                block.getInstructionList().add(instr);
                return pos;
            }
        }

        int endStmt = consumeKotlinLineOrStatement(input, pos);
        String stmtText = input.substring(pos, endStmt).replace(";", "").trim();
        if (!stmtText.isEmpty()) {
            int eqIdx = stmtText.indexOf('=');
            if (eqIdx > 0 && eqIdx + 1 < stmtText.length() && stmtText.charAt(eqIdx + 1) != '='
                    && stmtText.charAt(eqIdx - 1) != '!' && stmtText.charAt(eqIdx - 1) != '<' && stmtText.charAt(eqIdx - 1) != '>') {
                String lhs = stmtText.substring(0, eqIdx).trim();
                String rhs = stmtText.substring(eqIdx + 1).trim();
                instr.setName(lhs);
                instr.getExpression().setLeftHand(lhs);
                instr.getExpression().setExpression(rhs);
            } else {
                instr.getExpression().setExpression(stmtText);
            }
            block.getInstructionList().add(instr);
        }
        return endStmt;
    }

    private int consumeKotlinLineOrStatement(String input, int pos) {
        int i = pos;
        int parenDepth = 0;
        int bracketDepth = 0;
        boolean inStr = false;
        boolean inChr = false;
        while (i < input.length()) {
            char c = input.charAt(i);
            if (inStr) {
                if (c == '\\' && i + 1 < input.length()) {
                    i += 2;
                    continue;
                }
                if (c == '"') inStr = false;
            } else if (inChr) {
                if (c == '\\' && i + 1 < input.length()) {
                    i += 2;
                    continue;
                }
                if (c == '\'') inChr = false;
            } else {
                if (c == '"') inStr = true;
                else if (c == '\'') inChr = true;
                else if (c == '(') parenDepth++;
                else if (c == ')' && parenDepth > 0) parenDepth--;
                else if (c == '[') bracketDepth++;
                else if (c == ']' && bracketDepth > 0) bracketDepth--;
                else if (parenDepth == 0 && bracketDepth == 0) {
                    if (c == ';') {
                        return i + 1;
                    }
                    if (c == '\n' || c == '}') {
                        return i;
                    }
                }
            }
            i++;
        }
        return i;
    }
}
