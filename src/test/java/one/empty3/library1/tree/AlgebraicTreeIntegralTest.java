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
 *  * Created by Manuel D Dahmen 2026
 *
 *
 */

package one.empty3.library1.tree;

import one.empty3.library.StructureMatrix;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

public class AlgebraicTreeIntegralTest {

    private static final double EPSILON = 1e-3;

    @Test
    public void testScalarDefiniteIntegralPolynomial() throws Exception {
        // \int_0^2 x^2 dx = [x^3 / 3]_0^2 = 8 / 3 \approx 2.6667
        AlgebraicTree tree = new AlgebraicTree("x ^ 2.0");
        tree.construct();
        double result = tree.integrate("x", 0.0, 2.0);
        assertEquals(8.0 / 3.0, result, EPSILON);
    }

    @Test
    public void testScalarDefiniteIntegralTrig() throws Exception {
        // \int_0^\pi \sin(x) dx = 2.0
        AlgebraicTree tree = new AlgebraicTree("sin(x)");
        tree.construct();
        double result = tree.integrate("x", 0.0, Math.PI);
        assertEquals(2.0, result, EPSILON);
    }

    @Test
    public void testVectorDefiniteIntegral() throws Exception {
        // \int_0^1 [t, t^2] dt = [0.5, 1/3]
        AlgebraicTree tree = new AlgebraicTree("t, t ^ 2.0");
        tree.construct();
        StructureMatrix<Double> result = tree.integrateVector("t", 0.0, 1.0);
        assertNotNull(result);
        assertEquals(1, result.getDim());
        assertEquals(0.5, result.getElem(0), EPSILON);
        assertEquals(1.0 / 3.0, result.getElem(1), EPSILON);
    }

    @Test
    public void testIterated2DIntegral() throws Exception {
        // \int_0^1 \int_0^1 (x + y) dx dy = 1.0
        AlgebraicTree tree = new AlgebraicTree("x + y");
        tree.construct();
        double result = tree.integrate2D("x", 0.0, 1.0, "y", 0.0, 1.0);
        assertEquals(1.0, result, EPSILON);
    }

    @Test
    public void testAntiderivative() throws Exception {
        AlgebraicTree tree = new AlgebraicTree("x ^ 2.0");
        tree.construct();
        AlgebraicTree anti = tree.antiderivative("x");
        assertNotNull(anti);
        anti.setParameter("x", 3.0);
        // Antiderivative of x^2 is (1/3) * x^3 (or similar expression)
        double val = anti.eval().getElem();
        assertEquals(9.0, val, EPSILON); // (3^3)/3 = 9.0
    }

    @Test
    public void testBuiltInConstantsEAndPi() throws Exception {
        AlgebraicTree eTree = new AlgebraicTree("e");
        eTree.construct();
        assertEquals(Math.E, eTree.eval().getElem(), 1e-12);

        AlgebraicTree bigETree = new AlgebraicTree("E");
        bigETree.construct();
        assertEquals(Math.E, bigETree.eval().getElem(), 1e-12);

        AlgebraicTree piTree = new AlgebraicTree("pi");
        piTree.construct();
        assertEquals(Math.PI, piTree.eval().getElem(), 1e-12);

        AlgebraicTree bigPiTree = new AlgebraicTree("PI");
        bigPiTree.construct();
        assertEquals(Math.PI, bigPiTree.eval().getElem(), 1e-12);

        AlgebraicTree piCallTree = new AlgebraicTree("PI()");
        piCallTree.construct();
        assertEquals(Math.PI, piCallTree.eval().getElem(), 1e-12);

        AlgebraicTree trigPiTree = new AlgebraicTree("sin(PI / 2.0) + cos(pi) + ln(e)");
        trigPiTree.construct();
        assertEquals(1.0 - 1.0 + 1.0, trigPiTree.eval().getElem(), 1e-12);
    }

    @Test
    public void testNegativeFactorAndPowerEvaluation() throws Exception {
        AlgebraicTree negProd = new AlgebraicTree("-x * x");
        negProd.construct();
        negProd.setParameter("x", 3.0);
        assertEquals(-9.0, negProd.eval().getElem(), 1e-12);

        AlgebraicTree expNegSq = new AlgebraicTree("exp(-x * x)");
        expNegSq.construct();
        expNegSq.setParameter("x", 2.0);
        assertEquals(Math.exp(-4.0), expNegSq.eval().getElem(), 1e-12);
        expNegSq.setParameter("x", -10000.0);
        assertEquals(0.0, expNegSq.eval().getElem(), 1e-12);

        AlgebraicTree powNegExp = new AlgebraicTree("e^(-a*a)");
        powNegExp.construct();
        powNegExp.setParameter("a", 2.0);
        assertEquals(Math.exp(-4.0), powNegExp.eval().getElem(), 1e-12);

        AlgebraicTree negPow = new AlgebraicTree("-x^2");
        negPow.construct();
        negPow.setParameter("x", 3.0);
        assertEquals(-9.0, negPow.eval().getElem(), 1e-12);

        AlgebraicTree parenNegPow = new AlgebraicTree("(-x)^2");
        parenNegPow.construct();
        parenNegPow.setParameter("x", 3.0);
        assertEquals(9.0, parenNegPow.eval().getElem(), 1e-12);

        AlgebraicTree invPow = new AlgebraicTree("x^-2");
        invPow.construct();
        invPow.setParameter("x", 2.0);
        assertEquals(0.25, invPow.eval().getElem(), 1e-12);
    }

    @Test
    public void testGaussianIntegralExpWideDomain() throws Exception {
        AlgebraicTree tree = new AlgebraicTree("integral(exp(-x*x), x, -10000, 10000)");
        tree.construct();
        double result = tree.eval().getElem();
        assertEquals(Math.sqrt(Math.PI), result, 1e-5);
    }

    @Test
    public void testGaussianIntegralEConstantWideDomain() throws Exception {
        AlgebraicTree tree = new AlgebraicTree("integral(e^(-a*a), a, -10000, 10000)");
        tree.construct();
        double result = tree.eval().getElem();
        assertEquals(Math.sqrt(Math.PI), result, 1e-5);
    }

    @Test
    public void testBothIntegralArgumentOrders() throws Exception {
        AlgebraicTree exprFirst = new AlgebraicTree("integral(x ^ 2.0, x, 0.0, 2.0)");
        exprFirst.construct();
        assertEquals(8.0 / 3.0, exprFirst.eval().getElem(), EPSILON);

        AlgebraicTree varFirst = new AlgebraicTree("integral(x, x ^ 2.0, 0.0, 2.0)");
        varFirst.construct();
        assertEquals(8.0 / 3.0, varFirst.eval().getElem(), EPSILON);
    }
}
