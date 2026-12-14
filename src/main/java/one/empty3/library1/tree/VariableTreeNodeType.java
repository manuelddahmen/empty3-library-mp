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

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import one.empty3.library.StructureMatrix;

/*__
 * Created by manuel on 16-12-16.
 */
public class VariableTreeNodeType extends TreeNodeType {
    String varName;
    Map<String, String> parametersValueVec;
    private Map<String, Double> parametersValues;
    private Map<String, StructureMatrix<Double>> parametersValuesVecComputed;

    public VariableTreeNodeType(AlgebraicTree tree) {
        this.algebraicTree = tree;
    }

    @Override
    public void setValues(Object[] values) {
        super.setValues(values);
        varName = (String) values[0];
        if (values.length >= 4) {
            parametersValueVec = algebraicTree.getParametersValuesVec();
            parametersValues = algebraicTree.getParametersValues();
            parametersValuesVecComputed = algebraicTree.getParametersValuesVecComputed();
        }
    }

    public static Double getBuiltInConstant(String name) {
        if (name == null) {
            return null;
        }
        return switch (name.trim()) {
            case "e", "E" -> Math.E;
            case "pi", "PI" -> Math.PI;
            default -> null;
        };
    }

    public static boolean isBuiltInConstant(String name) {
        return getBuiltInConstant(name) != null;
    }

    @Override
    public StructureMatrix<Double> eval() {
        StructureMatrix<Double> doubleStructureMatrix = new StructureMatrix<>(0, Double.class);
        try {
            Map<String, Double> liveParams = (algebraicTree != null && algebraicTree.getParametersValues() != null)
                    ? algebraicTree.getParametersValues() : parametersValues;
            Map<String, StructureMatrix<Double>> liveVecParams = (algebraicTree != null && algebraicTree.getParametersValuesVecComputed() != null)
                    ? algebraicTree.getParametersValuesVecComputed() : parametersValuesVecComputed;

            if (liveParams != null && liveParams.get(varName) != null) {
                doubleStructureMatrix = new StructureMatrix<>(0, Double.class);
                Double d = liveParams.get(varName);
                doubleStructureMatrix.setElem(d);
                return doubleStructureMatrix;
            } else if (liveVecParams != null && liveVecParams.containsKey(varName) && liveVecParams.get(varName) != null) {
                StructureMatrix<Double> vecVal = liveVecParams.get(varName);
                switch (vecVal.getDim()) {
                    case 0 -> {
                        Double d = vecVal.getElem();
                        if (d != null) {
                            doubleStructureMatrix = new StructureMatrix<>(0, Double.class);
                            doubleStructureMatrix.setElem(d, 0);
                            return doubleStructureMatrix;
                        }
                    }
                    case 1 -> {
                        doubleStructureMatrix = new StructureMatrix<>(1, Double.class);
                        for (int i = 0; i < vecVal.data1d.size(); i++) {
                            doubleStructureMatrix.setElem(vecVal.data1d.get(i), i);
                        }
                        return doubleStructureMatrix;
                    }
                }
            }

            Double builtIn = getBuiltInConstant(varName);
            if (builtIn != null) {
                doubleStructureMatrix.setElem(builtIn);
                return doubleStructureMatrix;
            }
        } catch (RuntimeException ex) {
            ex.printStackTrace();
            return doubleStructureMatrix;
        }
        return doubleStructureMatrix;
    }
}
