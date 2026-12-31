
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

import one.empty3.library.StructureMatrix;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;


/**
 * Represents a mathematical expression tree.
 * Created by Manuel Dahmen on 15-12-16.
 * Updated by Manuel Dahmen on 05-02-24
 */
public class AlgebraicTree extends Tree {
    private static final int TYPE_NAME_CLASS = 1;
    private static final int TYPE_NAME_METHOD = 2;
    private static final int TYPE_NAME_VARIABLE = 3;
    private static final int TYPE_NAME_FIELD = 4;
    private static final int TYPE_NAME_CLASS_TYPE = 5;
    private static final int TYPE_NAME_CLASS_KEYWORDS = 6;
    private String formula = "0.0";
    Map<String, Double> parametersValues = new HashMap<>();
    Map<String, String> parametersValuesVec = new HashMap<>();
    private Map<String, StructureMatrix<Double>> parametersValuesVecComputed = new HashMap<>();
    private TreeNode root;
    private int stackSize = 0;

    /**
     * Constructs a new instance of the {@code AlgebraicTree} class with the specified formula.
     *
     * @param formula the formula used to create the algebraic tree
     */
    public AlgebraicTree(String formula) {
        this.formula = formula;
        removeSpaces();
    }

    /**
     * Constructs a new instance of the AlgebraicTree class with the specified formula and parameter values.
     *
     * @param formula          the formula used to create the algebraic tree
     * @param parametersValues a map of parameter values
     */
    public AlgebraicTree(String formula, Map<String, Double> parametersValues) {
        this(formula);
        this.formula = formula;
        this.parametersValues = parametersValues;
        removeSpaces();
    }

    /**
     * Removes all spaces, newlines, carriage returns, and tabs from the formula string.
     * If the formula is null, it sets it to an empty string.
     */
    public void removeSpaces() {
        if (formula != null)
            formula = formula.replace(" ", "").replace("\n", "").replace("\r", "").replace("\t", "");
        else
            formula = "";
    }

    /**
     * Sets the parameter value for a given parameter name.
     *
     * @param s the parameter name
     * @param d the parameter value
     */
    public void setParameter(String s, Double d) {
        this.parametersValues.put(s, d);
    }

    /**
     * Constructs and returns an AlgebraicTree object.
     *
     * @return the constructed AlgebraicTree object
     * @throws AlgebraicFormulaSyntaxException if there is a syntax error in the algebraic formula
     */
    public AlgebraicTree construct() throws AlgebraicFormulaSyntaxException {
        root = new TreeNode(this, formula);
        stackSize = 0; // Restine sommaire//
        add(root, formula);
        return this;
    }

    /***
     * Particularité
     * @param src
     */
    private void checkForSignTreeNode(TreeNode src) {
        //Logger.getAnonymousLogger().log(Level.INFO, "DEBUG TREE: current tree" +src);
        if (src.getChildren().size() >= 2 && src.getChildren().get(1).type.getClass()
                .equals(SignTreeNodeType.class)) {
            TreeNode sign = src.getChildren().remove(1);
            TreeNode son0 = src.getChildren().remove(0);
            double sign1 = ((SignTreeNodeType) sign.type).getSign();
            src.getChildren().add(new TreeNode(this, src, new Object[]{"" + sign1},
                    new SignTreeNodeType(sign1)));
            TreeNode son1 = src.getChildren().get(0);
            son1.getChildren().add(son0);
        }
    }

    /**
     * Adds a subformula to the given source tree node.
     *
     * @param src        the source tree node to add the subformula to
     * @param subformula the subformula to be added
     * @return true if the subformula was successfully added, false otherwise
     * @throws AlgebraicFormulaSyntaxException if there is a syntax error in the subformula
     */
    public boolean add(TreeNode src, String subformula) throws AlgebraicFormulaSyntaxException {

        stackSize++;
        if (stackSize > 700) {
            throw new AlgebraicFormulaSyntaxException("Recursive error (bad formula form)");
        }

        if (src == null || subformula == null || subformula.length() == 0)
            return false;

        subformula = subformula.trim();
        if (subformula.endsWith(">>")) {
            src.setTransform(true);
            subformula = subformula.substring(0, subformula.length() - 2).trim();
        }

        int i = 1;
        boolean added = false;
        int last = 15;
        subformula = addSkipComments(subformula);
        while (i <= last && !added) {
            boolean exception = false;
            src.getChildren().clear();
            try {
                int caseChoice = -1;
                int lastAdded = -1;
                subformula = addSpaces(subformula);
                switch (i) {
                    case -1:
                        added = addLogicalNumericOperator(src, subformula);
                        if (added) caseChoice = -1;
                        break;

                    case 0:
                        added = addLogicalNumericOperator(src, subformula);
                        if (added) caseChoice = 0;
                        break;
                    case 1:
                        added = addVector2(src, subformula);
                        if (added) caseChoice = 1;
                        break;
                    case 2:
                        added = addTerms(src, subformula);
                        if (added) caseChoice = 2;
                        break;
                    case 3:
//                        added = addSingleSign(src, subformula);
//                        if (added) caseChoice = 3;
                        break;
                    case 4:
                        added = addFactors(src, subformula);
                        if (added) caseChoice = 4;
                        break;
                    case 5:
                        added = addPower(src, subformula);
                        if (added) caseChoice = 5;
                        break;
                    case 6:
                        added = addFormulaSeparator(src, subformula);
                        if (added) caseChoice = 6;
                        break;
                    case 8:
                        added = addDouble(src, subformula);
                        if (added) caseChoice = 8;
                        break;
                    case 9:
                        added = addVectorFunction(src, subformula);
                        if (added) caseChoice = 9;
                        break;
                    case 10:
                        added = addFunction(src, subformula);
                        if (added) caseChoice = 10;
                        break;
                    case 11:
                        //added = false;//addUserFunction(src, subformula);
                        //if (added) caseChoice = 11;
                        break;
                    case 12:
                        added = addBracedExpression(src, subformula);
                        if (added) caseChoice = 12;
                        break;
                    case 13:
                        added = addVariable(src, subformula);
                        if (added) caseChoice = 13;
                        break;
                    case 14: // Mettre - en 4??
                        added = addSingleSign(src, subformula);
                        if (added) caseChoice = 14;
                        break;
                    case 15:
                        added = addFunctionDefinition(src, subformula);
                        if (added) caseChoice = 15;
                        break;
                    default:
                        break;
                }
                if (added)
                    checkForSignTreeNode(src);

            } catch (AlgebraicFormulaSyntaxException ex) {
                exception = true;
            }
            if (added && !exception) {
                stackSize--;
                return true;
            }
            i++;


            //Logger.getAnonymousLogger().log(Level.INFO, "formula = " + subformula);
        }
        if (formula == null || formula.isBlank())
            return true;
        throw new AlgebraicFormulaSyntaxException("Cannot add to treeNode or root." + formula, this);
    }

