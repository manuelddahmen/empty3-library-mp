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
import one.empty3.library.*;


/***
* Todo pointscurve, tangent (c1)
*/
public class PolyCurve extends ParametricCurve {
    private StructureMatrix<ParametricCurve> curves = new StructureMatrix<>(1, ParametricCurve.class);
    private StructureMatrix<Double> us = new StructureMatrix<>(1, Double.class);
    private StructureMatrix<Double> vs = new StructureMatrix<>(1, Double.class);

    public PolyCurve() {
        super();
    }

    public StructureMatrix<ParametricCurve> getCurves() {
        return curves;
    }

    public void setCurves(StructureMatrix<ParametricCurve> curves) {
        this.curves = curves;
    }

    public StructureMatrix<Double> getUs() {
        return us;
    }

    public void setUs(StructureMatrix<Double> us) {
        this.us = us;
    }

    public StructureMatrix<Double> getVs() {
        return vs;
    }

    public void setVs(StructureMatrix<Double> vs) {
        this.vs = vs;
    }

    @Override
    public void declareProperties() {
        super.declareProperties();
        getDeclaredDataStructure().put("curves/curves", curves);
        getDeclaredDataStructure().put("us/us", us);
        getDeclaredDataStructure().put("vs/vs", vs);
    }
}
