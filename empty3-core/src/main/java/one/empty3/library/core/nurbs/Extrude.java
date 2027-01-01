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

package one.empty3.library.core.nurbs;

import one.empty3.library.Point3D;
import one.empty3.library.StructureMatrix;

/*__
 * Created by manue on 29-12-19.
 */
public class Extrude extends ExtrusionCurveCurve {
    private StructureMatrix<CourbeParametriquePolynomialeBezier> base = new StructureMatrix<>(0, CourbeParametriquePolynomialeBezier.class);
    private StructureMatrix<CourbeParametriquePolynomialeBezier> path = new StructureMatrix<>(0, CourbeParametriquePolynomialeBezier.class);

    public Extrude() {
        base.setElem(new CourbeParametriquePolynomialeBezier());
        path.setElem(new CourbeParametriquePolynomialeBezier());
    }


    @Override
    public Point3D calculerPoint3D(double u, double v) {
        return base.getElem().calculerPoint3D(u).plus(path.getElem().calculerPoint3D(v).moins(path.getElem().calculerPoint3D(0.0)));
    }
    @Override
    public void declareProperties() {
        super.declareProperties();
        getDeclaredDataStructure().remove("base/Surface à extruder");
        getDeclaredDataStructure().remove("path/Chemin d'extrusion");
        getDeclaredDataStructure().put("base/courbe a extruder", base);
        getDeclaredDataStructure().put("path/courbe normale d'extrusion", path);
    }

    @Override
    public void setBase(StructureMatrix<ParametricCurve> base) {
        this.base.copyFrom(base);
        super.setBase(base);
    }

    @Override
    public void setPath(StructureMatrix<ParametricCurve> path) {
        this.path.copyFrom(path);
        super.setPath(path);
    }
}
