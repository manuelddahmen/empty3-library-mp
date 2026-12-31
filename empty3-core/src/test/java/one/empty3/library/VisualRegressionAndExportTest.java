/*
 * Copyright (c) 2026. Manuel Daniel Dahmen
 * Licensed under the Apache License, Version 2.0
 */

package one.empty3.library;

import one.empty3.library.core.export.ObjExport;
import one.empty3.library.core.export.STLExport;
import one.empty3.libs.Image;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class VisualRegressionAndExportTest {

    @Test
    public void testSphereExportObj(@TempDir Path tempDir) throws IOException {
        Scene scene = new Scene();
        Sphere sphere = new Sphere(Point3D.O0, 2.0);
        sphere.texture(new ColorTexture(0xFF0000));
        scene.add(sphere);

        File tempFile = tempDir.resolve("sphere_test.obj").toFile();
        ObjExport.save(tempFile, scene, true);

        assertTrue(tempFile.exists(), "OBJ file should be successfully created.");
        String content = Files.readString(tempFile.toPath());
        assertFalse(content.isEmpty(), "OBJ file should contain exported 3D data.");
        assertTrue(content.contains("v "), "OBJ export should contain vertex definitions.");
    }

    @Test
    public void testSceneExportStl(@TempDir Path tempDir) throws IOException {
        Scene scene = new Scene();
        scene.description = "GoldenTest";
        Polygon quad = new Polygon(new Point3D[]{
                new Point3D(-1.0, -1.0, 0.0),
                new Point3D(1.0, -1.0, 0.0),
                new Point3D(1.0, 1.0, 0.0),
                new Point3D(-1.0, 1.0, 0.0)
        }, new ColorTexture(0xFF00FF00));
        scene.add(quad);

        File stlFile = tempDir.resolve("quad_test.stl").toFile();
        STLExport.save(stlFile, scene, true);

        assertTrue(stlFile.exists(), "STL file should exist.");
        String stl = Files.readString(stlFile.toPath());
        assertTrue(stl.contains("solid Emptycanvas_GoldenTest"));
        assertTrue(stl.contains("facet normal"));
        assertTrue(stl.contains("vertex "));
        assertTrue(stl.contains("endsolid"));
    }

    @Test
    public void testGoldenSceneRenderPixelDeterminism() {
        Image first = renderGoldenScene();
        Image second = renderGoldenScene();

        assertEquals(120, first.getWidth());
        assertEquals(120, first.getHeight());

        int bgColor = first.getRgb(2, 2);
        int centerColor = first.getRgb(60, 60);
        assertEquals(0xFFFF0000, centerColor, "Center pixel must render the front red quad.");
        assertNotEquals(centerColor, bgColor, "Corner background must differ from the centered quad.");

        int nonBgPixels = 0;
        for (int x = 0; x < 120; x++) {
            for (int y = 0; y < 120; y++) {
                int rgb1 = first.getRgb(x, y);
                int rgb2 = second.getRgb(x, y);
                assertEquals(rgb1, rgb2, "Deterministic scene render must match pixel (" + x + "," + y + ")");
                if (rgb1 != bgColor) {
                    nonBgPixels++;
                }
            }
        }
        assertTrue(nonBgPixels > 100, "Rendered scene should rasterize a substantial foreground region, got " + nonBgPixels);
    }

    private static Image renderGoldenScene() {
        ZBufferImpl z = new ZBufferImpl(120, 120);
        Scene scene = new Scene();
        Camera cam = new Camera(new Point3D(0.0, 0.0, -10.0), Point3D.O0, Point3D.Y);
        cam.angleXY(Math.PI / 3, Math.PI / 3);
        scene.cameraActive(cam);
        Polygon quad = new Polygon(new Point3D[]{
                new Point3D(-2.0, -2.0, 0.0),
                new Point3D(2.0, -2.0, 0.0),
                new Point3D(2.0, 2.0, 0.0),
                new Point3D(-2.0, 2.0, 0.0)
        }, new ColorTexture(0xFFFF0000));
        scene.add(quad);
        z.scene(scene);
        z.draw();
        return z.image();
    }
}