    private boolean addUserFunction(TreeNode src, String subformula) {

        return false;
    }

    private boolean addVectorFunction(TreeNode t, String values) {
        try {
            int i = 1;
            int count = 0;
            int argumentStart = 0;
            int argumentEnd = 0;
            int functionNameStart = 0;
            int countLetters = 0;
            boolean isName = true;
            while (i < values.length()) {
                values = addSpaces(values, i);
                if (i >= values.length())
                    break;
                if (isName && Character.isLetter(values.charAt(0)) && Character.isLetterOrDigit(values.charAt(i)) && count == 0) {
                    countLetters++;
                    isName = true;
                } else if (values.charAt(i) == '(' && i > 0) {
                    isName = false;
                    if (count == 0) {
                        argumentStart = i + 1;
                    }
                    count++;
                } else if (values.charAt(i) == ')' && i > 1) {
                    count--;
                    argumentEnd = i;
                } else if (i < 2)
                    return false;


                i++;

            }
            if (count == 0 && values.charAt(i - 1) == ',') {

            }
            if (count == 0 && values.charAt(i - 1) == ')') {


                String fName = values.substring(functionNameStart, argumentStart - 1);
                String fParamString = values.substring(argumentStart, argumentEnd);

                if (!Functions.getListOfFunctions().contains(fName)) {
                    return false;
                }

                TreeTreeNodeTypeVector mathFunctionTreeNodeType = new TreeTreeNodeTypeVector(
                        fParamString, parametersValues, fName
                );

                TreeNode t2 = new TreeTreeNodeVector(this.createWithSameParameters(fParamString), t, new Object[]{fParamString, parametersValues, fName},
                        mathFunctionTreeNodeType);
                if (!add(t2, fParamString))
                    return false;
                t.getChildren().add(t2);


            }
        } catch (RuntimeException ex) {
            return false;
        }
        return t.getChildren().size() > 0;
    }

    private String addSkipComments(String formula) {
        StringBuilder formulaReplaced = new StringBuilder();
        for (String s : formula.split("\n")) {
            if (!s.startsWith("#")) {
                formulaReplaced.append(s);
            }
            formula = formulaReplaced.toString();
        }
        return formula;

    }

    private boolean addLogicalNumericOperator(TreeNode t, String values) {
        int countTerms = 0;
        String[] operators = new String[]{"<", ">", "<=", ">=", "==", "!="};
        TreeNode t2;
        int i = 0;
        boolean firstTermFound = false;
        boolean isNewFactor = false;
        int count = 0;
        int newFactorPos = 0;
        int oldFactorPos = 0;
        String newFactor = "==";
        double newFactorSign = 1;
        double oldFactorSign = 1;
        int place = -1;
        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;
            if ((place = Arrays.binarySearch(operators, "" + values.charAt(i))) > 0 && count == 0 && i > 0) {
                newFactor = operators[place];
                newFactorPos = i;
                isNewFactor = true;
                firstTermFound = true;
                newFactorSign = 1;
            }
            if (values.charAt(i) == '(') {
                count++;
            } else if (values.charAt(i) == ')') {
                count--;
            }
            if (i == values.length() - 1 && firstTermFound) {
                isNewFactor = true;
                newFactorPos = i + 1;
            }

            for (String operator : operators) {
                int start = i;
                int end = values.length() - operator.length();
                if (start + operator.length() >= values.length() || end + operator.length() > values.length()) {
                    return false;
                } else {
                    if (values.substring(start, end).equals(operator))
                        return false;
                }
            }

            if (isNewFactor && count == 0) {
                countTerms++;
                isNewFactor = false;
                String op = newFactor;


                String subsubstring = values.substring(oldFactorPos, newFactorPos);


                if (subsubstring.length() > 0) {
                    t2 = new TreeNode(this, t, new Object[]{subsubstring, newFactor}, new LogicalNumericTreeNodeType(oldFactorSign));
                    try {
                        if (!add(t2, subsubstring)) {
                            return false;
                        } else {
                            t.getChildren().add(t2);
                            countTerms++;
                        }
                    } catch (AlgebraicFormulaSyntaxException e) {
                        throw new RuntimeException(e);
                    }
                } else
                    return false;


                isNewFactor = false;
                newFactorPos = i + 1;
                oldFactorPos = i + 1;
                newFactor = "";
                oldFactorSign = newFactorSign;
            }

            i++;


        }

