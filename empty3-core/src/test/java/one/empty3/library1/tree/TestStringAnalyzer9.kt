/*
 *
 *  *
 *  *  * Copyright (c) 2026. Manuel Daniel Dahmen
 *  *  *
 *  *  *
 *  *  *    Copyright 2026 Manuel Daniel Dahmen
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
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;
import one.empty3.library1.tree.*
import one.empty3.library1.tree.StringAnalyzer3.Token
import one.empty3.library1.tree.StringAnalyzerJava2.TokenExpression2
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Test class for AlgebraicTree.
 */

class TestStringAnalyzer9 {
    private val isDebug: Boolean = false
    fun readDir(directory_path: String) {
        val dir = if (File(directory_path).isDirectory) File(directory_path) else File("../$directory_path")
        assertTrue(dir.isDirectory, "Sample directory not found: ${dir.absolutePath}")
        val files = dir.listFiles()?.filter { it != null && it.name.endsWith(".java_code") }?.sortedBy { it.name } ?: emptyList()
        assertTrue(files.size >= 8, "Expected at least 8 .java_code files in ${dir.absolutePath}, found ${files.size}")

        val failures = ArrayList<String>()
        for (file in files) {
            val stringAnalyzerJava2 = StringAnalyzerJava2()
            val javaToken9 = getJavaToken9(stringAnalyzerJava2)
            val readString = readString(file.absolutePath)
            var parse = 0
            try {
                parse = javaToken9.parse(readString, 0)
            } catch (ex: RuntimeException) {
                ex.printStackTrace()
            }

            println("------------------------------------------------------------------------")
            println("- " + file.name + " amount of code: $parse - ${stringAnalyzerJava2.mPosition + 1}/${readString.length}")
            println(stringAnalyzerJava2.construct.toLangStringJava(false))

            val parsedToEnd = parse >= readString.trimEnd().length || stringAnalyzerJava2.mPosition + 2 >= readString.length
            if (!parsedToEnd) {
                failures.add(
                    "Failed to parse ${file.name} completely: parse=$parse, mPosition=${stringAnalyzerJava2.mPosition}, length=${readString.length}, remainder='${readString.substring(minOf(parse, readString.length))}'"
                )
            } else if (stringAnalyzerJava2.construct.classes.isEmpty()) {
                failures.add("Expected at least one parsed class for ${file.name}")
            } else {
                val expectedClassName = file.name.substringBefore(".java")
                if (expectedClassName != stringAnalyzerJava2.construct.classes[0].name) {
                    failures.add(
                        "Parsed class name mismatch for ${file.name}: expected '$expectedClassName' got '${stringAnalyzerJava2.construct.classes[0].name}'"
                    )
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n---\n"))
    }

    fun readString(file_path: String): String {
        try {
            val allLines = Files.readAllLines(Paths.get(file_path))
            val sb = StringBuilder()
            allLines.forEach { s -> sb.append(s).append("\n") }
            return sb.toString()
        } catch (e: IOException) {
            e.printStackTrace()
        }
        throw RuntimeException("Not found or read fails: $file_path")
    }

    fun getJavaToken9(
        stringAnalyzer3: StringAnalyzerJava2,
    ): StringAnalyzer3.Token {
        val tokenPackage = stringAnalyzer3.TokenPackage()
        val tokenPackageName = stringAnalyzer3.TokenQualifiedName()
        val tokenPackageSemicolon = stringAnalyzer3.TokenSemiColon()
        val tokenClass: StringAnalyzer3.Token = stringAnalyzer3.TokenKeyword("class")

        class ActionPackageName(token: StringAnalyzer3.Token?) : Action3(token) {
            override fun action(): Boolean {
                if (tokenPackageName.name != null && tokenPackageName.name.isNotEmpty()) {
                    stringAnalyzer3.construct.currentClass.setPackageName(tokenPackageName.name)
                    stringAnalyzer3.construct.packageName = tokenPackageName.name
                }
                return true
            }
        }
        ActionPackageName(tokenPackageName)

        val tokenImport = stringAnalyzer3.TokenKeyword("import")
        val tokenImportName = stringAnalyzer3.TokenQualifiedName()
        val tokenImportSemicolon = stringAnalyzer3.TokenSemiColon()

        val tokenClassName = stringAnalyzer3.TokenName2()

        class ActionClassname(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (tokenClassName.name != null && tokenClassName.name.isNotEmpty()) {
                    stringAnalyzer3.construct.currentClass.name = tokenClassName.name
                    stringAnalyzer3.construct.currentClass.setPackageName(stringAnalyzer3.construct.packageName)
                    if (stringAnalyzer3.construct.classesWithName(tokenClassName.name).isEmpty()) {
                        stringAnalyzer3.construct.classes.add(stringAnalyzer3.construct.currentClass)
                    }
                }
                return true
            }
        }
        ActionClassname(tokenClassName)

        val tokenOpenBracketClass = stringAnalyzer3.TokenOpenBracket()
        val tokenCloseBracketClass = stringAnalyzer3.TokenCloseBracket()

        // Variables members declarations (supports array types e.g. double[] x = new double[10];)
        val tokenMemberVarType1 = stringAnalyzer3.TokenType2()
        val tokenMemberVarName1 = stringAnalyzer3.TokenName2()
        val tokenMemberVarEquals1 = stringAnalyzer3.TokenEquals()
        val tokenMemberExpression1 = stringAnalyzer3.TokenExpression1()
        val tokenMemberVarSemiColon1 = stringAnalyzer3.TokenSemiColon()

        val tokenMemberVarType2 = stringAnalyzer3.TokenType2()
        val tokenMemberVarName2 = stringAnalyzer3.TokenName2()
        val tokenMemberVarSemiColon2 = stringAnalyzer3.TokenSemiColon()

        tokenMemberVarType1.addToken(tokenMemberVarName1)
        tokenMemberVarName1.addToken(tokenMemberVarEquals1)
        tokenMemberVarEquals1.addToken(tokenMemberExpression1)
        tokenMemberExpression1.addToken(tokenMemberVarSemiColon1)

        tokenMemberVarType2.addToken(tokenMemberVarName2)
        tokenMemberVarName2.addToken(tokenMemberVarSemiColon2)

        // Return instruction: return [expr];
        val tokenReturnKeyword = stringAnalyzer3.TokenKeyword("return")
        val tokenReturnExprInner = stringAnalyzer3.TokenExpression1()
        val tokenReturnExpr = stringAnalyzer3.SingleTokenOptional(tokenReturnExprInner)
        val tokenReturnSemiColon = stringAnalyzer3.TokenSemiColon()
        tokenReturnKeyword.addToken(tokenReturnExpr)
        tokenReturnExpr.addToken(tokenReturnSemiColon)

        // Method's instructions (with array types and optional array-element assignment target)
        val tokenMemberMethodVarType1 = stringAnalyzer3.TokenType2()
        val tokenMemberMethodVarName1 = stringAnalyzer3.TokenName2()
        val tokenMethodSemiColonVar1 = stringAnalyzer3.TokenSemiColon()

        val tokenMemberMethodVarType2 = stringAnalyzer3.TokenType2()
        val tokenMemberMethodVarName2 = stringAnalyzer3.TokenName2()
        val tokenMemberMethodVarEquals2 = stringAnalyzer3.TokenEquals()
        val tokenMemberMethodExpression2 = stringAnalyzer3.TokenExpression1()
        val tokenMethodSemiColonVar2 = stringAnalyzer3.TokenSemiColon()

        val tokenMemberMethodExpression3 = stringAnalyzer3.TokenExpression1()
        val tokenMethodSemiColonVar3 = stringAnalyzer3.TokenSemiColon()

        val tokenMemberMethodVarName4 = stringAnalyzer3.TokenName2()
        val tokenAssignIndexExpr4 = stringAnalyzer3.TokenExpression2(false)
        val tokenAssignArraySuffix4 = stringAnalyzer3.SingleTokenOptional(
            stringAnalyzer3.SingleTokenMandatory(
                stringAnalyzer3.TokenString("["),
                tokenAssignIndexExpr4,
                stringAnalyzer3.TokenString("]")
            )
        )
        val tokenMemberMethodVarEquals4 = stringAnalyzer3.TokenEquals()
        val tokenMemberMethodExpression4 = stringAnalyzer3.TokenExpression1()
        val tokenMethodSemiColonVar4 = stringAnalyzer3.TokenSemiColon()

        // Variant without end semicolon ";" (for-loop init and increment clauses)
        val tokenMemberMethodVarType1wo = stringAnalyzer3.TokenType2()
        val tokenMemberMethodVarName1wo = stringAnalyzer3.TokenName2()

        val tokenMemberMethodVarType2wo = stringAnalyzer3.TokenType2()
        val tokenMemberMethodVarName2wo = stringAnalyzer3.TokenName2()
        val tokenMemberMethodVarEquals2wo = stringAnalyzer3.TokenEquals()
        val tokenMemberMethodExpression2wo = stringAnalyzer3.TokenExpression2(false)

        val tokenMemberMethodExpression3wo = stringAnalyzer3.TokenExpression2(false)

        val tokenMemberMethodVarName4wo = stringAnalyzer3.TokenName2()
        val tokenMemberMethodVarEquals4wo = stringAnalyzer3.TokenEquals()
        val tokenMemberMethodExpression4wo = stringAnalyzer3.TokenExpression2(false)

        tokenMemberMethodVarType1wo.addToken(tokenMemberMethodVarName1wo)

        tokenMemberMethodVarType2wo.addToken(tokenMemberMethodVarName2wo)
        tokenMemberMethodVarName2wo.addToken(tokenMemberMethodVarEquals2wo)
        tokenMemberMethodVarEquals2wo.addToken(tokenMemberMethodExpression2wo)

        tokenMemberMethodVarName4wo.addToken(tokenMemberMethodVarEquals4wo)
        tokenMemberMethodVarEquals4wo.addToken(tokenMemberMethodExpression4wo)

        tokenMemberMethodVarType2.addToken(tokenMemberMethodVarName2)
        tokenMemberMethodVarName2.addToken(tokenMemberMethodVarEquals2)
        tokenMemberMethodVarEquals2.addToken(tokenMemberMethodExpression2)
        tokenMemberMethodExpression2.addToken(tokenMethodSemiColonVar2)

        tokenMemberMethodVarType1.addToken(tokenMemberMethodVarName1)
        tokenMemberMethodVarName1.addToken(tokenMethodSemiColonVar1)

        tokenMemberMethodExpression3.addToken(tokenMethodSemiColonVar3)

        tokenMemberMethodVarName4.addToken(tokenAssignArraySuffix4)
        tokenAssignArraySuffix4.addToken(tokenMemberMethodVarEquals4)
        tokenMemberMethodVarEquals4.addToken(tokenMemberMethodExpression4)
        tokenMemberMethodExpression4.addToken(tokenMethodSemiColonVar4)

        val tokenMemberVar = stringAnalyzer3.SingleTokenExclusiveXor(
            tokenMemberVarType1,
            tokenMemberVarType2
        )

        val tokenMemberMethodType = stringAnalyzer3.TokenType2()
        val tokenMemberMethodName = stringAnalyzer3.TokenName2()

        // Arguments' list: () or (Type a, Type b, ...)
        val tokenOpenParenthesizedMethodParameter = stringAnalyzer3.TokenOpenParenthesized()
        val oneArgumentOption1 = stringAnalyzer3.TokenType2()
        val oneArgumentOption2 = stringAnalyzer3.TokenName2()
        val oneArgumentOption = stringAnalyzer3.SingleTokenMandatory(oneArgumentOption1, oneArgumentOption2)

        val multipleArgumentsOption1 = stringAnalyzer3.TokenType2()
        val multipleArgumentsOption2 = stringAnalyzer3.TokenName2()
        val multipleArgumentsOption3 = stringAnalyzer3.TokenComa()
        val multipleArgumentsOptionItem = stringAnalyzer3.SingleTokenMandatory(
            multipleArgumentsOption3,
            multipleArgumentsOption1,
            multipleArgumentsOption2
        )
        val multipleArgumentsOption = stringAnalyzer3.MultiTokenOptional(multipleArgumentsOptionItem)
        val optionsParenthesizedToken = stringAnalyzer3.SingleTokenOptional(
            stringAnalyzer3.SingleTokenMandatory(oneArgumentOption, multipleArgumentsOption)
        )

        val tokenCloseParenthesizedMethodParameter = stringAnalyzer3.TokenCloseParenthesized()
        tokenMemberMethodName.addToken(tokenOpenParenthesizedMethodParameter)
        tokenOpenParenthesizedMethodParameter.addToken(optionsParenthesizedToken)
        optionsParenthesizedToken.addToken(tokenCloseParenthesizedMethodParameter)

        class ActionTokenOpenParenthesizedMethodParameter(token: StringAnalyzer3.Token?) : Action3(token) {
            override fun action(): Boolean {
                if (tokenMemberMethodType.name != null && tokenMemberMethodName.name != null) {
                    stringAnalyzer3.construct.currentMethod = Method()
                    stringAnalyzer3.construct.currentMethod.ofClass = Variable()
                    stringAnalyzer3.construct.currentMethod.ofClass.classStr = tokenMemberMethodType.name
                    stringAnalyzer3.construct.currentMethod.name = tokenMemberMethodName.name

                    if (stringAnalyzer3.construct.currentMethod.instructions.instructionList == null) {
                        stringAnalyzer3.construct.currentMethod.instructions = InstructionBlock()
                    }
                    stringAnalyzer3.construct.pushInstructions(stringAnalyzer3.construct.currentMethod.instructions)
                }
                return true
            }
        }
        ActionTokenOpenParenthesizedMethodParameter(tokenOpenParenthesizedMethodParameter)

        class ActionParamType(token: StringAnalyzer3.Token?) : Action3(token) {
            override fun action(): Boolean {
                val t = token
                if (t != null && t.isSuccessful && t is StringAnalyzerJava2.TokenType2) {
                    val name = t.name
                    if (name != null) {
                        val parameterList = stringAnalyzer3.construct.currentMethod.parameterList
                        val v = Variable()
                        v.classStr = name
                        parameterList.add(v)
                        t.name = null
                    }
                }
                return true
            }
        }

        class ActionParamName(token: StringAnalyzer3.Token?) : Action3(token) {
            override fun action(): Boolean {
                val t = token
                if (t != null && t.isSuccessful && t is StringAnalyzer3.TokenName) {
                    val name = t.name
                    if (name != null) {
                        val parameterList = stringAnalyzer3.construct.currentMethod.parameterList
                        if (parameterList.isEmpty()) {
                            parameterList.add(Variable())
                        }
                        parameterList[parameterList.size - 1].name = name
                        t.name = null
                    }
                }
                return true
            }
        }

        ActionParamType(multipleArgumentsOption1)
        ActionParamType(oneArgumentOption1)
        ActionParamName(multipleArgumentsOption2)
        ActionParamName(oneArgumentOption2)

        class ActionVarType(token: StringAnalyzer3.Token?) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful) {
                    var typeName: String? = null
                    var varName: String? = null
                    if (token == tokenMemberVarSemiColon1 && tokenMemberVarType1.name != null) {
                        typeName = tokenMemberVarType1.name
                        varName = tokenMemberVarName1.name
                        tokenMemberVarType1.name = null
                        tokenMemberVarName1.name = null
                    } else if (token == tokenMemberVarSemiColon2 && tokenMemberVarType2.name != null) {
                        typeName = tokenMemberVarType2.name
                        varName = tokenMemberVarName2.name
                        tokenMemberVarType2.name = null
                        tokenMemberVarName2.name = null
                    }
                    if (typeName != null) {
                        val variable = Variable()
                        variable.classStr = typeName
                        variable.name = varName
                        stringAnalyzer3.construct.currentClass.variableList.add(variable)
                    }
                }
                return true
            }
        }
        ActionVarType(tokenMemberVarSemiColon1)
        ActionVarType(tokenMemberVarSemiColon2)

