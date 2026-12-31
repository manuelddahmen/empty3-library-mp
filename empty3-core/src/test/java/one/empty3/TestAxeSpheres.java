/*
 *
 *  * Copyright (c) 2024. Manuel Daniel Dahmen
 *  *
 *  *
 *  *    Copyright 2024 Manuel Daniel Dahmen
 *  *
 *  *    Licensed under the Apache License, Version 2.0 (the "License");
 *  *    you may not use this file except in compliance with the License.
 *  *    You may obtain a copy of the License at
 *  *
 *  *        http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  *    Unless required by applicable law or agreed to in writing, software
 *  *    distributed under the License is distributed on an "AS IS" BASIS,
 *  *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  *    See the License for the specific language governing permissions and
 *  *    limitations under the License.
 *
 *
 */

package one.empty3;

import one.empty3.library.P;
import one.empty3.library.Point3D;
import one.empty3.library.core.move.Trajectoires;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestAxeSpheres {

    @Test
    public void testSphereTrajectoire() {
        Point3D refDir = new Point3D(0.3, 0.7, -0.4).norme1();
        for (int i = 0; i < 10; i++) {
            double r = (i + 1) * 10.0;
            double actualNorm = Trajectoires.sphere(Point3D.O0,
                    refDir, Point3D.X,
                    i * 0.13, (i - 5) * 0.09, r
            ).norme();
            assertEquals(r, actualNorm, 1e-6);

            Point3D eqZero = Trajectoires.sphere(Point3D.X, Point3D.Z, Point3D.X, 0.0, 0.0, r);
            assertEquals(1.0, eqZero.getX(), 1e-6);
            assertEquals(0.0, eqZero.getY(), 1e-6);
            assertEquals(r, eqZero.getZ(), 1e-6);

            Point3D eqPi = Trajectoires.sphere(Point3D.X, Point3D.Z, Point3D.X, 1.0, 0.0, r);
            assertEquals(1.0, eqPi.getX(), 1e-6);
            assertEquals(0.0, eqPi.getY(), 1e-6);
            assertEquals(-r, eqPi.getZ(), 1e-6);

            Point3D northPole = Trajectoires.sphere(Point3D.Y, Point3D.Z, Point3D.X, 0.0, 0.5, r);
            assertEquals(r, northPole.getX(), 1e-6);
            assertEquals(1.0, northPole.getY(), 1e-6);
            assertEquals(0.0, northPole.getZ(), 1e-6);

            Point3D southPole = Trajectoires.sphere(Point3D.Y, Point3D.Z, Point3D.X, 0.0, -0.5, r);
            assertEquals(-r, southPole.getX(), 1e-6);
            assertEquals(1.0, southPole.getY(), 1e-6);
            assertEquals(0.0, southPole.getZ(), 1e-6);
        }
    }
}
