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


import one.empty3.libs.Image;

import one.empty3.libs.*;

/*__
 * Meta Description missing
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class LumierePonctuelle extends Lumiere {

    protected double minThreshold = 0.0;
    double maxThreshold = 1.0;

    private StructureMatrix<ITexture> couleurLumiere = new StructureMatrix<>(0, ITexture.class);
    protected StructureMatrix<Point3D> position = new StructureMatrix<>(0, Point3D.class);
    private double r0 = 100.0;
    private StructureMatrix<Boolean> directional = new StructureMatrix<>(0, Boolean.class);

    public LumierePonctuelle() {
        position.setElem(Point3D.O0);
        this.couleurLumiere.setElem(new ColorTexture(new Color(Color.newCol(1f,1f,0f).getRGB())));
        directional.setElem(Boolean.FALSE);
    }

    public LumierePonctuelle(Point3D pos, Color couleurLumiere) {
        this.position.setElem(pos);
        this.couleurLumiere.setElem(new ColorTexture(couleurLumiere));
        this.Ls = couleurLumiere;
        directional.setElem(Boolean.FALSE);

    }

    @Override
    public int getCouleur(int base, Point3D p, Point3D n) {
        if (n == null || p == null)
            return base;
        Point3D pos = position.getElem();
        if (pos == null)
            return base;

        double lx = p.getX() - pos.getX();
        double ly = p.getY() - pos.getY();
        double lz = p.getZ() - pos.getZ();
        double lNorm = Math.sqrt(lx * lx + ly * ly + lz * lz);

        double nx = n.getX();
        double ny = n.getY();
        double nz = n.getZ();
        double nNorm = Math.sqrt(nx * nx + ny * ny + nz * nz);

        double dot = (lNorm > 0.0 && nNorm > 0.0)
                ? (lx * nx + ly * ny + lz * nz) / (lNorm * nNorm)
                : 0.0;
        double angle = Math.cos(dot);
        double oneMinusAngle = 1.0 - angle;

        double cR = ((base >> 16) & 0xFF) / 255.0;
        double cG = ((base >> 8) & 0xFF) / 255.0;
        double cB = (base & 0xFF) / 255.0;

        double lsR = Ls.getRed() / 255.0f;
        double lsG = Ls.getGreen() / 255.0f;
        double lsB = Ls.getBlue() / 255.0f;

        double rRes = computeChannel(oneMinusAngle, angle, cR, lsR);
        double gRes = computeChannel(oneMinusAngle, angle, cG, lsG);
        double bRes = computeChannel(oneMinusAngle, angle, cB, lsB);

        int ir = Math.max(0, Math.min(255, (int) (rRes * 255.0)));
        int ig = Math.max(0, Math.min(255, (int) (gRes * 255.0)));
        int ib = Math.max(0, Math.min(255, (int) (bRes * 255.0)));
        return 0xFF000000 | (ir << 16) | (ig << 8) | ib;
    }

    private double computeChannel(double oneMinusAngle, double angle, double objC, double lsC) {
        double x = oneMinusAngle * objC + angle * lsC;
        double res = Math.exp(-x * x * 2.0);
        if (res < minThreshold) {
            res = objC;
        }
        if (res > maxThreshold) {
            res = lsC;
        }
        return res;
    }

    public void intensite(int r0) {
        this.r0 = r0;
    }

    public StructureMatrix<Boolean> getDirectional() {
        return directional;
    }

    public void setDirectional(StructureMatrix<Boolean> directional) {
        this.directional = directional;
    }

    public void setR0(double r0) {
        this.r0 = r0;
    }

    float minmaxc(double c) {
        return (float) Math.max(1.0, Math.min(0.0, c));
    }


    public StructureMatrix<Point3D> getPosition() {
        return position;
    }

    public void setPosition(StructureMatrix<Point3D> position) {
        this.position = position;
    }

    public StructureMatrix<ITexture> getColor() {
        return couleurLumiere;
    }

    public void setColor(StructureMatrix<ITexture> couleurLumiere) {
        this.couleurLumiere = couleurLumiere;
    }

    @Override
    public StructureMatrix getDeclaredProperty(String name) {
        if ("directinal".equals(name)) {
            return super.getDeclaredProperty("directional");
        }
        return super.getDeclaredProperty(name);
    }

    @Override
    public void declareProperties() {
        super.declareProperties();
        getDeclaredDataStructure().put("position/Position de la provenace lumineuse", position);
        getDeclaredDataStructure().put("color/Couleur de la lumière", couleurLumiere);
        getDeclaredDataStructure().put("directional/isDirectional rayons parallèle et sphèrique", directional);
    }
}
