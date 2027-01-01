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


package one.empty3.library.core.mesh;

import one.empty3.library.*;
import one.empty3.library.core.nurbs.*;
import one.empty3.library.core.tribase.TRIEllipsoide;

/*__
 * Meta Description missing
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class Mesh extends ParametricSurface {

    public static final int MESH_SHAPE_CUBE = 0;
    public static final int MESH_SHAPE_ELLIPSOID = 1;
    public static final int MESH_SHAPE_PLANE = 2;
    public static final int MESH_SHAPE_BEZIER = 4;
    StructureMatrix<Integer> meshType = new StructureMatrix(0, Integer.class);
    public static final int MESH_ADD_TYPE_SUBDIVID = 8;
    public static final int MESH_ADD_TYPE_EXPAND = 16;
    public static final int MESH_POINT_ADD_STYLE_HEIGHT = 32;
    public static final int MESH_POINT_ADD_STYlE_SMOOTHED = 64;
    public static final int MESH_POINT_ADD_STYlE_ANGULAR = 128;
    private StructureMatrix<SurfaceParametriquePolynomialeBezier> baseBezier = new StructureMatrix<>(0, SurfaceParametriquePolynomialeBezier.class);
    private StructureMatrix<Sphere> baseSphere = new StructureMatrix<>(0, Sphere.class);
    private StructureMatrix<Cube> baseCube = new StructureMatrix<>(0, Cube.class);
    private StructureMatrix<TRIEllipsoide> baseEllipse = new StructureMatrix<>(0, TRIEllipsoide.class);

    private StructureMatrix<Point3D> pAdd = new StructureMatrix<>(1, Point3D.class);

    @Override
    public Point3D calculerPoint3D(double u, double v) {
        throw new UnsupportedOperationException("Calculer point du polygone");
    }

    public Mesh() {
    }

    @Override
    public void declareProperties() {
        super.declareProperties();
        getDeclaredDataStructure().put("meshType/Mesh type", meshType);
        getDeclaredDataStructure().put("baseSphere/Base of type 'Sphere'", baseSphere);
        getDeclaredDataStructure().put("baseCube/Base of type 'Cube'", baseCube);
        getDeclaredDataStructure().put("baseEllipse/Base of type 'Ellipse'", baseEllipse);
        getDeclaredDataStructure().put("baseBezier/Base of type 'Bezier Surface'", baseBezier);
        getDeclaredDataStructure().put("pAdd/Add Points At Location", pAdd);
        // Suggérer des points intermédiares -> confirmer ou proposer autre constellation
    }

    public StructureMatrix<Integer> getMeshType() {
        return meshType;
    }

    public void setMeshType(StructureMatrix<Integer> meshType) {
        this.meshType = meshType;
    }

    public StructureMatrix<Sphere> getBaseSphere() {
        return baseSphere;
    }

    public void setBaseSphere(StructureMatrix<Sphere> baseSphere) {
        this.baseSphere = baseSphere;
    }

    public StructureMatrix<Cube> getBaseCube() {
        return baseCube;
    }

    public void setBaseCube(StructureMatrix<Cube> baseCube) {
        this.baseCube = baseCube;
    }

    public StructureMatrix<TRIEllipsoide> getBaseEllipse() {
        return baseEllipse;
    }

    public void setBaseEllipse(StructureMatrix<TRIEllipsoide> baseEllipse) {
        this.baseEllipse = baseEllipse;
    }

    public StructureMatrix<SurfaceParametriquePolynomialeBezier> getBaseBezier() {
        return baseBezier;
    }

    public void setBaseBezier(StructureMatrix<SurfaceParametriquePolynomialeBezier> baseBezier) {
        this.baseBezier = baseBezier;
    }

    public StructureMatrix<Point3D> getPAdd() {
        return pAdd;
    }

    public void setPAdd(StructureMatrix<Point3D> pAdd) {
        this.pAdd = pAdd;
    }
}