        tokenMemberMethodType.addToken(tokenMemberMethodName)

        val tokenIf = stringAnalyzer3.TokenKeyword("if")
        val tokenElse = stringAnalyzer3.TokenKeyword("else")
        val tokenWhile = stringAnalyzer3.TokenKeyword("while")
        val tokenDo = stringAnalyzer3.TokenKeyword("do")
        val tokenForVariantColon = stringAnalyzer3.TokenKeyword("for")
        val tokenForVariantSemiColon = stringAnalyzer3.TokenKeyword("for")

        val instruction = stringAnalyzer3.MultiTokenExclusiveXor(
            tokenIf,
            tokenDo,
            tokenWhile,
            tokenForVariantColon,
            tokenForVariantSemiColon,
            tokenReturnKeyword,
            tokenMemberMethodVarType1,
            tokenMemberMethodVarType2,
            tokenMemberMethodVarName4,
            tokenMemberMethodExpression3,
            stringAnalyzer3.TokenSemiColon()
        )
        val instructionIncr = stringAnalyzer3.SingleTokenExclusiveXor(
            tokenMemberMethodVarType2wo,
            tokenMemberMethodVarType1wo,
            tokenMemberMethodVarName4wo,
            tokenMemberMethodExpression3wo
        )

        val tokenSingleInstructionIf = stringAnalyzer3.SingleTokenMandatory(instruction)
        val tokenSingleInstructionVariantSemiColon1 = stringAnalyzer3.SingleTokenMandatory(instructionIncr)
        val tokenSingleInstructionVariantSemiColon2 = stringAnalyzer3.SingleTokenMandatory(instructionIncr)
        val tokenSingleInstructionElse = stringAnalyzer3.SingleTokenMandatory(instruction)
        val tokenSingleInstructionWhile = stringAnalyzer3.SingleTokenMandatory(instruction)
        val tokenSingleInstructionForVariantSemiColon = stringAnalyzer3.SingleTokenMandatory(instruction)
        val tokenSingleInstructionForVariantColon = stringAnalyzer3.SingleTokenMandatory(instruction)

