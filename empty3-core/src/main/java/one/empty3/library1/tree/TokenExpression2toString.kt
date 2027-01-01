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

package one.empty3.library1.tree

import one.empty3.library1.tree.StringAnalyzerJava2.TokenExpression2

@Suppress("CAST_NEVER_SUCCEEDS")
class TokenExpression2toString {
    /**
     * Converts string to tokenized string representation
     */
    public fun toString(s: String): String {
        val sb: StringBuilder = StringBuilder()
        val stringAnalyzerJava2: StringAnalyzerJava2 = StringAnalyzerJava2()
        var result = true
        var pos = 0
        var hasNextToken = true
        while (hasNextToken) {
            var tokenExpression2: StringAnalyzerJava2.TokenExpression2 = stringAnalyzerJava2.TokenExpression2()
            var premier = true
            // Parses tokens; appends to string builder
            while (pos < s.length && result) {
                val prevPos = pos
                if (!premier)
                    sb.append(" ")
                tokenExpression2 = stringAnalyzerJava2.TokenExpression2()
                pos = tokenExpression2.parse(s, pos)
                result = tokenExpression2.isSuccessful

                // Extracts token string; replaces semicolons with newline
                val tokenStr = tokenExpression2.toString()
                val tokenString = if (tokenStr.isNotEmpty()) {
                    val temp = if (tokenStr.startsWith(".")) tokenStr.substring(1) else tokenStr
                    if (temp.contains(';')) {
                        temp.replace(";", ";\n")
                    } else temp
                } else ""
                premier = false
                if (tokenString.isNotEmpty()) {
                    sb.append(tokenString)
                }
                if (pos <= prevPos) {
                    break
                }
            }
            if (tokenExpression2.hasNextToken()) {
                hasNextToken = true
                tokenExpression2 = tokenExpression2.nextToken as TokenExpression2
            } else {
                break
            }
        }
        return sb.toString().trim()
    }

    fun toString(tokenExpression2: StringAnalyzerJava2.TokenExpression2): String {
        var expression2 = tokenExpression2
        var hasNextToken = true
        val sb = StringBuilder()
        while (hasNextToken) {
            // Extracts token string, handling semicolon replacement
            val tokenString = if (expression2.toString().length > 0) {
                val temp = expression2.toString().substring(1)
                if (temp.length >= 1 && temp.contains(';')) {
                    temp.replace(";", ";\n")
                } else temp
            } else ""
            
            sb.append(tokenString).append(" ")
    
            if (expression2.hasNextToken()) {
                expression2 = expression2.nextToken as TokenExpression2
            } else {
                hasNextToken = false
            }
        }
        return sb.toString()
    }
}

