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

package one.empty3.library;
/*__
 * @author Manuel Dahmen
 */
public class Camera extends CameraBox {

    private static final long serialVersionUID = 2743860672948547944L;

    protected StructureMatrix<Point3D> eye = new StructureMatrix<>(0, Point3D.class);
    protected StructureMatrix<Point3D> lookat = new StructureMatrix<>(0, Point3D.class);

    protected StructureMatrix<Double> scale = new StructureMatrix<>(0, Double.class);
    protected StructureMatrix<Boolean> imposerMatrice = new StructureMatrix<>(0, Boolean.class);
    protected StructureMatrix<Matrix33> matrice = new StructureMatrix<>(0, Matrix33.class);
    protected final StructureMatrix<Point3D> verticale = new StructureMatrix<>(0, Point3D.class);

    {
        matrice.setElem(Matrix33.I);
        scale.setElem(1.0);
        imposerMatrice.setElem(false);
    }

    private Barycentre position;

    public Camera(boolean pass) {
        imposerMatrice.setElem(false);
        scale.setElem(1.0);
    }

    public Camera() {
        this(new Point3D(100d, 0d, 0.0), Point3D.O0, Point3D.Y);
    }

    public Point3D getVerticale() {
        return verticale.getElem();
    }

    @Deprecated
    public Camera(Point3D eye, Point3D lookat) {
        this(eye, lookat, null);
        scale.setElem(1.0);
        //calculerMatrice(null);
    }

    public Camera(Point3D eye, Point3D lookat, Point3D up) {
        imposerMatrice.setElem(false);
        this.eye.setElem(eye);
        this.lookat.setElem(lookat);
        if (up != null)
            verticale.setElem(up);
        calculerMatrice(up);

    }

    protected void rotateMatrixXaxis(double angle) {
        matrice.setElem(Matrix33.rotationX(angle).mult(matrice.getElem()));
    }

    protected void rotateMatrixYaxis(double angle) {
        matrice.setElem(Matrix33.rotationY(angle).mult(matrice.getElem()));

    }

    protected void rotateMatrixZaxis(double angle) {
        matrice.setElem(Matrix33.rotationZ(angle).mult(matrice.getElem()));

    }


    protected Point3D calculerVerticaleParDefaut(Point3D senseAxeCamera) {
        Point3D z = senseAxeCamera.norme1();
        return Point3D.Z.prodVect(z).mult(-1d).prodVect(z).norme1();
    }

    protected Point3D calculerHorizontaParDefaut(Point3D senseAxeCamera) {
        Point3D z = senseAxeCamera.norme1();
        return z.prodVect(Point3D.X).prodVect(z).norme1();
    }

    public void setMatrix(Point3D x, Point3D y, Point3D z) {
        Matrix33 m = new Matrix33();

        // Z SORT DE L4ECRAN
        for (int j = 0; j < 3; j++) {
            m.set(j, 2, z.get(j));
        }
        // X HORIZONTALE VERS LA GAUCHE
        for (int j = 0; j < 3; j++) {
            m.set(j, 0, x.get(j));
        }
        // Y VERTICALE VERS LE BAS
        for (int j = 0; j < 3; j++) {
            m.set(j, 1, y.get(j));
        }
        this.matrice.setElem(m.tild());
    }

    public void setMatrix(Matrix33 m) {
        // Z SORT DE L4ECRAN

        this.matrice.setElem(m.tild());
    }

    public void calculerMatrice(Point3D vertical) {
        if (!Boolean.TRUE.equals(imposerMatrice.getElem())) {
            Point3D lookatPt = getLookat();
            Point3D eyePt = getEye();
            if (lookatPt == null || eyePt == null) {
                return;
            }
            if (vertical == null) {
                verticale.setElem(calculerVerticaleParDefaut(lookatPt.moins(eyePt)));
            } else {
                verticale.setElem(vertical);
            }

            Point3D z = lookatPt.moins(eyePt).norme1();
            Point3D x = z.prodVect(verticale.getElem()).norme1();
            Point3D y = z.prodVect(x);

            setMatrix(x, y, z);
        }
    }

    public Point3D calculerPointDansRepere(Point3D p) {
        if (p == null) {
            return null;
        }
        Point3D e = eye.getElem();
        Matrix33 m = matrice.getElem();
        double dx = p.getX() - e.getX();
        double dy = p.getY() - e.getY();
        double dz = p.getZ() - e.getZ();
        Double scObj = scale.getElem();
        double sc = scObj != null ? scObj : 1.0;
        double cx = (m.get(0, 0) * dx + m.get(0, 1) * dy + m.get(0, 2) * dz) * sc;
        double cy = (m.get(1, 0) * dx + m.get(1, 1) * dy + m.get(1, 2) * dz) * sc;
        double cz = (m.get(2, 0) * dx + m.get(2, 1) * dy + m.get(2, 2) * dz) * sc;
        Point3D p2 = Point3D.of(cx, cy, cz);
        p2.texture(p.texture());
        return p2;
    }

