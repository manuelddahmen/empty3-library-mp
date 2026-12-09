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
 * @author Atelier
 */
public class LumierePointSimple extends LumierePoint {
    public static final Lumiere PARDEFAUT = new LumierePointSimple(new Color(Color.newCol(1f,1f,1f)),
            Point3D.O0, 2.0);
    float[] f = new float[3];
    private Color couleur;
    private Point3D point;
    private double intensite = 1.0;
    private float[] comp = new float[3];
    private int baseBlack = Color.newCol(0f,0f,0f).getRGB();

    public LumierePointSimple(Color c, Point3D pl, double intensite) {
        this.couleur = c;
        this.point = pl;
        this.intensite = intensite;
        couleur.getColorComponents(comp);
    }

    @Override
    public int getCouleur(int base, Point3D p, Point3D n) {
        if (p == null || n == null || point == null) {
            return base;
        }
        double nx = n.getX();
        double ny = n.getY();
        double nz = n.getZ();
        double dx = p.getX() - point.getX();
        double dy = p.getY() - point.getY();
        double dz = p.getZ() - point.getZ();
        double nLenSq = nx * nx + ny * ny + nz * nz;
        double dLenSq = dx * dx + dy * dy + dz * dz;
        if (nLenSq == 0.0 || dLenSq == 0.0) {
            return base;
        }
        double angle = (nx * dx + ny * dy + nz * dz) * intensite;
        return angle < 0.0 ? baseBlack : base;
    }

    public int getCouleur(Point3D p) {
        return getCouleur(p.texture.getColorAt(0.5, 0.5), p, p.getNormale());
    }

    private int mult(float d, int base1) {
        new Color(base1).getColorComponents(f);
        for (int i = 0; i < 3; i++) {
            f[i] = (float) (f[i] * comp[i] * intensite);
            if (f[i] > 1f) {
                f[i] = 1f;
            }
            if (f[i] < 0f) {
                f[i] = 0f;
            }
        }
        return new Color(Lumiere.getInt(f[0], f[1], f[2])).getRGB();
    }

    public float[] getF() {
        return f;
    }

    public void setF(float[] f) {
        this.f = f;
    }

    public Color getCouleur() {
        return couleur;
    }

    public void setCouleur(Color couleur) {
        this.couleur = couleur;
    }

    public Point3D getPoint() {
        return point;
    }

    public void setPoint(Point3D point) {
        this.point = point;
    }

    public double getIntensite() {
        return intensite;
    }

    public void setIntensite(double intensite) {
        this.intensite = intensite;
    }

    public float[] getComp() {
        return comp;
    }

    public void setComp(float[] comp) {
        this.comp = comp;
    }

    public int getBaseBlack() {
        return baseBlack;
    }

    public void setBaseBlack(int baseBlack) {
        this.baseBlack = baseBlack;
    }
}
