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
public final class LumierePonctuellePeriodique extends Lumiere {

    private Color couleurLumiere = new Color(one.empty3.libs.Color.newCol(1.0f, 0.0f, 0f));
    private Point3D position;
    private double k = 1;
    private double r0 = 11;

    public LumierePonctuellePeriodique(Point3D pos, Color couleurLumiere) {
        this.position = pos;
        this.couleurLumiere = couleurLumiere;
    }

    @Override
    public int getCouleur(int base, Point3D p, Point3D n) {
        if (p == null || n == null || position == null) {
            return base;
        }
        double nx = n.getX();
        double ny = n.getY();
        double nz = n.getZ();
        double dx = position.getX() - p.getX();
        double dy = position.getY() - p.getY();
        double dz = position.getZ() - p.getZ();
        double nNorm = Math.sqrt(nx * nx + ny * ny + nz * nz);
        double dNorm = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double dot = (nNorm > 0.0 && dNorm > 0.0)
                ? (nx * dx + ny * dy + nz * dz) / (nNorm * dNorm)
                : 0.0;
        double r = (dot + 1.0) * 0.5;
        double invR = 1.0 - r;

        double cR = ((base >> 16) & 0xFF) / 256.0;
        double cG = ((base >> 8) & 0xFF) / 256.0;
        double cB = (base & 0xFF) / 256.0;

        double lR = couleurLumiere.getRed() / 256.0;
        double lG = couleurLumiere.getGreen() / 256.0;
        double lB = couleurLumiere.getBlue() / 256.0;

        return Lumiere.getIntFromFloats(
                (float) (cR * r + lR * invR),
                (float) (cG * r + lG * invR),
                (float) (cB * r + lB * invR)
        );
    }

    public void r0(int r0) {
        this.r0 = r0;
    }

}