        val tokenMultiMembersInstructions = stringAnalyzer3.MultiTokenExclusiveXor(instruction)
        val tokenMultiMembersInstructionsWhile = stringAnalyzer3.MultiTokenExclusiveXor(instruction)
        val tokenMultiMembersInstructionsIf = stringAnalyzer3.MultiTokenExclusiveXor(instruction)
        val tokenMultiMembersInstructionsElse = stringAnalyzer3.MultiTokenExclusiveXor(instruction)
        val tokenMultiMembersInstructionsDo = stringAnalyzer3.MultiTokenExclusiveXor(instruction)
        val tokenMultiMembersInstructionsForVariantSemiColon = stringAnalyzer3.MultiTokenExclusiveXor(instruction)
        val tokenMultiMembersInstructionsForVariantColon = stringAnalyzer3.MultiTokenExclusiveXor(instruction)

        val tokenOpenBracketMethod = stringAnalyzer3.TokenOpenBracket()
        val tokenCloseBracketMethod = stringAnalyzer3.TokenCloseBracket()
        val optionalMethodInstructions = stringAnalyzer3.SingleTokenOptional(tokenMultiMembersInstructions)

        tokenCloseParenthesizedMethodParameter.addToken(tokenOpenBracketMethod)
        tokenOpenBracketMethod.addToken(optionalMethodInstructions)
        optionalMethodInstructions.addToken(tokenCloseBracketMethod)