        return t.getChildren().size() > 0 && countTerms > 0;
    }

    private boolean addLogicalLogicalOperator(TreeNode t, String values) {
        int countTerms = 0;
        String[] operators = new String[]{"==", "!=", "||", "&&", "!"};
        TreeNode t2;
        int i = 0;
        boolean firstTermFound = false;
        boolean isNewFactor = false;
        int count = 0;
        int newFactorPos = 0;
        int oldFactorPos = 0;
        String newFactor = "";
        double newFactorSign = 1;
        double oldFactorSign = 1;
        int place = -1;
        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;
            if ((place = Arrays.binarySearch(operators, "" + values.charAt(i))) > 0 && count == 0 && i > 0) {
                newFactor = operators[place];
                newFactorPos = i;
                isNewFactor = true;
                firstTermFound = true;
                newFactorSign = 1;
            }
            if (values.charAt(i) == '(') {
                count++;
            } else if (values.charAt(i) == ')') {
                count--;
            }
            if (i == values.length() - 1 && firstTermFound) {
                isNewFactor = true;
                newFactorPos = i + 1;
            }

            if (values.charAt(i) == '(') {
                count++;
            } else if (values.charAt(i) == ')') {
                count--;
            }
            if (i == values.length() - 1 && firstTermFound) {
                isNewFactor = true;
                newFactorPos = i + 1;
            }
            for (String operator : operators) {
                int start = i;
                int end = values.length() - operator.length();
                if (start + operator.length() >= values.length() || end > values.length()) {
                    return false;
                } else {
                    if (values.substring(start, end).equals(operator))
                        return false;
                }
            }

            if (isNewFactor && count == 0) {
                countTerms++;
                isNewFactor = false;
                String op = newFactor;


                String subsubstring = values.substring(oldFactorPos, newFactorPos);


                if (subsubstring.length() > 0) {
                    t2 = new TreeNode(this, t, new Object[]{subsubstring, newFactor}, new LogicalLogicalTreeNodeType(oldFactorSign));
                    try {
                        if (!add(t2, subsubstring)) {
                            return false;
                        } else {
                            t.getChildren().add(t2);
                            countTerms++;
                        }
                    } catch (AlgebraicFormulaSyntaxException e) {
                        throw new RuntimeException(e);
                    }
                } else
                    return false;


                isNewFactor = false;
                newFactorPos = i + 1;
                oldFactorPos = i + 1;
                newFactor = String.valueOf(0);
                oldFactorSign = newFactorSign;
            }

            i++;


        }

        return t.getChildren().size() > 0 && countTerms > 0;
    }

    /***
     * Adds spaces to the given subformula. Removes leading spaces, newlines, carriage returns, and tabs.
     * If the subformula is null or empty, it returns the subformula unchanged.
     *
     * @param subformula the subformula to add spaces to
     * @return the subformula with spaces added
     */
    private String addSpaces(String subformula) {
        while (subformula != null && !subformula.isEmpty() &&
                (subformula.charAt(0) == ' ' || subformula.charAt(0) == '\n' ||
                        subformula.charAt(0) == '\r' || subformula.charAt(0) == '\t'))
            subformula = subformula.substring(1);
        return subformula;
    }

    /**
     * Adds spaces to the given subformula. Removes leading spaces, newlines, carriage returns, and tabs.
     * If the subformula is null or empty, it returns the subformula unchanged.
     *
     * @param subformula the subformula to add spaces to
     * @param index      the index of the character to check for spaces
     * @return the subformula with spaces added
     */
    private String addSpaces(String subformula, int index) {
        while (subformula != null && !subformula.isEmpty() &&
                (subformula.charAt(index) == ' ' || subformula.charAt(index) == '\n' ||
                        subformula.charAt(index) == '\r' || subformula.charAt(index) == '\t'))
            subformula = subformula.substring(0, index) + subformula.substring(index + 1, subformula.length());
        return subformula;
    }

    private String guessName(String subformula, int index) {
        return "";
    }

    private boolean checkName(String name, int nameType) {
        return false;
    }

    /***
     *
     * @param src
     * @param subformula
     * @return
     */
    private boolean addFormulaSeparator(TreeNode src, String subformula) {
        if (subformula == null || subformula.isEmpty())
            return false;

        String[] s;
        int i = 0;
        int count = 0;
        while (i < subformula.length()) {
            char currentChar = subformula.charAt(i);
            if (currentChar == '(')
                count++;
            if (currentChar == ')')
                count--;
            if (currentChar == '=' && count == 0) {
                s = new String[2];
                s[0] = subformula.substring(0, i);
                s[1] = subformula.substring(i + 1);
                s[0] = s[0].trim();
                s[1] = s[1].trim();
                EquationTreeNode tt = new EquationTreeNode(this, src, new Object[]{
                        subformula, parametersValues, parametersValuesVec, parametersValuesVecComputed},
                        new EquationTreeNodeType(1.0));
                tt.getChildren().add(new TreeNode(this, src, new Object[]{
                        s[0], parametersValues, parametersValuesVec, parametersValuesVecComputed},
                        new IdentTreeNodeType()));
                tt.getChildren().add(new TreeNode(this, src, new Object[]{
                        s[1], parametersValues, parametersValuesVec, parametersValuesVecComputed},
                        new IdentTreeNodeType()));
                try {
                    if (add(tt.getChildren().get(0), s[0]) && add(tt.getChildren().get(1), s[1])) {
                        src.getChildren().add(tt);
                        return true;
                    }
                } catch (AlgebraicFormulaSyntaxException e) {
                    return false;

//                    throw new RuntimeException(e);
                }
                return true;

            }
            i++;
        }
        return false;
    }

    private boolean addVariable(TreeNode src, String subformula)
            throws AlgebraicFormulaSyntaxException {
        if (Character.isLetter(subformula.charAt(0))) {
            int i = 1;
            while (i < subformula.length() && Character.isLetterOrDigit(subformula.charAt(i))) {
                i++;
            }

            VariableTreeNodeType variableTreeNodeType = new VariableTreeNodeType(this);
            variableTreeNodeType.setValues(new Object[]{subformula.substring(0, i), parametersValues, parametersValuesVec, parametersValuesVecComputed});
            src.getChildren().add(new TreeNodeVariable(this, src, new Object[]{subformula.substring(0, i), parametersValues}, variableTreeNodeType));

            if (subformula.length() > i)
                throw new AlgebraicFormulaSyntaxException("var tree node test failed. error in formula+ \n" +
                        subformula.substring(0, i) + " of " + subformula
                );


        }
        return !src.getChildren().isEmpty();
    }


    private boolean addDouble(TreeNode src, String subformula) {
        try {
            double d = Double.parseDouble(subformula);
            DoubleTreeNodeType doubleTreeNodeType = new DoubleTreeNodeType(this);
            doubleTreeNodeType.setValues(new Object[]{subformula, d});
            src.getChildren().add(new TreeNodeDouble(this, src, new Object[]{subformula, d}, doubleTreeNodeType));

            return true;
        } catch (NumberFormatException ex) {
            return !src.getChildren().isEmpty();
        }
    }

    private boolean addSingleSign(TreeNode src, String subformula) throws AlgebraicFormulaSyntaxException {
        if (subformula.length() > 1 && subformula.charAt(0) == '-') {
            TreeNode treeNode = new TreeNode(this, src, new Object[]{subformula.substring(1)}, new SignTreeNodeType(-1));
            if (add(treeNode, subformula.substring(1))) {
                src.getChildren().add(treeNode);
                return true;
            }
        }
        return false;

    }

    public boolean addPower(TreeNode t, String values) throws AlgebraicFormulaSyntaxException {
        if (values == null || values.isEmpty() || values.charAt(0) == '-') {
            return false;
        }
        int countTerms = 0;

        TreeNode t2;
        int i = 0;
        boolean firstExpFound = false;
        boolean isNewExp = false;
        int count = 0;
        int newExpPos = 0;
        int oldExpPos = 0;
        char newExp = '^';
        double newExpSign = 1;
        double oldExpSign = 1;
        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;
            if (values.charAt(i) == '^' && /*(i < values.length() - 1 || values.charAt(i + 1) != '*') &&*/ count == 0) {
                newExp = '^';
                newExpPos = i;
                isNewExp = true;
                firstExpFound = true;
                newExpSign = 1;
            }/* else if (values.charAt(i) == '/' && count == 0) {
                newExp = '/';
                isNewExp = true;
                newExpPos = i;
                firstExpFound = true;
                newExpSign = -1;
            }*/
            if (i == values.length() - 1 && firstExpFound) {
                isNewExp = true;
                newExpPos = i + 1;
            }
            if (values.charAt(i) == '(') {
                count++;
            } else if (values.charAt(i) == ')') {
                count--;
            }
            if (values.charAt(values.length() - 1) == '^')
                return false;


            if (isNewExp && count == 0) {
                String subsubstring = values.substring(oldExpPos, newExpPos);


                if (subsubstring.length() > 0) {
                    t2 = new TreeNode(this, t, new Object[]{subsubstring}, new PowerTreeNodeType(oldExpSign));
                    if (subsubstring.charAt(0) == '-' && subsubstring.length() > 1) {
                        String inner = subsubstring.substring(1);
                        SignTreeNodeType signTreeNodeType = new SignTreeNodeType(-1.0);
                        signTreeNodeType.instantiate(new Object[]{inner});

                        TreeNode tSign = new TreeNode(this, t2, new Object[]{inner}, signTreeNodeType);
                        if (!add(tSign, inner)) {
                            return false;
                        }
                        t2.getChildren().add(tSign);
                        t.getChildren().add(t2);
                        countTerms++;
                    } else if (subsubstring.charAt(0) == '+' && subsubstring.length() > 1) {
                        if (!add(t2, subsubstring.substring(1))) {
                            return false;
                        }
                        t.getChildren().add(t2);
                        countTerms++;
                    } else {
                        if (!add(t2, subsubstring)) {
                            return false;
                        } else {
                            t.getChildren().add(t2);
                            countTerms++;
                        }
                    }
                }

                isNewExp = false;
                newExpPos = i + 1;
                oldExpPos = i + 1;
                oldExpSign = newExpSign;
            }

            i++;


        }
        return t.getChildren().size() > 0 && countTerms > 0;
    }

    public boolean addFactors(TreeNode t, String values) throws AlgebraicFormulaSyntaxException {
        int countTerms = 0;

        TreeNode t2;
        int i = 0;
        boolean firstTermFound = false;
        boolean isNewFactor = false;
        int count = 0;
        int newFactorPos = 0;
        int oldFactorPos = 0;
        char newFactor = '*';
        double newFactorSign = 1;
        double oldFactorSign = 1;
        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;

            if (values.charAt(i) == '*' && /*9(i < values.length() - 1 || values.charAt(i + 1) != '*') &&*/ count == 0) {
                newFactor = '*';
                newFactorPos = i;
                isNewFactor = true;
                firstTermFound = true;
                newFactorSign = 1;
            } else if (values.charAt(i) == '/' && count == 0) {
                newFactor = '/';
                isNewFactor = true;
                newFactorPos = i;
                firstTermFound = true;
                newFactorSign = -1;
            }
            if (i == values.length() - 1 && firstTermFound) {
                isNewFactor = true;
                newFactorPos = i + 1;
            }
            if (values.charAt(i) == '(') {
                count++;
            } else if (values.charAt(i) == ')') {
                count--;
            }
            if (values.charAt(values.length() - 1) == '*' || values.charAt(values.length() - 1) == '/')
                return false;


            if (isNewFactor && count == 0) {
                String subsubstring = values.substring(oldFactorPos, newFactorPos);


                if (subsubstring.length() > 0) {
                    t2 = new TreeNode(this, t, new Object[]{subsubstring}, new FactorTreeNodeType(oldFactorSign));
                    if (subsubstring.charAt(0) == '-' && subsubstring.length() > 1) {
                        String inner = subsubstring.substring(1);
                        SignTreeNodeType signTreeNodeType = new SignTreeNodeType(-1.0);
                        signTreeNodeType.instantiate(new Object[]{inner});

                        TreeNode tSign = new TreeNode(this, t2, new Object[]{inner}, signTreeNodeType);
                        if (!add(tSign, inner)) {
                            return false;
                        }
                        t2.getChildren().add(tSign);
                        t.getChildren().add(t2);
                        countTerms++;
                    } else if (subsubstring.charAt(0) == '+' && subsubstring.length() > 1) {
                        if (!add(t2, subsubstring.substring(1))) {
                            return false;
                        }
                        t.getChildren().add(t2);
                        countTerms++;
                    } else {
                        if (!add(t2, subsubstring)) {
                            return false;
                        } else {
                            t.getChildren().add(t2);
                            countTerms++;
                        }
                    }
                }


                isNewFactor = false;
                newFactorPos = i + 1;
                oldFactorPos = i + 1;
                oldFactorSign = newFactorSign;
            }

            i++;
        }
        return t.getChildren().size() > 0 && countTerms > 0;
    }

    public boolean addTerms(TreeNode t, String values) throws AlgebraicFormulaSyntaxException {
        int countTerms = 0;

        TreeNode t2;
        int i = 0;
        boolean firstTermFound = false;
        boolean isNewFactor = false;
        int count = 0;
        int newFactorPos = 0;
        int oldFactorPos = 0;
        char newFactor = '+';
        double newFactorSign = 1;
        double oldFactorSign = 1;
        char firstSign = 0;
        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;
            if (values.charAt(i) == '+' && count == 0 && i > 0/*&& (i < values.length() - 1 || values.charAt(i + 1) != '+')*/ && count == 0) {
                newFactor = '+';
                newFactorPos = i;
                isNewFactor = true;
                firstTermFound = true;
                newFactorSign = 1;
            } else if (values.charAt(i) == '-' && count == 0 && i > 0) {
                newFactor = '-';
                isNewFactor = true;
                newFactorPos = i;
                firstTermFound = true;
                newFactorSign = -1;
            }
            if ((values.charAt(i) == '-' || values.charAt(i) == '+') && i == 0) {
                firstSign = values.charAt(i);
            } else if (countTerms > 0)
                firstSign = 0;

            if (values.charAt(i) == '(') {
                count++;
            } else if (values.charAt(i) == ')') {
                count--;
            }
            if (i == values.length() - 1 && firstTermFound) {
                isNewFactor = true;
                newFactorPos = i + 1;
            }

            if (values.charAt(values.length() - 1) == '+' || values.charAt(values.length() - 1) == '-')
                return false;


            if (isNewFactor && count == 0) {
                countTerms++;
                isNewFactor = false;
                char op = newFactor;


                String subsubstring = values.substring(oldFactorPos, newFactorPos);


                if (subsubstring.length() > 0) {
                    if (firstSign != 0 && subsubstring.length() > 1) {
                        t2 = new TreeNode(this, t, new Object[]{subsubstring}, new TermTreeNodeType(oldFactorSign));
                        TreeNode tFirstSign = new TreeNode(this, t2, new Object[]{subsubstring.substring(1)},
                                new SignTreeNodeType(firstSign == '+' ? 1 : (firstSign == '-' ? -1 : 1)));
                        t2.getChildren().add(tFirstSign);
                        if (!add(tFirstSign, subsubstring.substring(1))) {
                            return false;
                        } else {
                            t.getChildren().add(t2);
                            countTerms++;
                        }
                    } else {
                        t2 = new TreeNode(this, t, new Object[]{subsubstring}, new TermTreeNodeType(oldFactorSign));
                        if (!add(t2, subsubstring)) {
                            return false;
                        } else {
                            t.getChildren().add(t2);
                            countTerms++;
                        }
                    }
                } else
                    return false;


                isNewFactor = false;
                newFactorPos = i + 1;
                oldFactorPos = i + 1;
                newFactor = 0;
                oldFactorSign = newFactorSign;
            }

            i++;


        }

        return t.getChildren().size() > 0 && countTerms > 0;
    }


    public boolean addVector2(TreeNode t, String values) throws AlgebraicFormulaSyntaxException {
        int countComponents = 0;

        TreeNode t2;
        int i = 0;
        boolean firstTermFound = false;
        boolean isNewFactor = false;
        int count = 0;
        int newFactorPos = 0;
        int oldFactorPos = 0;
        char newFactor = ',';
        double newFactorSign = 1;
        double oldFactorSign = 1;
        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;
            if (values.charAt(i) == ',' && count == 0 && i > 0/*&& (i < values.length() - 1 || values.charAt(i + 1) != '+')*/ && count == 0) {
                newFactor = ',';
                newFactorPos = i;
                isNewFactor = true;
                firstTermFound = true;
                newFactorSign = 1;
            } else if (values.charAt(i) == ',' && count == 0 && i > 0) {
                newFactor = ',';
                isNewFactor = true;
                newFactorPos = i;
                firstTermFound = true;
                newFactorSign = -1;
            }
            if ((values.charAt(i) == ',') && i == 0) {
            }

            if (values.charAt(i) == '(') {
                count++;
            } else if (values.charAt(i) == ')') {
                count--;
            }
            if (i == values.length() - 1 && firstTermFound) {
                isNewFactor = true;
                newFactorPos = i + 1;
            }

            if (values.charAt(values.length() - 1) == ',')
                return false;


            if (isNewFactor && count == 0) {
                countComponents++;
                isNewFactor = false;
                char op = newFactor;


                String subsubstring = values.substring(oldFactorPos, newFactorPos);


                if (subsubstring.length() > 0) {
                    t2 = new VectorTreeNode(this, t, new Object[]{subsubstring}, new VectorTreeNodeType(oldFactorSign));
                    if (!add(t2, subsubstring)) {
                        return false;
                    } else {
                        t.getChildren().add(t2);
                        countComponents++;
                    }
                } else
                    return false;


                isNewFactor = false;
                newFactorPos = i + 1;
                oldFactorPos = i + 1;
                newFactor = 0;
                oldFactorSign = newFactorSign;
            }

            i++;


        }

        return t.getChildren().size() > 0 && countComponents > 0;
    }

    public boolean addFunction(TreeNode t, String values) throws AlgebraicFormulaSyntaxException {
        try {
            int i = 1;
            int count = 0;
            int argumentStart = 0;
            int argumentEnd = 0;
            int functionNameStart = 0;
            int countLetters = 0;
            boolean isName = true;
            while (i < values.length()) {
                values = addSpaces(values, i);
                if (i >= values.length())
                    break;
                if (isName && Character.isLetter(values.charAt(0)) && Character.isLetterOrDigit(values.charAt(i)) && count == 0) {
                    countLetters++;
                    isName = true;
                } else if (values.charAt(i) == '(' && i > 0) {
                    isName = false;
                    if (count == 0) {
                        argumentStart = i + 1;
                    }
                    count++;
                } else if (values.charAt(i) == ')' && i > 1) {
                    count--;
                    argumentEnd = i;
                } else if (i < 2)
                    return false;


                i++;

            }
            if (count == 0 && values.charAt(i - 1) == ')') {


                String fName = values.substring(functionNameStart, argumentStart - 1);
                String fParamString = values.substring(argumentStart, argumentEnd);

                boolean isMath = true;
                try {
                    if (Math.class.getMethod(fName, new java.lang.Class<?>[]{double.class}) == null) {
                        isMath = false;
                    }
                } catch (NoSuchMethodException e1) {
                    try {
                        if (Math.class.getMethod(fName, new java.lang.Class<?>[]{double.class, double.class}) == null) {
                            isMath = false;
                        }
                    } catch (NoSuchMethodException e2) {
                        if (fParamString.trim().isEmpty()) {
                            try {
                                Math.class.getMethod(fName);
                            } catch (NoSuchMethodException e0) {
                                try {
                                    java.lang.reflect.Field f = Math.class.getField(fName.toUpperCase());
                                    isMath = (f.getType() == double.class);
                                } catch (NoSuchFieldException ef) {
                                    isMath = false;
                                }
                            }
                        } else if ("ln".equalsIgnoreCase(fName)) {
                            isMath = true;
                        } else {
                            isMath = false;
                        }
                    }
                }

                boolean isCalculusFunction = "integral".equalsIgnoreCase(fName)
                        || "derivative".equalsIgnoreCase(fName)
                        || "antiderivative".equalsIgnoreCase(fName)
                        || "integrate2D".equalsIgnoreCase(fName);

                if (!isMath && !isCalculusFunction && (userFunctions == null || !userFunctions.containsKey(fName))) {
                    return false;
                }

                TreeTreeNodeType mathFunctionTreeNodeType = new TreeTreeNodeType(
                        fParamString, parametersValues
                );

                TreeNode t2 = new TreeTreeNode(
                        this.createWithSameParameters(fParamString),
                        t,
                        new Object[]{
                                fParamString,
                                parametersValues,
                                fName,
                                isMath
                        },
                        mathFunctionTreeNodeType
                );

// Les arguments sont déjà construits
// dans TreeTreeNode.
                t.getChildren().add(t2);

            }
        } catch (Exception ex) {
            return false;
        }
        return t.getChildren().size() > 0;
    }

    /*
     * add method calls
     * examples
     * a = new Point(0.0, y/this.getResY());
     * b.x >= p.plus(p2.mult(3.0).add(p3)).getY();

     * ajouter {; , .}
     */

    public boolean addMethodCall(TreeNode t, String values) throws AlgebraicFormulaSyntaxException {
        int i = 0;
        boolean isNewFactor = false;
        int count = 0;
        int newFactorPos = 0;
        int oldFactorPos = 0;
        char newFactor = 0;
        int countLetters = 0;

        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;
            if (Character.isLetter(values.charAt(0)) && Character.isLetterOrDigit(values.charAt(i)) && count == 0) {
                countLetters++;
            } else if (values.charAt(i) == '(') {
                if (count == 0) {
                    newFactorPos = i + 1;
                }
                count++;
            } else if (values.charAt(i) == ')') {
                count--;
            } else if (i < 1)
                return false;


            if (count == 0 && values.charAt(i) == ')') {


                String fName = values.substring(oldFactorPos, newFactorPos - 1);
                String fParamString = values.substring(newFactorPos, i);


                TreeTreeNodeType mathFunctionTreeNodeType = new TreeTreeNodeType(
                        "", parametersValues
                );

                TreeNode t2 = new TreeTreeNode(this.createWithSameParameters(fName), t, new Object[]{fName, parametersValues, fParamString},
                        mathFunctionTreeNodeType);
                if (!add(t2, fParamString))
                    return false;
                t.getChildren().add(t2);

            }


            i++;

        }

        return t.getChildren().size() > 0;
    }

    public boolean addFunctionDefinition(TreeNode t, String values)
            throws AlgebraicFormulaSyntaxException {
        int i = 0;
        int count = 0;
        int newFactorPos = 0;
        int oldFactorPos = 0;
        int listInstructionDef = -1;
        boolean fNameAdded = false;
        TreeNode t2 = null;

        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;
            char c = values.charAt(i);
            if (c == '(') {
                if (count == 0) {
                    newFactorPos = i + 1;
                    fNameAdded = true;
                }
                count++;
            } else if (c == ')') {
                count--;
                if (count == 0) {
                    String fName = values.substring(oldFactorPos, newFactorPos - 1).trim();
                    String fParamString = values.substring(newFactorPos, i).trim();

                    TreeTreeNodeType mathFunctionTreeNodeType = new TreeTreeNodeType(
                            fName, parametersValues
                    );

                    t2 = new TreeTreeNode(this.createWithSameParameters(fName), t, new Object[]{fName, parametersValues, fParamString, false, fParamString.split(",")},
                            mathFunctionTreeNodeType);
                    if (!add(t2, fParamString))
                        return false;
                } else {
                    return false;
                }
            } else if (c == '{') {
                if (count == 0 && t2 != null) {
                    listInstructionDef = i + 1;

                    // Track brace nesting to find the exact matching closing brace }
                    int braceCount = 1;
                    int bodyEnd = -1;
                    int j = listInstructionDef;
                    while (j < values.length()) {
                        char bc = values.charAt(j);
                        if (bc == '{') {
                            braceCount++;
                        } else if (bc == '}') {
                            braceCount--;
                            if (braceCount == 0) {
                                bodyEnd = j;
                                break;
                            }
                        }
                        j++;
                    }

                    if (bodyEnd == -1) {
                        return false; // Unmatched opening brace {
                    }

                    // Extract precisely the function body between { and }
                    String body = values.substring(listInstructionDef, bodyEnd);

                    if (addFunctionBody(t2, body)) {
                        t.getChildren().add(t2);
                        // Advance outer loop index i to bodyEnd so parsing can continue for subsequent statements
                        i = bodyEnd;
                    } else {
                        return false;
                    }
                }
            }
            /*
            } else if (c == '{') {
                if (count == 0 && t2 != null) {
                    listInstructionDef = i + 1;

                    // Track brace nesting to find the exact matching closing brace }
                    int braceCount = 1;
                    int bodyEnd = -1;
                    int j = listInstructionDef;
                    while (j < values.length()) {
                        char bc = values.charAt(j);
                        if (bc == '{') {
                            braceCount++;
                        } else if (bc == '}') {
                            braceCount--;
                            if (braceCount == 0) {
                                bodyEnd = j;
                                break;
                            }
                        }
                        j++;
                    }

                    if (bodyEnd == -1) {
                        return false; // Unmatched opening brace {
                    }

                    // Extract precisely the function body between { and }
                    String body = values.substring(listInstructionDef, bodyEnd);
                    if (addFunctionBody(t2, body)) {
                        t.getChildren().add(t2);
                        return true;
                    } else {
                        return false;
                    }
             */

            i++;
        }
        return t2 != null;
    }

    public boolean addFunctionBody(TreeNode src, String values) {
        try {
            String subsubstring = values.trim();
            if (subsubstring.startsWith("{") && subsubstring.endsWith("}")) {
                subsubstring = subsubstring.substring(1, subsubstring.length() - 1).trim();
            }
            TreeTreeNodeType mathFunctionTreeNodeType = new TreeTreeNodeType(
                    subsubstring, parametersValues
            );
            TreeNode t2 = new TreeNode(this, src, new Object[]{subsubstring, parametersValues, ""}, mathFunctionTreeNodeType);
            if (!add(t2, subsubstring))
                return false;
            src.getChildren().add(t2);
            return true;
        } catch (AlgebraicFormulaSyntaxException e) {
            return false;
        }
    }

    /**
     * Parses braced expressions into tree nodes; validates structure
     */
    public boolean addBracedExpression(TreeNode src, String values) throws AlgebraicFormulaSyntaxException {
        TreeNode tBraced;
        int i = 0;
        int count = 0;
        while (i < values.length()) {
            values = addSpaces(values, i);
            if (i >= values.length())
                break;
            if (values.charAt(i) == ')') {
                count--;
            } else if (values.charAt(i) == '(') {
                count++;
            } else if (i < 1)
                return false;

            // Parses nested expression into new tree node structure
            if (i == values.length() - 1 && count == 0 && values.charAt(i) == ')') {
                String subsubstring = values.substring(1, values.length() - 1);
                TreeTreeNodeType mathFunctionTreeNodeType = new TreeTreeNodeType(
                        subsubstring, parametersValues
                );
                TreeNode t2 = new TreeNode(this, src, new Object[]{subsubstring, parametersValues, ""}, mathFunctionTreeNodeType);
                if (!add(t2, subsubstring))
                    return false;
                src.getChildren().add(t2);
            }


            i++;

        }

        return src.getChildren().size() > 0;
    }

    public StructureMatrix<Double> eval() throws TreeNodeEvalException, AlgebraicFormulaSyntaxException {

        return root.eval();
    }

    public String toString() {
        String s = "Arbre algébrique\n";
        if (root != null) {
            s += "Racine: " + root.getClass() + root.toString();
        }
        return s;
    }

    public void setParametersValues(Map<String, Double> parametersValues) {
        this.parametersValues = parametersValues;
    }

    public void setParametersValuesVec(Map<String, String> parametersValuesVec) {
        this.parametersValuesVec = parametersValuesVec;
    }

    public Map<String, Double> getParametersValues() {
        return parametersValues;
    }

    public Map<String, String> getParametersValuesVec() {
        return parametersValuesVec;
    }

    public void setParametersValuesVecComputed(Map<String, StructureMatrix<Double>> parametersValuesVecComputed) {
        this.parametersValuesVecComputed = parametersValuesVecComputed;
    }

    public Map<String, StructureMatrix<Double>> getParametersValuesVecComputed() {
        return parametersValuesVecComputed;
    }

    public String getFormula() {
        return formula;
    }


    public TreeNode getRoot() {
        return root;
    }

    public AlgebraicTree createWithSameParameters(String formula) {
        AlgebraicTree algebraicTree = new AlgebraicTree(formula);
        algebraicTree.setParametersValues(this.parametersValues);
        algebraicTree.setParametersValuesVec(this.parametersValuesVec);
        algebraicTree.setParametersValuesVecComputed(this.parametersValuesVecComputed);
        algebraicTree.setUserFunctions(this.userFunctions);
        return algebraicTree;
    }

    public static class UserDefinedFunction {
        private String name;
        private List<String> parameters;
        private String body;
        private ListInstructions bodyInstructions;

        public UserDefinedFunction(String name, List<String> parameters, String body) {
            this.name = name;
            this.parameters = parameters;
            this.body = body;
            if (body != null) {
                this.bodyInstructions = new ListInstructions();
                this.bodyInstructions.addInstructions(body);
            }
        }

        public UserDefinedFunction(String name, List<String> parameters, ListInstructions bodyInstructions) {
            this.name = name;
            this.parameters = parameters;
            this.bodyInstructions = bodyInstructions;
            if (bodyInstructions != null && !bodyInstructions.getAssignations().isEmpty()) {
                this.body = bodyInstructions.getAssignations().get(0).getOriginalString();
            } else {
                this.body = "";
            }
        }

        public String getName() { return name; }
        public List<String> getParameters() { return parameters; }
        public String getBody() { return body; }
        public ListInstructions getBodyInstructions() { return bodyInstructions; }

        public double evaluate(List<Double> args, Map<String, Double> globalParams, Map<String, UserDefinedFunction> functions) {
            Map<String, Double> localParams = new HashMap<>(globalParams);
            for (int i = 0; i < parameters.size() && i < args.size(); i++) {
                localParams.put(parameters.get(i).trim(), args.get(i));
            }
            if (bodyInstructions != null) {
                bodyInstructions.setCurrentParamsValues(localParams);
                bodyInstructions.setUserFunctions(functions);
                bodyInstructions.runInstructions();
                if (bodyInstructions.getLastResultVec() != null) {
                    return bodyInstructions.getLastResultVec().getElem();
                }
                List<ListInstructions.Instruction> assignations = bodyInstructions.getAssignations();
                if (assignations != null && !assignations.isEmpty()) {
                    ListInstructions.Instruction lastInst = assignations.get(assignations.size() - 1);
                    String left = lastInst.getLeftHand();;
                    if (left != null && bodyInstructions.getCurrentParamsValues().containsKey(left)) {
                        return bodyInstructions.getCurrentParamsValues().get(left);
                    } else if (left != null && bodyInstructions.getCurrentParamsValuesVecComputed().containsKey(left)) {
                        StructureMatrix<Double> mat = bodyInstructions.getCurrentParamsValuesVecComputed().get(left);
                        if (mat != null) return mat.getElem();
                    }
                    String expr = lastInst.getExpressionAlgebraicTree();
                    if (expr == null || expr.isEmpty()) {
                        expr = lastInst.getOriginalString();
                    }
                    AlgebraicTree t = new AlgebraicTree(expr);
                    t.setParametersValues(bodyInstructions.getCurrentParamsValues());
                    t.setParametersValuesVec(bodyInstructions.getCurrentParamsValuesVec());
                    t.setParametersValuesVecComputed(bodyInstructions.getCurrentParamsValuesVecComputed());
                    t.setUserFunctions(functions);
                    t.construct();
                    StructureMatrix<Double> evalRes = t.eval();
                    if (evalRes != null) {
                        return evalRes.getElem();
                    }
                }
                return 0.0;
            } else {
                AlgebraicTree t = new AlgebraicTree(body);
                t.setParametersValues(localParams);
                t.setUserFunctions(functions);
                t.construct();
                return t.eval().getElem();
            }
        }
    }

    private Map<String, UserDefinedFunction> userFunctions = new HashMap<>();

    public Map<String, UserDefinedFunction> getUserFunctions() {
        return userFunctions;
    }

    public void setUserFunctions(Map<String, UserDefinedFunction> userFunctions) {
        if (userFunctions != null) {
            this.userFunctions = userFunctions;
        }
    }

    public AlgebraicTree derivative(String variableName) {
        if (root == null) {
            try {
                construct();
            } catch (AlgebraicFormulaSyntaxException e) {
                throw new RuntimeException("Cannot differentiate unconstructed tree", e);
            }
        }
        String diffFormula = root.differentiate(variableName);
        diffFormula = FormulaSimplifier.simplify(diffFormula);
        AlgebraicTree diffTree = createWithSameParameters(diffFormula);
        try {
            diffTree.construct();
        } catch (AlgebraicFormulaSyntaxException e) {
            throw new RuntimeException("Failed to construct derivative tree: " + diffFormula, e);
        }
        return diffTree;
    }

    public double integrate(String variableName, double a, double b) {
        return QuadratureIntegrator.adaptiveSimpson(this, variableName, a, b);
    }

    public double integrate(String variableName, double a, double b, double tolerance) {
        return QuadratureIntegrator.adaptiveSimpson(this, variableName, a, b, tolerance);
    }

    public StructureMatrix<Double> integrateVector(String variableName, double a, double b) {
        return QuadratureIntegrator.adaptiveSimpsonVector(this, variableName, a, b);
    }

    public StructureMatrix<Double> integrateVector(String variableName, double a, double b, double tolerance) {
        return QuadratureIntegrator.adaptiveSimpsonVector(this, variableName, a, b, tolerance);
    }

    public double integrate2D(String varX, double ax, double bx, String varY, double ay, double by) {
        return QuadratureIntegrator.integrate2D(this, varX, ax, bx, varY, ay, by);
    }

    public double integrate2D(String varX, double ax, double bx, String varY, double ay, double by, double tolerance) {
        return QuadratureIntegrator.integrate2D(this, varX, ax, bx, varY, ay, by, tolerance);
    }

    public AlgebraicTree antiderivative(String variableName) {
        if (root == null) {
            try {
                construct();
            } catch (AlgebraicFormulaSyntaxException e) {
                throw new RuntimeException("Cannot integrate unconstructed tree", e);
            }
        }
        String integralFormula = root.integrateSymbolic(variableName);
        integralFormula = FormulaSimplifier.simplify(integralFormula);
        AlgebraicTree integralTree = createWithSameParameters(integralFormula);
        try {
            integralTree.construct();
        } catch (AlgebraicFormulaSyntaxException e) {
            throw new RuntimeException("Failed to construct antiderivative tree: " + integralFormula, e);
        }
        return integralTree;
    }


}
