/*
 * Copyright (c) 2026. Manuel Daniel Dahmen
 * Licensed under the Apache License, Version 2.0
 */

package one.empty3.library;

import one.empty3.library.core.nurbs.ThickSurface;
import one.empty3.library.objloader.E3Model;
import one.empty3.libs.Color;
import one.empty3.libs.Image;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ZBufferImplOptimizationTest {

    private static ZBufferImpl createZBuffer(int width, int height, Point3D eye, Point3D lookAt) {
        ZBufferImpl z = new ZBufferImpl(width, height);
        Scene scene = new Scene();
        Camera cam = new Camera(eye, lookAt, Point3D.Y);
        cam.angleXY(Math.PI / 3, Math.PI / 3);
        scene.cameraActive(cam);
        z.scene(scene);
        return z;
    }

    @Test
    public void testCameraProjectAndDepthMatchesLegacyMethods() {
        ZBufferImpl z = createZBuffer(200, 150, new Point3D(0.0, 0.0, -10.0), Point3D.O0);
        z.camera().calculerMatrice(z.camera().getVerticale());

        Point3D pFront = new Point3D(1.5, -0.5, 0.0);
        double[] camZ = new double[1];
        Point proj = z.camera().projectAndDepth(pFront, z, camZ);
        Point legacyProj = z.camera().coordinatesPoint2D(pFront, z);
        double legacyDist = z.camera().distanceCamera(pFront);

        assertNotNull(proj);
        assertNotNull(legacyProj);
        assertEquals(legacyProj.getX(), proj.getX(), 1e-9);
        assertEquals(legacyProj.getY(), proj.getY(), 1e-9);
        assertEquals(-legacyDist, camZ[0], 1e-9);

        Point3D pBehind = new Point3D(0.0, 0.0, -20.0);
        assertNull(z.camera().projectAndDepth(pBehind, z, camZ));
        assertTrue(camZ[0] < 0);
    }

    @Test
    public void testZBufferOcclusionAndRepresentableUpdate() {
        // Draw closer red quad FIRST, then farther blue quad SECOND (tests Early-Z rejection),
        // and also farther green quad FIRST, closer yellow quad SECOND (tests depth & representable overwrite).
        ZBufferImpl z = createZBuffer(120, 120, new Point3D(0.0, 0.0, -10.0), Point3D.O0);

        Polygon frontRed = new Polygon(new Point3D[]{
                new Point3D(-2.0, -2.0, -2.0),
                new Point3D(2.0, -2.0, -2.0),
                new Point3D(2.0, 2.0, -2.0),
                new Point3D(-2.0, 2.0, -2.0)
        }, new ColorTexture(0xFFFF0000));

        Polygon backBlue = new Polygon(new Point3D[]{
                new Point3D(-3.0, -3.0, 2.0),
                new Point3D(3.0, -3.0, 2.0),
                new Point3D(3.0, 3.0, 2.0),
                new Point3D(-3.0, 3.0, 2.0)
        }, new ColorTexture(0xFF0000FF));

        z.scene().add(frontRed);
        z.scene().add(backBlue);
        z.draw();

        Image img = z.image();
        assertEquals(120, img.getWidth());
        assertEquals(120, img.getHeight());

        int centerRgb = img.getRgb(60, 60);
        assertEquals(0xFFFF0000, centerRgb, "Closer red quad must occlude farther blue quad drawn second.");
        assertSame(frontRed, z.ime.getElementRepresentable(60, 60));

        // Frame 2 via idzpp(): reverse order -> farther green first, closer yellow second
        z.idzpp();
        Scene scene2 = new Scene();
        scene2.cameraActive(z.camera());
        z.scene(scene2);

        Polygon backGreen = new Polygon(new Point3D[]{
                new Point3D(-3.0, -3.0, 2.0),
                new Point3D(3.0, -3.0, 2.0),
                new Point3D(3.0, 3.0, 2.0),
                new Point3D(-3.0, 3.0, 2.0)
        }, new ColorTexture(0xFF00FF00));

        Polygon frontYellow = new Polygon(new Point3D[]{
                new Point3D(-2.0, -2.0, -2.0),
                new Point3D(2.0, -2.0, -2.0),
                new Point3D(2.0, 2.0, -2.0),
                new Point3D(-2.0, 2.0, -2.0)
        }, new ColorTexture(0xFFFFFF00));

        scene2.add(backGreen);
        scene2.add(frontYellow);
        z.draw();

        Image img2 = z.image();
        assertEquals(0xFFFFFF00, img2.getRgb(60, 60), "Closer yellow quad drawn second must overwrite farther green quad.");
        assertSame(frontYellow, z.ime.getElementRepresentable(60, 60),
                "Representable map must be updated to closer object when depth test passes.");
    }

    @Test
    public void testMultiFrameResetO1ClearsOldFramePixels() {
        ZBufferImpl z = createZBuffer(80, 80, new Point3D(0.0, 0.0, -10.0), Point3D.O0);
        TRI tri = new TRI(
                new Point3D(-2.0, -2.0, 0.0),
                new Point3D(2.0, -2.0, 0.0),
                new Point3D(0.0, 2.0, 0.0),
                new ColorTexture(0xFF00AAFF)
        );
        z.scene().add(tri);
        z.draw();

        Image frame1 = z.image3();
        assertEquals(0xFF00AAFF, frame1.getRgb(40, 40));
        assertSame(tri, z.ime.getElementRepresentable(40, 40));

        // Advance frame with next() without clearing arrays; old frame pixels must not appear
        z.next();
        assertNull(z.ime.getElementRepresentable(40, 40));
        assertNull(z.ime.getElementPoint(40, 40));

        Scene emptyScene = new Scene();
        emptyScene.cameraActive(z.camera());
        z.scene(emptyScene);
        z.draw();

        Image frame2 = z.image();
        assertEquals(0, frame2.getRgb(40, 40), "Unwritten pixel in frame 2 must not retain frame 1 color.");
    }

    @Test
    public void testSphereParametricGridAndLightingAndImageInvX() {
        ZBufferImpl z = createZBuffer(100, 100, new Point3D(0.0, 0.0, -8.0), Point3D.O0);
        Sphere sphere = new Sphere(Point3D.O0, 2.5);
        sphere.texture(new ColorTexture(0xFFCC4422));
        sphere.setIncrU(0.1);
        sphere.setIncrV(0.1);
        z.scene().add(sphere);
        z.draw();

        Image unlitImg = z.image();
        int unlitPixels = 0;
        for (int y = 0; y < unlitImg.getHeight(); y++) {
            for (int x = 0; x < unlitImg.getWidth(); x++) {
                if ((unlitImg.getRgb(x, y) & 0x00FFFFFF) != 0) {
                    unlitPixels++;
                }
            }
        }
        assertTrue(unlitPixels > 100, "Unlit sphere should render visible pixels, got: " + unlitPixels);

        z.next();
        z.scene().lumieres().add(new LumierePointSimple(new Color(0xFFFFFFFF), new Point3D(0.0, 0.0, 10.0), 1.0));
        z.draw();

        Image img = z.image();
        int nonZeroPixels = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if ((img.getRgb(x, y) & 0x00FFFFFF) != 0) {
                    nonZeroPixels++;
                }
            }
        }
        assertTrue(nonZeroPixels > 100, "Lit sphere should render visible pixels, got: " + nonZeroPixels);

        Image invX = z.imageInvX();
        assertEquals(img.getRgb(30, 50), invX.getRgb(100 - 30 - 1, 50));
    }

    @Test
    public void testFrustumClippingPartialAndBehindCamera() {
        ZBufferImpl z = createZBuffer(100, 100, new Point3D(0.0, 0.0, -10.0), Point3D.O0);

        // Quad extending across near/left/right boundaries (partial frustum intersection)
        Polygon wideQuad = new Polygon(new Point3D[]{
                new Point3D(-20.0, -2.0, -9.5),
                new Point3D(20.0, -2.0, 2.0),
                new Point3D(20.0, 2.0, 2.0),
                new Point3D(-20.0, 2.0, -9.5)
        }, new ColorTexture(0xFF11EE33));

        // Quad completely behind camera
        Polygon behindQuad = new Polygon(new Point3D[]{
                new Point3D(-2.0, -2.0, -20.0),
                new Point3D(2.0, -2.0, -20.0),
                new Point3D(2.0, 2.0, -20.0),
                new Point3D(-2.0, 2.0, -20.0)
        }, new ColorTexture(0xFFFF00FF));

        z.scene().add(wideQuad);
        z.scene().add(behindQuad);
        z.draw();

        Image img = z.image();
        int greenCount = 0;
        int magentaCount = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRgb(x, y);
                if (rgb == 0xFF11EE33) greenCount++;
                if (rgb == 0xFFFF00FF) magentaCount++;
            }
        }
        assertTrue(greenCount > 50, "Partially clipped quad should render inside frustum.");
        assertEquals(0, magentaCount, "Quad behind camera must be completely clipped.");
    }

    @Test
    public void testThickSurfaceAndE3ModelFaceWithUvAndResize() {
        ZBufferImpl z = createZBuffer(80, 80, new Point3D(0.0, 0.0, -10.0), Point3D.O0);
        ThickSurface thick = new ThickSurface() {
            @Override
            public Point3D calculerPoint3D(double u, double v) {
                return Point3D.of((u - 0.5) * 8.0, (v - 0.5) * 8.0, 0.0);
            }
        };
        thick.setStartU(0.2);
        thick.setEndU(0.8);
        thick.setStartV(0.3);
        thick.setEndV(0.7);
        thick.texture(new ColorTexture(0xFF336699));
        thick.setIncrU(0.2);
        thick.setIncrV(0.2);
        z.scene().add(thick);
        z.draw();

        Image img = z.image();
        assertEquals(0xFF336699, img.getRgb(40, 40));

        // Resize to same dimensions (reuses ime) then different dimensions
        ZBufferImpl.ImageMapElement firstIme = z.ime;
        z.resize(80, 80);
        assertSame(firstIme, z.ime);
        z.resize(64, 64);
        assertNotSame(firstIme, z.ime);
        assertEquals(64, z.la());
        assertEquals(64, z.ha());

        // Verify E3Model.FaceWithUv quad and triangle rendering
        String objData = """
                v -2.0 -2.0 0.0
                v  2.0 -2.0 0.0
                v  2.0  2.0 0.0
                v -2.0  2.0 0.0
                vt 0.0 0.0
                vt 1.0 0.0
                vt 1.0 1.0
                vt 0.0 1.0
                f 1/1 2/2 3/3 4/4
                """;
        E3Model model = new E3Model(new java.io.BufferedReader(new java.io.StringReader(objData)), false, "");
        model.texture(new ColorTexture(0xFFAA5500));
        for (Representable rep : model.getListRepresentable()) {
            rep.texture(new ColorTexture(0xFFAA5500));
        }
        Scene s2 = new Scene();
        s2.cameraActive(z.camera());
        s2.add(model);
        z.scene(s2);
        z.draw();

        assertEquals(0xFFAA5500, z.image().getRgb(32, 32));
        assertEquals(64, z.ime.getuMap().length);
    }

    @Test
    public void testLightingClassesAndMultiLightAveraging() {
        Point3D surfacePt = new Point3D(0.0, 0.0, 0.0);
        Point3D normal = new Point3D(0.0, 0.0, -1.0);
        int baseColor = 0xFF804020;

        LumierePointSimple simpleLit = new LumierePointSimple(new Color(0xFFFFFFFF), new Point3D(0.0, 0.0, 5.0), 1.0);
        assertEquals(baseColor, simpleLit.getCouleur(baseColor, surfacePt, normal));

        LumierePointSimple simpleDark = new LumierePointSimple(new Color(0xFFFFFFFF), new Point3D(0.0, 0.0, -5.0), 1.0);
        assertEquals(simpleDark.getBaseBlack(), simpleDark.getCouleur(baseColor, surfacePt, normal));

        LumierePonctuelle ponctuelle = new LumierePonctuelle(new Point3D(0.0, 0.0, 5.0), new Color(0xFFFFFFFF));
        int ponctCol = ponctuelle.getCouleur(baseColor, surfacePt, normal);
        assertEquals(0xFF000000, ponctCol & 0xFF000000);

        LumierePonctuellePeriodique periodique = new LumierePonctuellePeriodique(new Point3D(0.0, 0.0, 5.0), new Color(0xFF00FF00));
        int perCol = periodique.getCouleur(baseColor, surfacePt, normal);
        assertEquals(0xFF000000, perCol & 0xFF000000);

        Scene scene = new Scene();
        scene.lumieres().add(simpleLit);
        assertEquals(baseColor, scene.lumiereTotaleCouleur(baseColor, surfacePt, normal));

        scene.lumieres().add(simpleDark);
        int avgCol = scene.lumiereTotaleCouleur(baseColor, surfacePt, normal);
        int r = (avgCol >> 16) & 0xFF;
        int g = (avgCol >> 8) & 0xFF;
        int b = avgCol & 0xFF;
        assertEquals(0x40, r);
        assertEquals(0x20, g);
        assertEquals(0x10, b);
    }

    @Test
    public void testInstanceIsolationNearInfiniteAndGlobalLogger() {
        ZBufferImpl z1 = createZBuffer(40, 40, new Point3D(0.0, 0.0, -10.0), Point3D.O0);
        ZBufferImpl z2 = createZBuffer(40, 40, new Point3D(0.0, 0.0, -10.0), Point3D.O0);

        assertNull(java.util.logging.Logger.getGlobal().getFilter(),
                "ZBufferImpl must not install a global Logger filter blocking host logging.");

        z1.setNear(2.5);
        z1.setInfinite(500.0);

        assertEquals(2.5, z1.getNear(), 1e-9);
        assertEquals(500.0, z1.getInfinite(), 1e-9);
        assertEquals(0.0, z2.getNear(), 1e-9);
        assertEquals(ZBufferImpl.INFINITY_DEEP, z2.getInfinite());
        assertEquals(Double.NEGATIVE_INFINITY, ZBufferImpl.INFINITY_DEEP);
        assertEquals(0, z2.getColorAt(new Point(20, 20)),
                "Unrendered background pixel must remain transparent/empty even after z1.setInfinite(500.0).");
    }
}