        val instructionBlockWhile = stringAnalyzer3.SingleTokenMandatory(
            stringAnalyzer3.TokenOpenBracket(),
            stringAnalyzer3.SingleTokenOptional(tokenMultiMembersInstructionsWhile),
            stringAnalyzer3.TokenCloseBracket()
        )
        val instructionBlockIf = stringAnalyzer3.SingleTokenMandatory(
            stringAnalyzer3.TokenOpenBracket(),
            stringAnalyzer3.SingleTokenOptional(tokenMultiMembersInstructionsIf),
            stringAnalyzer3.TokenCloseBracket()
        )
        val instructionBlockElse = stringAnalyzer3.SingleTokenMandatory(
            stringAnalyzer3.TokenOpenBracket(),
            stringAnalyzer3.SingleTokenOptional(tokenMultiMembersInstructionsElse),
            stringAnalyzer3.TokenCloseBracket()
        )
        val instructionBlockForVariantColon = stringAnalyzer3.SingleTokenMandatory(
            stringAnalyzer3.TokenOpenBracket(),
            stringAnalyzer3.SingleTokenOptional(tokenMultiMembersInstructionsForVariantColon),
            stringAnalyzer3.TokenCloseBracket()
        )
        val instructionBlockForVariantSemiColon = stringAnalyzer3.SingleTokenMandatory(
            stringAnalyzer3.TokenOpenBracket(),
            stringAnalyzer3.SingleTokenOptional(tokenMultiMembersInstructionsForVariantSemiColon),
            stringAnalyzer3.TokenCloseBracket()
        )
        val instructionBlockDo = stringAnalyzer3.SingleTokenMandatory(
            stringAnalyzer3.TokenOpenBracket(),
            stringAnalyzer3.SingleTokenOptional(tokenMultiMembersInstructionsDo),
            stringAnalyzer3.TokenCloseBracket()
        )

        // Parenthesized condition tokens: TokenLogicalExpression captures "(cond)" cleanly
        val logicalExpressionIfToken = stringAnalyzer3.TokenLogicalExpression()
        val logicalExpressionIf = stringAnalyzer3.SingleTokenMandatory(logicalExpressionIfToken)
        val logicalExpressionWhileToken = stringAnalyzer3.TokenLogicalExpression()
        val logicalExpressionWhile = stringAnalyzer3.SingleTokenMandatory(logicalExpressionWhileToken)
        val logicalExpressionDoToken = stringAnalyzer3.TokenLogicalExpression()
        val logicalExpressionDo = stringAnalyzer3.SingleTokenMandatory(logicalExpressionDoToken)

        val instructionsIf = stringAnalyzer3.SingleTokenExclusiveXor(
            instructionBlockIf, tokenSingleInstructionIf
        )
        val instructionsForVariantColon = stringAnalyzer3.SingleTokenExclusiveXor(
            instructionBlockForVariantColon, tokenSingleInstructionForVariantColon
        )
        val instructionsElse = stringAnalyzer3.SingleTokenExclusiveXor(
            instructionBlockElse, tokenSingleInstructionElse
        )
        val instructionsWhile = stringAnalyzer3.SingleTokenExclusiveXor(
            instructionBlockWhile, tokenSingleInstructionWhile
        )
        val instructionsDo = stringAnalyzer3.SingleTokenExclusiveXor(
            instructionBlockDo, stringAnalyzer3.SingleTokenMandatory(instruction)
        )
        val instructionsForVariantSemiColon = stringAnalyzer3.SingleTokenExclusiveXor(
            instructionBlockForVariantSemiColon, tokenSingleInstructionForVariantSemiColon
        )

        tokenIf.addToken(logicalExpressionIf)
        logicalExpressionIf.addToken(instructionsIf)
        tokenElse.addToken(instructionsElse)
        instructionsIf.addToken(stringAnalyzer3.SingleTokenOptional(tokenElse))

        tokenWhile.addToken(logicalExpressionWhile)
        logicalExpressionWhile.addToken(instructionsWhile)

        val tokenWhileDo = stringAnalyzer3.TokenKeyword("while")
        val tokenSemiColonDo = stringAnalyzer3.TokenSemiColon()
        tokenDo.addToken(instructionsDo)
        instructionsDo.addToken(tokenWhileDo)
        tokenWhileDo.addToken(logicalExpressionDo)
        logicalExpressionDo.addToken(tokenSemiColonDo)

        val tokenOpenParenthesizedForColon = stringAnalyzer3.TokenOpenParenthesized()
        val tokenTypeForColon = stringAnalyzer3.TokenType2()
        val tokenNameForColon = stringAnalyzer3.TokenName2()
        val tokenColonForColon = stringAnalyzer3.TokenString(":")
        val tokenExpressionForColon = stringAnalyzer3.TokenExpression1()
        val tokenCloseParenthesizedForColon = stringAnalyzer3.TokenCloseParenthesized()
        tokenForVariantColon.addToken(tokenOpenParenthesizedForColon)
        tokenOpenParenthesizedForColon.addToken(tokenTypeForColon)
        tokenTypeForColon.addToken(tokenNameForColon)
        tokenNameForColon.addToken(tokenColonForColon)
        tokenColonForColon.addToken(tokenExpressionForColon)
        tokenExpressionForColon.addToken(tokenCloseParenthesizedForColon)
        tokenCloseParenthesizedForColon.addToken(instructionsForVariantColon)

