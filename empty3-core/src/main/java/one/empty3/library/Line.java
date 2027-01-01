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
 *  * Created by Manuel D Dahmen -2026
 *
 *
 */

package one.empty3.library;

import one.empty3.library.core.nurbs.ParametricCurve;

public class Line extends ParametricCurve {
    private StructureMatrix<Point3D> base = new StructureMatrix<>(0, Point3D.class);
    private StructureMatrix<Point3D> top = new StructureMatrix<>(0, Point3D.class);

    public Line() {
        super();
        this.base.setElem(Point3D.O0);
        this.top.setElem(Point3D.Y);
    }

    public Line(Point3D base, Point3D top) {
        this.base.setElem(base);
        this.top.setElem(top);
    }

    @Override
    public Point3D calculerPoint3D(double u) {
        return base.getElem().multiply(1 - u)
                .add(top.getElem().multiply(u));
    }

    public void setBase(Point3D base) {
        this.base.setElem(base);
    }

    public void setBase(StructureMatrix<Point3D> base) {
        this.base = base;
    }

    public void setTop(Point3D top) {
        this.top.setElem(top);
    }

    public void setTop(StructureMatrix<Point3D> top) {
        this.top = top;
    }

    public Point3D getTop() {
        return top.getElem();
    }

    public Point3D getBase() {
        return base.getElem();
    }

    @Override
    public void declareProperties() {
        super.declareProperties();
        getDeclaredDataStructure().put("base/Bottom of the line", base);
        getDeclaredDataStructure().put("top/Top of the line", top);
    }
}