    /*__
     * @return
     */
    public Point3D eye() {
        return getEye();
    }

    public Point3D getEye() {
        return eye.getElem();
    }

    public void setEye(Point3D eye) {
        this.eye.setElem(eye);
    }

    public void setEye(StructureMatrix<Point3D> eye) {
        this.eye = eye;
    }

    public Point3D getLookat() {
        return lookat.getElem();
    }

    public void setLookat(Point3D lookat) {
        this.lookat.setElem(lookat);
    }

    public void setLookat(StructureMatrix<Point3D> lookat) {
        this.lookat = lookat;
    }

    public StructureMatrix<Boolean> getImposerMatrice() {
        return imposerMatrice;
    }

    public void setImposerMatrice(StructureMatrix<Boolean> imposerMatrice) {
        this.imposerMatrice = imposerMatrice;
    }

    public void setVerticale(StructureMatrix<Point3D> verticale) {
        this.verticale.copyFrom(verticale);
    }

    public void imposerMatrice(boolean im) {
        this.imposerMatrice.setElem(im);
    }

    public void imposerMatrice(Matrix33 mat) {
        this.imposerMatrice.setElem(true);
        this.matrice.setElem(mat);
    }


    @Override
    public String toString() {
        return "camera (\n\t" + eye.toString() + "\n\t" + lookat.toString()
                + "\n\t)";
    }

    public Matrix33 getMatrice() {
        return matrice.getElem();
    }

    public Matrix33 getMatrix() {
        return matrice.getElem();
    }

    public void setMatrice(Matrix33 matrice) {
        this.matrice.setElem(matrice);
    }

    public void setMatrice(StructureMatrix<Matrix33> matrice) {
        this.matrice = matrice;
    }

    {
    }

    @Override
    public void declareProperties() {
        super.declareProperties();
        getDeclaredDataStructure().put("imposerMatrice/imposerMatrice", imposerMatrice);
        getDeclaredDataStructure().put("eye/eye", eye);
        getDeclaredDataStructure().put("lookat/lookAt", lookat);
        getDeclaredDataStructure().put("matrice/matrice", matrice);
        getDeclaredDataStructure().put("verticale/verticale", verticale);
        getDeclaredDataStructure().put("scale/scale", scale);
    }

    public Point coordinatesPointScreenPerspective(Point3D x3d, int la, int ha) {
        boolean conditionInBounds =
                (x3d.getZ() > 0 && -getAngleX() < Math.atan(x3d.getX() / x3d.getZ())
                        && Math.atan(x3d.getX() / x3d.getZ()) < getAngleX() && -getAngleY() < Math.atan(x3d.getY() / x3d.getZ())
                        && Math.atan(x3d.getY() / x3d.getZ()) < getAngleY());
        /*if (!conditionInBounds) {
            x3d = pointIntersects(x3d, la, ha);
        }*/

        if (x3d != null && x3d.getZ() > 0 /*&& conditionInBounds*/) {

            double scale = (1.0 / (x3d.getZ()));

            double x = (x3d.getX() * scale / Math.tan(getAngleX()) * la / 2);
            double y = (-x3d.getY() * scale / Math.tan(getAngleY()) * ha / 2);

            return new Point(
                    (int) (x + (double) la / 2),
                    (int) (-y + (double) ha / 2));
        }
        return null;

    }

    private double coordXfAxZ(double angleX, double z, double xBase, double la, double ha, boolean xOrY) {
        return Math.sin(angleX) * Math.sqrt(z * z + xBase * xBase);//(xOrY?la:ha);//
    }

    private Point3D pointIntersects(Point3D x3d, int la, int ha) {
        if (x3d.get(2) < 0)
            return null;
        double ax = getAngleX() / 2.;
        double ay = getAngleY() / 2.;
        if (!(-getAngleX() < Math.atan(x3d.get(0) / x3d.get(2)))) {
            return new Point3D(
                    coordXfAxZ(-ax, x3d.get(2), x3d.get(0), la, ha, true),
                    x3d.get(1), x3d.get(2));
        }
        if (!(Math.atan(x3d.get(0) / x3d.get(2)) < getAngleX())) {
            return new Point3D(coordXfAxZ(ax, x3d.get(2), x3d.get(0), la, ha, true),
                    x3d.get(1), x3d.get(2));
        }
        if (!(-getAngleY() < Math.atan(x3d.get(1) / x3d.get(2)))) {
            return new Point3D(x3d.get(0), coordXfAxZ(-ay, x3d.get(2), x3d.get(1), la, ha, false),
                    x3d.get(2));
        }
        if (!(Math.atan(x3d.get(1) / x3d.get(2)) < getAngleY())) {
            return new Point3D(x3d.get(0), coordXfAxZ(ay, x3d.get(2), x3d.get(1), la, ha, false),
                    x3d.get(2));
        }
        return null;
    }