        val tokenOpenParenthesizedForSemiColon = stringAnalyzer3.TokenOpenParenthesized()
        val tokenSemiColonFor11SemiColon = stringAnalyzer3.TokenString(";")
        val tokenVarForSemiColonExitCondition = stringAnalyzer3.TokenLogicalExpression1()
        val tokenSemiColonFor12SemiColon = stringAnalyzer3.TokenString(";")
        val tokenCloseParenthesizedForSemiColon = stringAnalyzer3.TokenCloseParenthesized()

        tokenForVariantSemiColon.addToken(tokenOpenParenthesizedForSemiColon)
        tokenOpenParenthesizedForSemiColon.addToken(tokenSingleInstructionVariantSemiColon1)
        tokenSingleInstructionVariantSemiColon1.addToken(tokenSemiColonFor11SemiColon)
        tokenSemiColonFor11SemiColon.addToken(tokenVarForSemiColonExitCondition)
        tokenVarForSemiColonExitCondition.addToken(tokenSemiColonFor12SemiColon)
        tokenSemiColonFor12SemiColon.addToken(tokenSingleInstructionVariantSemiColon2)
        tokenSingleInstructionVariantSemiColon2.addToken(tokenCloseParenthesizedForSemiColon)
        tokenCloseParenthesizedForSemiColon.addToken(instructionsForVariantSemiColon)

