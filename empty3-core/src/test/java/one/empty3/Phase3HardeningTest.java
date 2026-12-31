/*
 * Copyright (c) 2026. Manuel Daniel Dahmen
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 */
package one.empty3;

import one.empty3.library.ColorTexture;
import one.empty3.library.ITexture;
import one.empty3.library.ImageTexture;
import one.empty3.library.Matrix33;
import one.empty3.library.Point2D;
import one.empty3.library.Point3D;
import one.empty3.library.Representable;
import one.empty3.library.Scene;
import one.empty3.library.Sphere;
import one.empty3.library.ZBufferFactory;
import one.empty3.library.ZBufferImpl;
import one.empty3.library.core.script.Loader;
import one.empty3.library.core.script.ModeleIO;
import one.empty3.library.objloader.E3Model;
import one.empty3.library.objloader.ModelLoaderOBJ;
import one.empty3.library1.tree.StringAnalyzer2;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class Phase3HardeningTest {

    @Test
    void point3DEqualsIsSymmetricAndRejectsNaN() {
        Point3D p1 = new Point3D(1.0, 2.0, 3.0);
        Point3D p2 = new Point3D(1.0 + 1e-6, 2.0, 3.0);
        assertFalse(p1.equals(p2));
        assertFalse(p2.equals(p1));

        Point3D close = new Point3D(1.0 - 1e-12, 2.0 + 1e-12, 3.0);
        assertTrue(p1.equals(close));
        assertTrue(close.equals(p1));

        Point3D nanPoint = new Point3D(Double.NaN, 2.0, 3.0);
        assertFalse(p1.equals(nanPoint));
        assertFalse(nanPoint.equals(p1));
        assertFalse(nanPoint.equals(new Point3D(Double.NaN, 2.0, 3.0)));
    }

    @Test
    void matrix33ConstructorsValidateAndPreserveInput() {
        assertThrows(IllegalArgumentException.class, () -> new Matrix33((Point3D[]) null));
        assertThrows(IllegalArgumentException.class, () -> new Matrix33(new Point3D[]{Point3D.X, Point3D.Y}));

        Point3D[] basis = new Point3D[]{
                new Point3D(1.0, 0.0, 0.0),
                null,
                new Point3D(0.0, 0.0, 2.0)
        };
        Matrix33 mat = new Matrix33(basis);
        assertNull(basis[1], "Input array must not be mutated");
        assertEquals(2.0, mat.get(2, 2), 1e-9);
        assertEquals(new Point3D(0.0, 0.0, 2.0), mat.mult(Point3D.Z));

        Matrix33 rect = new Matrix33(4, 2);
        assertEquals(8, rect.getD().getData1d().size());
        assertEquals(0.0, rect.get(1, 1), 1e-9);
    }

    @Test
    void representableDefaultsAndLazyVectorsWork() {
        Representable r = new Representable();
        assertEquals(Point3D.X, r.getVectX());
        assertEquals(Point3D.Y, r.getVectY());
        assertEquals(Point3D.Z, r.getVectZ());
        assertEquals(Point3D.O0, r.getOrig());

        Scene scene = new Scene();
        ZBufferImpl zb = ZBufferFactory.instance(16, 16);
        assertDoesNotThrow(() -> Representable.setPaintingActForClass(zb, scene, null));

        Point3D p = new Point3D(1.0, 2.0, 3.0);
        p.declareProperties();
        StringBuilder xml = new StringBuilder();
        assertDoesNotThrow(() -> p.xmlRepresentation(null, xml, p));
        assertTrue(xml.toString().contains("Point3D"));
    }

    @Test
    void textureRotation180AndMissingImageTextureDoNotThrow() {
        ITexture tex = new ColorTexture(0xFF0000);
        tex.setColorMask(ITexture.COLOR_ROT_180);
        Point2D rotated = tex.getCoord(0.25, 0.4);
        assertEquals(0.75, rotated.x, 1e-9);
        assertEquals(0.6, rotated.y, 1e-9);

        assertDoesNotThrow(() -> new ImageTexture((File) null));
        assertDoesNotThrow(() -> new ImageTexture(new File("nonexistent-image-file-12345.png")));
    }

    @Test
    void modelLoaderObjLoadsE3ModelWithoutJoglAtRuntime(@TempDir Path tempDir) throws IOException {
        Path objFile = tempDir.resolve("triangle.obj");
        Files.writeString(objFile, """
                v 0.0 0.0 0.0
                v 1.0 0.0 0.0
                v 0.0 1.0 0.0
                f 1 2 3
                """);
        E3Model model = ModelLoaderOBJ.LoadModelE3(objFile.toString(), "");
        assertNotNull(model);
        assertFalse(model.getListRepresentable().isEmpty());
    }

    @Test
    void binaryDeserializationFilterAllowsSceneAndRejectsUntrustedTypes(@TempDir Path tempDir) throws IOException {
        ObjectInputFilter filter = Loader.createSceneInputFilter();
        assertNotNull(filter);

        Scene scene = new Scene();
        scene.setDescription("filtered-scene");
        Point3D pt = new Point3D(1.0, 2.0, 3.0);
        pt.texture(null);
        scene.add(pt);
        File binFile = tempDir.resolve("scene.bin").toFile();
        assertTrue(ModeleIO.sauvergarder(scene, binFile));

        Scene loaded = new ModeleIO().charger(null, binFile);
        assertNotNull(loaded);
        assertEquals("filtered-scene", loaded.description);
        assertEquals(1, loaded.getObjets().getData1d().size());

        File evilBin = tempDir.resolve("evil.bin").toFile();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(evilBin))) {
            oos.writeObject(new java.util.PropertyPermission("*", "read"));
        }
        assertThrows(RuntimeException.class, () -> new ModeleIO().charger(null, evilBin));
    }

    @Test
    void stringAnalyzer2ParseDoesNotSpawnExitThread() {
        int before = Thread.activeCount();
        StringAnalyzer2 analyzer = new StringAnalyzer2() {
            {
                definitions.put(0, new Token() {
                    @Override
                    public int parse(String input, int position) {
                        setSuccessful(true);
                        return input.length();
                    }
                });
            }
        };
        assertEquals("package".length(), analyzer.parse("package"));
        assertTrue(Thread.activeCount() <= before);
    }
}
