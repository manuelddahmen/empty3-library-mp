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

import java.util.Map;

import one.empty3.library.StructureMatrix;
import one.empty3.library1.tree.TreeNode;
import one.empty3.library1.tree.VariableTreeNodeType;

/*__
 * Created by Manuel Dahmen on 15-12-16.
 */
public class TreeNodeVariable extends TreeNode {

    public TreeNodeVariable(AlgebraicTree tree, TreeNode src, Object[] objects, VariableTreeNodeType variableTreeNodeType) {
        super(tree, src, objects, variableTreeNodeType);

    }

    @Override
    public StructureMatrix<Double> eval() {
        if (type instanceof VariableTreeNodeType) {
            return type.eval();
        }
        StructureMatrix<Double> res = new StructureMatrix<>(0, Double.class);
        String varName = (objects != null && objects.length > 0 && objects[0] instanceof String) ? (String) objects[0] : expressionString;
        Double val = null;
        if (objects != null && objects.length > 1 && objects[1] instanceof Map) {
            val = (Double) ((Map<?, ?>) objects[1]).get(varName);
        }
        if (val == null) {
            val = VariableTreeNodeType.getBuiltInConstant(varName);
        }
        return res.setElem(val);
    }
}