    public Point coordinatesPointScreenIso(Point3D p, ZBufferImpl.Box2D box, int la, int ha) {
        Point p2 = new Point(
                (int) (1.0 * la / (box.getMaxx() - box.getMinx()) * (p.getX() - box.getMinx())),
                ha - (int) (1.0 * ha / (box.getMaxy() - box.getMiny()) * (p.getY() - box.getMiny())));
        if (p2.getX() >= 0.0 && p2.getX() < la && p2.getY() >= 0 && p2.getY() < ha) {
            return p2;
        } else {
            return null;
        }
    }


    public Point coordinatesPoint2D(Point3D p, ZBuffer impl) {
        switch (type) {
            case PERSPECTIVE_ISOMETRIQUE:
                return coordinatesPointScreenIso(calculerPointDansAxesIso(p), impl.getCube(), impl.la(), impl.ha());
            case PERSPECTIVE_POINTDEFUITE:
                return projectAndDepth(p, impl, null);
            default:
                throw new UnsupportedOperationException("Type de perspective non reconnu");
        }
    }

    public Point projectAndDepth(Point3D p, ZBuffer impl, double[] outCamZ) {
        if (p == null) {
            return null;
        }
        if (type == PERSPECTIVE_POINTDEFUITE) {
            Point3D e = eye.getElem();
            Matrix33 m = matrice.getElem();
            double dx = p.getX() - e.getX();
            double dy = p.getY() - e.getY();
            double dz = p.getZ() - e.getZ();
            Double scObj = scale.getElem();
            double sc = scObj != null ? scObj : 1.0;
            double camZ = (m.get(2, 0) * dx + m.get(2, 1) * dy + m.get(2, 2) * dz) * sc;
            if (outCamZ != null) {
                outCamZ[0] = camZ;
            }
            if (camZ <= 0) {
                return null;
            }
            double camX = (m.get(0, 0) * dx + m.get(0, 1) * dy + m.get(0, 2) * dz) * sc;
            double camY = (m.get(1, 0) * dx + m.get(1, 1) * dy + m.get(1, 2) * dz) * sc;
            double invCamZ = 1.0 / camZ;
            int la = impl.la();
            int ha = impl.ha();
            double x = camX * invCamZ / Math.tan(getAngleX()) * la / 2.0;
            double y = -camY * invCamZ / Math.tan(getAngleY()) * ha / 2.0;
            return new Point(
                    (int) (x + (double) la / 2),
                    (int) (-y + (double) ha / 2));
        }
        if (outCamZ != null) {
            outCamZ[0] = -distanceCamera(p);
        }
        return coordinatesPoint2D(p, impl);
    }

    private Point3D calculerPointDansAxesIso(Point3D p) {
        return null;
    }

    public double distanceCamera(Point3D x3d) {
        if (x3d == null) {
            return Double.NEGATIVE_INFINITY;
        }
        if (type != PERSPECTIVE_ISOMETRIQUE && type != PERSPECTIVE_POINTDEFUITE) {
            throw new UnsupportedOperationException("Type de perspective non reconnu");
        }
        Point3D e = eye.getElem();
        Matrix33 m = matrice.getElem();
        double dx = x3d.getX() - e.getX();
        double dy = x3d.getY() - e.getY();
        double dz = x3d.getZ() - e.getZ();
        Double scObj = scale.getElem();
        double sc = scObj != null ? scObj : 1.0;
        return -(m.get(2, 0) * dx + m.get(2, 1) * dy + m.get(2, 2) * dz) * sc;
    }

    public double distanceCamera(double x, double y, double z) {
        return z-eye.getElem().getZ();
    }

    public StructureMatrix<Double> getScale() {
        return scale;
    }

    public void setScale(StructureMatrix<Double> scale) {
        this.scale = scale;
    }

    protected void setVerticale(Point3D vert2) {
        this.verticale.setElem(vert2);
    }

    public void angleXY(double axRad, double ayRad) {
        this.angleX.setElem(axRad);
        this.angleY.setElem(ayRad);
    }

}