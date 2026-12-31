/*
 * Copyright (c) 2026. Manuel Daniel Dahmen
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 */
package one.empty3.feature;

import one.empty3.feature.model.Distance;
import one.empty3.feature.model.GMatrix;
import one.empty3.feature.model.GradientFilter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Phase3FeatureMatrixTest {

    @Test
    void matrixMNormalizedGetSetPlusTransposeTraceAndDotWork() {
        M a = new M(2, 2);
        a.setComponent(0, 0, 0, 0.2);
        a.setComponent(1, 0, 0, 0.4);
        a.setComponent(0, 1, 0, 0.6);
        a.setComponent(1, 1, 0, 0.8);
        a.setComponent(0, 0, 1, 0.5);

        a.setCompNo(0);
        assertEquals(0.2, a.get(0, 0), 0.01);
        assertEquals(0.8, a.get(1, 1), 0.01);
        assertEquals(1.0, a.trace(), 0.02);
        assertEquals(1.0, a.diagonalSum(), 0.02);

        a.setCompNo(1);
        assertEquals(0.5, a.get(0, 0), 0.01);

        M transposed = a.tild();
        assertEquals(0.4, transposed.getComponent(0, 1, 0), 0.01);
        assertEquals(0.6, transposed.getComponent(1, 0, 0), 0.01);
        assertEquals(0.5, transposed.getComponent(0, 0, 1), 0.01);

        M b = new M(2, 2);
        b.setComponent(0, 0, 0, 0.3);
        M sum = a.plus(b);
        assertEquals(0.5, sum.getComponent(0, 0, 0), 0.02);
        assertEquals(0.2, a.getComponent(0, 0, 0), 0.01);

        M prod = a.dot(b);
        assertEquals(0.06, prod.getComponent(0, 0, 0), 0.02);

        assertThrows(MatrixFormatException.class, () -> a.dot(new M(2, 3)));
    }

    @Test
    void gMatrixOperationsWorkWithoutRecursionOrZeroLoopBugs() {
        GMatrix a = new GMatrix(3, 2);
        a.setComponent(0, 0, 0, 1.0);
        a.setComponent(1, 0, 0, 2.0);
        a.setComponent(2, 0, 0, 3.0);
        a.setComponent(0, 1, 0, 4.0);
        a.setComponent(1, 1, 0, 5.0);
        a.setComponent(2, 1, 0, 6.0);
        a.setComponent(0, 0, 2, 7.0);

        GMatrix at = a.tild();
        assertEquals(2, at.getCompCount() - 1); // sanity
        assertEquals(2.0, at.getComponent(0, 1, 0), 1e-9);
        assertEquals(4.0, at.getComponent(1, 0, 0), 1e-9);
        assertEquals(7.0, at.getComponent(0, 0, 2), 1e-9);

        GMatrix prod = a.dot(at);
        assertEquals(14.0, prod.getComponent(0, 0, 0), 1e-9);
        assertEquals(32.0, prod.getComponent(1, 0, 0), 1e-9);
        assertEquals(77.0, prod.getComponent(1, 1, 0), 1e-9);
        assertEquals(91.0, prod.trace(), 1e-9);
    }

    @Test
    void m3NegativeColumnInDoesNotThrowOutOfBounds() {
        M3 m3 = new M3(2, 2, 2, 2);
        assertDoesNotThrow(() -> m3.set(0, 0, -1, 0, 1.0));
        assertDoesNotThrow(() -> m3.set(0, 0, 1, 1, 0.75));
        assertEquals(0.75, m3.get(0, 0, 1, 1), 1e-9);
    }

    @Test
    void libraryClassesThrowExceptionsInsteadOfExitingJvm() {
        assertThrows(IllegalArgumentException.class,
                () -> Distance.eucledianDistance(new double[]{1, 2}, new double[]{1, 2, 3, 4, 5}));
        assertThrows(IllegalArgumentException.class,
                () -> one.empty3.feature.model.kmeans.Distance.eucledianDistance(
                        new double[]{1, 2, 3, 4, 5}, new double[]{1}));

        GradientFilter gf = new GradientFilter(4, 4);
        M3 src = new M3(4, 4, 2, 2);
        M3 dst = new M3(4, 4, 2, 2);
        assertThrows(IllegalArgumentException.class, () -> gf.element(src, dst, 1, 1, 3, 0));
    }
}