        class ActionReturn(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful && stringAnalyzer3.construct.currentInstructions != null) {
                    val instructionRet = Instruction()
                    instructionRet.name = "return"
                    instructionRet.expression.expression = tokenReturnExprInner.expression ?: ""
                    tokenReturnExprInner.expression = null
                    stringAnalyzer3.construct.currentInstructions.instructionList.add(instructionRet)
                }
                return true
            }
        }
        ActionReturn(tokenReturnSemiColon)

        class ActionExpressionType(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful && stringAnalyzer3.construct.currentInstructions != null) {
                    val instructions = stringAnalyzer3.construct.currentInstructions.instructionList
                    if (token == tokenMethodSemiColonVar1) {
                        val instr = Instruction()
                        instr.type = tokenMemberMethodVarType1.name
                        instr.name = tokenMemberMethodVarName1.name
                        instr.expression.leftHand = tokenMemberMethodVarName1.name
                        tokenMemberMethodVarType1.name = null
                        tokenMemberMethodVarName1.name = null
                        instructions.add(instr)
                    } else if (token == tokenMethodSemiColonVar2) {
                        val instr = Instruction()
                        instr.type = tokenMemberMethodVarType2.name
                        instr.name = tokenMemberMethodVarName2.name
                        instr.expression.leftHand = tokenMemberMethodVarName2.name
                        instr.expression.expression = tokenMemberMethodExpression2.expression ?: ""
                        tokenMemberMethodVarType2.name = null
                        tokenMemberMethodVarName2.name = null
                        tokenMemberMethodExpression2.expression = null
                        instructions.add(instr)
                    } else if (token == tokenMethodSemiColonVar4) {
                        val instr = Instruction()
                        val idx = if (tokenAssignIndexExpr4.isSuccessful) {
                            tokenAssignIndexExpr4.toString().removePrefix(".").trim()
                        } else {
                            ""
                        }
                        val lhs = if (idx.isNotEmpty()) {
                            "${tokenMemberMethodVarName4.name}[$idx]"
                        } else {
                            tokenMemberMethodVarName4.name
                        }
                        instr.name = lhs
                        instr.expression.leftHand = lhs
                        instr.expression.expression = tokenMemberMethodExpression4.expression ?: ""
                        tokenMemberMethodVarName4.name = null
                        tokenAssignIndexExpr4.reinit()
                        tokenAssignIndexExpr4.isSuccessful = false
                        tokenMemberMethodExpression4.expression = null
                        instructions.add(instr)
                    } else if (token == tokenMethodSemiColonVar3) {
                        val instr = Instruction()
                        instr.expression.expression = tokenMemberMethodExpression3.expression ?: ""
                        tokenMemberMethodExpression3.expression = null
                        instructions.add(instr)
                    }
                }
                return true
            }
        }
        ActionExpressionType(tokenMethodSemiColonVar1)
        ActionExpressionType(tokenMethodSemiColonVar2)
        ActionExpressionType(tokenMethodSemiColonVar3)
        ActionExpressionType(tokenMethodSemiColonVar4)

        class ActionExpressionTypeWithoutSemiColon(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful) {
                    val instructions = stringAnalyzer3.construct.currentInstructions.instructionList
                    if (instructions.isEmpty()) {
                        instructions.add(Instruction())
                    }
                    val get = instructions.first() as Instruction
                    if (token == tokenMemberMethodVarName1wo) {
                        if (tokenMemberMethodVarType1wo.name != null) {
                            get.type = tokenMemberMethodVarType1wo.name
                            tokenMemberMethodVarType1wo.name = null
                        }
                        if (tokenMemberMethodVarName1wo.name != null) {
                            get.name = tokenMemberMethodVarName1wo.name
                            get.expression.leftHand = tokenMemberMethodVarName1wo.name
                            tokenMemberMethodVarName1wo.name = null
                        }
                    } else if (token == tokenMemberMethodExpression2wo) {
                        if (tokenMemberMethodVarType2wo.name != null) {
                            get.type = tokenMemberMethodVarType2wo.name
                            tokenMemberMethodVarType2wo.name = null
                        }
                        if (tokenMemberMethodVarName2wo.name != null) {
                            get.name = tokenMemberMethodVarName2wo.name
                            get.expression.leftHand = tokenMemberMethodVarName2wo.name
                            tokenMemberMethodVarName2wo.name = null
                        }
                        get.expression.expression = tokenMemberMethodExpression2wo.toString()
                    } else if (token == tokenMemberMethodExpression4wo) {
                        if (tokenMemberMethodVarName4wo.name != null) {
                            get.name = tokenMemberMethodVarName4wo.name
                            get.expression.leftHand = tokenMemberMethodVarName4wo.name
                            tokenMemberMethodVarName4wo.name = null
                        }
                        get.expression.expression = tokenMemberMethodExpression4wo.toString()
                    } else if (token == tokenMemberMethodExpression3wo) {
                        get.expression.expression = tokenMemberMethodExpression3wo.toString()
                    }
                }
                return true
            }
        }
        ActionExpressionTypeWithoutSemiColon(tokenMemberMethodVarName1wo)
        ActionExpressionTypeWithoutSemiColon(tokenMemberMethodExpression2wo)
        ActionExpressionTypeWithoutSemiColon(tokenMemberMethodExpression3wo)
        ActionExpressionTypeWithoutSemiColon(tokenMemberMethodExpression4wo)

        class ActionPushMethod(token: StringAnalyzer3.Token?) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful) {
                    if (tokenMemberMethodName.name != null && tokenMemberMethodName.name.isNotEmpty()
                        && tokenMemberMethodType.name != null && tokenMemberMethodType.name.isNotEmpty()
                    ) {
                        val methodList = stringAnalyzer3.construct.currentClass.methodList
                        methodList.add(stringAnalyzer3.construct.currentMethod)
                        stringAnalyzer3.construct.popInstructions()
                        stringAnalyzer3.construct.currentMethod = Method()
                        tokenMemberMethodName.name = null
                        tokenMemberMethodType.name = null
                    }
                }
                return true
            }
        }
        ActionPushMethod(tokenCloseBracketMethod)

        tokenPackage.addToken(tokenPackageName)
        tokenPackageName.addToken(tokenPackageSemicolon)
        val tokenPackageOptional = stringAnalyzer3.SingleTokenOptional(tokenPackage)
        tokenImport.addToken(tokenImportName)
        tokenImportName.addToken(tokenImportSemicolon)

        val multiTokenMandatoryImport = stringAnalyzer3.MultiTokenOptional(tokenImport)

        tokenPackageOptional.addToken(multiTokenMandatoryImport)
        multiTokenMandatoryImport.addToken(tokenClass)
        tokenClass.addToken(tokenClassName)
        tokenClassName.addToken(tokenOpenBracketClass)

        val choiceMethodMemberOrVar: Token = stringAnalyzer3.SingleTokenExclusiveXor(
            tokenMemberMethodType,
            tokenMemberVar
        )

        val multiTokenOptionalMethodMember = stringAnalyzer3.MultiTokenOptional(choiceMethodMemberOrVar)
        tokenOpenBracketClass.addToken(multiTokenOptionalMethodMember)
        multiTokenOptionalMethodMember.addToken(tokenCloseBracketClass)

        class ActionCloseBracketClass(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful && stringAnalyzer3.construct.currentClass.name != null) {
                    if (stringAnalyzer3.construct.classesWithName(stringAnalyzer3.construct.currentClass.name).isEmpty()) {
                        stringAnalyzer3.construct.classes.add(stringAnalyzer3.construct.currentClass)
                    }
                    stringAnalyzer3.construct.currentClass = Class()
                }
                return true
            }
        }
        ActionCloseBracketClass(tokenCloseBracketClass)

        class ActionIf(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                val expression = logicalExpressionIfToken.expression
                if (expression != null) {
                    val value = ControlledInstructions.If(expression)
                    stringAnalyzer3.construct.currentInstructions.instructionList.add(value)
                    stringAnalyzer3.construct.pushInstructions(value)
                    logicalExpressionIfToken.expression = null
                }
                return true
            }
        }

        class ActionIfInstructions(token: StringAnalyzer3.Token) : Action3(token) {
            init {
                on = ON_NEXT_TOKEN_CALL
            }

            override fun action(): Boolean {
                if (stringAnalyzer3.construct.currentInstructions is ControlledInstructions.If) {
                    stringAnalyzer3.construct.popInstructions()
                }
                return true
            }
        }

        class ActionElse(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                val instructionList = stringAnalyzer3.construct.currentInstructions.instructionList
                if (instructionList.isNotEmpty()) {
                    val lastIf = instructionList.last()
                    if (lastIf is ControlledInstructions.If) {
                        stringAnalyzer3.construct.pushInstructions(lastIf.instructionsElse)
                    }
                }
                return true
            }
        }

        class ActionElseInstructions(token: StringAnalyzer3.Token) : Action3(token) {
            init {
                on = ON_RETURNS_TRUE_NEXT_TOKEN
            }

            override fun action(): Boolean {
                if (token.isSuccessful) {
                    stringAnalyzer3.construct.popInstructions()
                }
                return true
            }
        }

        ActionIf(logicalExpressionIf)
        ActionIfInstructions(instructionsIf)
        ActionElse(tokenElse)
        ActionElseInstructions(instructionsElse)

        class ActionWhileStart(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                val expression = logicalExpressionWhileToken.expression
                if (expression != null) {
                    val value = ControlledInstructions.While(expression)
                    stringAnalyzer3.construct.currentInstructions.instructionList.add(value)
                    stringAnalyzer3.construct.pushInstructions(value)
                    logicalExpressionWhileToken.expression = null
                }
                return true
            }
        }

        class ActionWhileEnd(token: StringAnalyzer3.Token) : Action3(token) {
            init {
                on = ON_RETURNS_TRUE_NEXT_TOKEN
            }

            override fun action(): Boolean {
                if (token.isSuccessful && stringAnalyzer3.construct.currentInstructions is ControlledInstructions.While) {
                    stringAnalyzer3.construct.popInstructions()
                }
                return true
            }
        }

        ActionWhileStart(logicalExpressionWhile)
        ActionWhileEnd(instructionsWhile)

        class ActionForVariantColon(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful) {
                    val type = tokenTypeForColon.name
                    val name = tokenNameForColon.name
                    val expression = tokenExpressionForColon.expression
                    val instruction1 = Instruction()
                    instruction1.type = type
                    instruction1.name = name
                    instruction1.expression = ListInstructions.Instruction(0, name, expression, expression)
                    val value = ControlledInstructions.For(instruction1, expression)
                    stringAnalyzer3.construct.currentInstructions.instructionList.add(value)
                    stringAnalyzer3.construct.pushInstructions(value)
                }
                return true
            }
        }

        class ActionForVariantColonEnd(token: StringAnalyzer3.Token) : Action3(token) {
            init {
                on = ON_RETURNS_TRUE_NEXT_TOKEN
            }

            override fun action(): Boolean {
                if (token.isSuccessful && stringAnalyzer3.construct.currentInstructions is ControlledInstructions.For) {
                    stringAnalyzer3.construct.popInstructions()
                }
                return true
            }
        }
        ActionForVariantColon(tokenCloseParenthesizedForColon)
        ActionForVariantColonEnd(instructionsForVariantColon)

        class ActionForVariantSemiColon(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful) {
                    val value = ControlledInstructions.For(null)
                    stringAnalyzer3.construct.currentInstructions.instructionList.add(value)
                    stringAnalyzer3.construct.pushInstructions(value)
                    (value.firstForInstruction as InstructionBlock).instructionList.add(Instruction())
                    stringAnalyzer3.construct.pushInstructions(value.firstForInstruction)
                }
                return true
            }
        }

        class ActionForVariantSemiColonParseInstruction1(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful) {
                    val instructionFirst = stringAnalyzer3.construct.currentInstructions as Instruction
                    stringAnalyzer3.construct.popInstructions()
                    val forInstruction = stringAnalyzer3.construct.currentInstructions as ControlledInstructions.For
                    forInstruction.firstForInstruction = instructionFirst.instructionList[0] as Instruction
                    forInstruction.controlExpression = (token as StringAnalyzer3.TokenLogicalExpression1).expression
                    (forInstruction.loopInstruction as InstructionBlock).instructionList.add(Instruction())
                    stringAnalyzer3.construct.pushInstructions(forInstruction.loopInstruction)
                }
                return true
            }
        }

        class ActionForVariantSemiColonParseInstruction3(token: StringAnalyzer3.Token) : Action3(token) {
            override fun action(): Boolean {
                if (token.isSuccessful) {
                    val instructionForLoop = stringAnalyzer3.construct.currentInstructions as Instruction
                    stringAnalyzer3.construct.popInstructions()
                    val forInstruction = stringAnalyzer3.construct.currentInstructions as ControlledInstructions.For
                    forInstruction.loopInstruction = instructionForLoop.instructionList[0] as Instruction
                }
                return true
            }
        }

        class ActionForVariantSemiColonEnd(token: StringAnalyzer3.Token) : Action3(token) {
            init {
                on = ON_RETURNS_TRUE_NEXT_TOKEN
            }

            override fun action(): Boolean {
                if (token.isSuccessful && stringAnalyzer3.construct.currentInstructions is ControlledInstructions.For) {
                    stringAnalyzer3.construct.popInstructions()
                }
                return true
            }
        }

        ActionForVariantSemiColon(tokenForVariantSemiColon)
        ActionForVariantSemiColonParseInstruction1(tokenVarForSemiColonExitCondition)
        ActionForVariantSemiColonParseInstruction3(tokenCloseParenthesizedForSemiColon)
        ActionForVariantSemiColonEnd(instructionsForVariantSemiColon)

        return tokenPackageOptional
    }

    @Test
    fun testReadMultiSources() {
        val directoryPath = "resources/text_parser/"
        this.readDir(directoryPath)
    }

    @Test
    fun testDeclarationSimple() {
        val cases = listOf(
            Triple("Double ar;", "Double", "ar"),
            Triple("Double[] b;", "Double[]", "b"),
            Triple("double[][] matrix;", "double[][]", "matrix")
        )

        for ((source, expectedType, expectedName) in cases) {
            val analyzer2 = StringAnalyzerJava2()
            val tokenType2 = analyzer2.TokenType2()
            val tokenName2 = analyzer2.TokenName2()
            val tokenSemiColon2 = analyzer2.TokenSemiColon()
            tokenType2.addToken(tokenName2)
            tokenName2.addToken(tokenSemiColon2)
            val endPos = tokenType2.parse(source, 0)
            assertTrue(tokenType2.isSuccessful, "Java2 declaration failed for '$source'")
            assertEquals(source.length, endPos, "Java2 should consume full '$source'")
            assertEquals(expectedType, tokenType2.name)
            assertEquals(expectedName, tokenName2.name)

            val analyzer1 = StringAnalyzerJava1()
            val t1 = analyzer1.TokenType2()
            val n1 = analyzer1.TokenName2()
            val s1 = analyzer1.TokenSemiColon()
            t1.addToken(n1)
            n1.addToken(s1)
            val endPos1 = t1.parse(source, 0)
            assertTrue(t1.isSuccessful, "Java1 declaration failed for '$source'")
            assertEquals(source.length, endPos1, "Java1 should consume full '$source'")
            assertEquals(expectedType, t1.name)
            assertEquals(expectedName, n1.name)
        }
    }

    @Test
    fun testExpression2() {
        val pureExpressions = listOf(
            "name",
            "1+1",
            "func2(i1).func3().a",
            "func2(i1).func3().ab.cd",
            "func2(i1).func3().func4()",
            "func2(i1);\nb = func3().a",
            "pixels[x][y].red",
            "double [] a = func2(i1);\nb = func3().a",
            "double double double double double double double double double double",
            "double double double double; double double double double; double double;",
            "c + b / a",
            "-d / 2"
        )

        for (s in pureExpressions) {
            val stringAnalyzerJava2 = StringAnalyzerJava2()
            var pos = 0
            val tokens = ArrayList<String>()
            while (pos < s.length) {
                val tokenExpression2 = stringAnalyzerJava2.TokenExpression2()
                val nextPos = tokenExpression2.parse(s, pos)
                assertTrue(tokenExpression2.isSuccessful, "Expected success parsing '$s' at pos=$pos (rem='${s.substring(pos)}')")
                assertTrue(nextPos > pos, "Expected progress parsing '$s' at pos=$pos")
                pos = nextPos
                val str = tokenExpression2.toString()
                if (str.isNotEmpty()) {
                    tokens.add(if (str.startsWith(".")) str.substring(1) else str)
                }
            }
            assertEquals(s.length, pos, "Expected full parse of '$s'")
            assertTrue(tokens.isNotEmpty())
        }

        // Verify exact decomposed DataExpression output on key chained/array/algebraic cases
        val chainAnalyzer = StringAnalyzerJava2()
        val chainTok = chainAnalyzer.TokenExpression2()
        val chainEnd = chainTok.parse("func2(i1).func3().a", 0)
        assertTrue(chainTok.isSuccessful)
        assertEquals(19, chainEnd)
        assertEquals(".func2(i1).func3().a", chainTok.toString())

        val arrAnalyzer = StringAnalyzerJava2()
        val arrTok = arrAnalyzer.TokenExpression2()
        assertEquals(16, arrTok.parse("pixels[x][y].red", 0))
        assertTrue(arrTok.isSuccessful)
        assertEquals(".pixels[x][y].red", arrTok.toString())

        val algAnalyzer = StringAnalyzerJava2()
        val algTok = algAnalyzer.TokenExpression2()
        assertEquals(9, algTok.parse("c + b / a", 0))
        assertTrue(algTok.isSuccessful)
        assertEquals(".c + b / a", algTok.toString())

        // Verify TokenExpression2toString utility
        val formatter = TokenExpression2toString()
        val formatted = formatter.toString("func2(i1);\nb = func3().a")
        assertTrue(formatted.contains("func2(i1);"), "Unexpected formatted: $formatted")
        assertTrue(formatted.contains("b = func3().a"), "Unexpected formatted: $formatted")

        // Verify method header + body expression scanning
        val methodSource = "public double func1(double a,  double b) { double r = -2*a*b; return r+1; }"
        val methodAnalyzer = StringAnalyzerJava2()
        var pos = 0
        val headerTokens = ArrayList<String>()
        while (pos < methodSource.length) {
            val te = methodAnalyzer.TokenExpression2()
            val next = te.parse(methodSource, pos)
            if (!te.isSuccessful) break
            pos = next
            headerTokens.add(te.toString().removePrefix("."))
        }
        assertEquals(listOf("public", "double", "func1(double a,  double b)"), headerTokens)
        assertEquals('{', methodSource[methodSource.indexOf('{', pos)])
    }

    @Test
    fun testJava1ExpressionAndSequenceTokens() {
        val java1 = StringAnalyzerJava1()
        val exprTok = java1.TokenExpression2()
        val expr = "func2(i1).func3().a;"
        val end = exprTok.parse(expr, 0)
        assertTrue(exprTok.isSuccessful)
        // StringAnalyzerJava1 stops before ';'
        assertEquals(expr.length - 1, end)
        assertEquals(".func2(i1).func3().a", exprTok.toString())

        val seqAnalyzer = StringAnalyzerJava2()
        val seq = seqAnalyzer.MultiTokenSequence(
            seqAnalyzer.TokenOpenParenthesized(),
            seqAnalyzer.TokenCloseParenthesized(),
            seqAnalyzer.TokenComa(),
            seqAnalyzer.TokenName2()
        )
        val seqEnd = seq.parse("(a, b, c)", 0)
        assertTrue(seq.isSuccessful)
        assertEquals(9, seqEnd)

        val firstOrNext = seqAnalyzer.FirstTokenOrOneNext(
            seqAnalyzer.TokenKeyword("val"),
            seqAnalyzer.TokenName2()
        )
        val fnEnd = firstOrNext.parse("val count", 0)
        assertTrue(firstOrNext.isSuccessful)
        assertEquals(9, fnEnd)
    }

    @Test
    fun testKotlinParsing() {
        val kotlinSource = """
            package one.empty3.sample

            import java.lang.Math

            class KotlinCalc {
                val factor: Double = 2.0
                var count: Int = 0

                fun compute(a: Double, b: Double): Double {
                    var res: Double = a + b * factor
                    if (res < 0) {
                        res = -res
                    } else {
                        res = res + 1
                    }
                    for (item in items) {
                        count = count + 1
                    }
                    while (count < 10) {
                        count = count + 1
                    }
                    return res
                }
            }
        """.trimIndent()

        val analyzer = StringAnalyzerJava2()
        val parsedLen = analyzer.parseKotlin(kotlinSource)
        assertEquals(kotlinSource.length, parsedLen)

        val construct = analyzer.construct
        assertEquals(1, construct.classes.size)
        val parsedClass = construct.classes[0]
        assertEquals("KotlinCalc", parsedClass.name)
        assertEquals("one.empty3.sample", parsedClass.packageName)
        assertEquals(2, parsedClass.variableList.size)
        assertEquals("factor", parsedClass.variableList[0].name)
        assertEquals("Double", parsedClass.variableList[0].classStr)
        assertEquals("count", parsedClass.variableList[1].name)
        assertEquals("Int", parsedClass.variableList[1].classStr)

        assertEquals(1, parsedClass.methodList.size)
        val computeMethod = parsedClass.methodList[0]
        assertEquals("compute", computeMethod.name)
        assertEquals("Double", computeMethod.ofClass.classStr)
        assertEquals(2, computeMethod.parameterList.size)
        assertEquals("a", computeMethod.parameterList[0].name)
        assertEquals("Double", computeMethod.parameterList[0].classStr)
        assertEquals("b", computeMethod.parameterList[1].name)
        assertEquals("Double", computeMethod.parameterList[1].classStr)

        val bodyInstrs = computeMethod.instructions.instructionList
        assertEquals(5, bodyInstrs.size)
        assertTrue(bodyInstrs[1] is ControlledInstructions.If)
        val ifNode = bodyInstrs[1] as ControlledInstructions.If
        assertTrue(ifNode.instructionsList.isNotEmpty())
        assertTrue(ifNode.instructionsElse.instructionList.isNotEmpty())
        assertTrue(bodyInstrs[2] is ControlledInstructions.For)
        assertTrue(bodyInstrs[3] is ControlledInstructions.While)

        val reconstructed = construct.toLangStringJava(false)
        assertTrue(reconstructed.contains("class KotlinCalc"), "Reconstructed: $reconstructed")
        assertTrue(reconstructed.contains("compute"), "Reconstructed: $reconstructed")
    }

    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val analyzerTestStringAnalyzer9 = TestStringAnalyzer9()
            analyzerTestStringAnalyzer9.testExpression2()
            analyzerTestStringAnalyzer9.testDeclarationSimple()
            analyzerTestStringAnalyzer9.testReadMultiSources()
            analyzerTestStringAnalyzer9.testKotlinParsing()
        }
    }
}