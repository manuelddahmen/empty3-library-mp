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
 *  *
 *
 */

package one.empty3.feature;

import one.empty3.library.ColorTexture;
import one.empty3.library.LineSegment;
import one.empty3.library.Lumiere;
import one.empty3.library.Point;
import one.empty3.library.Point3D;
import one.empty3.library.Polygon;
import one.empty3.library.StructureMatrix;
import one.empty3.library.core.nurbs.ParametricCurve;
import one.empty3.libs.Image;

import java.awt.Canvas;
import java.util.Arrays;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 2D polygon rasterization helpers onto {@link PixM} and AWT {@link Canvas} / {@link Image}.
 * Extracted from {@link Polygon} to keep core 3D geometry independent of {@code one.empty3.feature} and AWT UI components.
 */
public final class PolygonRasterizer {
    private static final Logger LOGGER = Logger.getLogger(PolygonRasterizer.class.getName());

    private PolygonRasterizer() {
    }

    private static Point3D getPosition(Point3D p, double scale, Point position) {
        return new Point3D(p.get(0) * scale + position.x, p.get(1) * scale + position.y, 0.0);
    }

    public static boolean leftToRightScanPixM(PixM pixM, int x, int y, boolean[] columnLeft, boolean[] columnRight) {
        boolean foundLeft = columnLeft[y];
        boolean foundRight = columnRight[y];
        if (x >= 0 && x < pixM.getColumns()) {
            for (int i = 0; i < x && !foundLeft; i++) {
                if (!pixM.getP(i, y).equals(Point3D.O0)) {
                    foundLeft = true;
                }
            }
            for (int i = x; i < pixM.getColumns() && !foundRight; i++) {
                if (!pixM.getP(i, y).equals(Point3D.O0)) {
                    foundRight = true;
                }
            }
        }
        columnLeft[y] = foundLeft;
        columnRight[y] = foundRight;
        return !(foundLeft && !foundRight) || (foundLeft && foundRight) && !(!foundLeft && !foundRight);
    }

    public static boolean leftToRightScanPixM(PixM pixM, int x, int y, boolean isDrawingOnImage) {
        boolean foundLeft = false;
        boolean foundRight = false;
        if (x >= 0 && x < pixM.getColumns()) {
            for (int i = 0; i < x && !foundLeft; i++) {
                if (!pixM.getP(i, y).equals(Point3D.O0)) {
                    foundLeft = true;
                }
            }
            for (int i = x; i < pixM.getColumns() && !foundRight; i++) {
                if (!pixM.getP(i, y).equals(Point3D.O0)) {
                    foundRight = true;
                }
            }
        }
        return !(foundLeft && !foundRight) || (foundLeft && foundRight) && !(!foundLeft && !foundRight);
    }

    public static PixM fillPolygon2D(Polygon polygon, Polygon faceSurface, Canvas canvas, Image bitmap, int transparent, double prof, Point position, double scale) {
        boolean isDrawingOnImage = true;
        int pixels = 0;

        int fillColorPolygon = (int) UUID.randomUUID().timestamp();
        double[] fillColorArrayPolygon = Lumiere.getDoubles(fillColorPolygon);

        int colorTemp = polygon.texture().getColorAt(0.5, 0.5);

        StructureMatrix<Point3D> boundRect2d = polygon.getBoundRect2d();

        if (!isDrawingOnImage) {
            boundRect2d.setElem(getPosition(boundRect2d.getElem(0), scale, position), 0);
            boundRect2d.setElem(getPosition(boundRect2d.getElem(1), scale, position), 1);
        }
        double left = (boundRect2d.getElem(0).get(0) - 1);
        double top = (boundRect2d.getElem(0).get(1) - 1);
        double right = (boundRect2d.getElem(1).get(0) + 1);
        double bottom = (boundRect2d.getElem(1).get(1) + 1);
        double widthBox = right - left;
        double heightBox = bottom - top;

        if (!(widthBox > 0 && heightBox > 0)) {
            return null;
        }

        PixM pixM = new PixM((int) widthBox, (int) heightBox);

        int count = 0;
        int[] currentColor = new int[(int) (heightBox + 1)];
        Arrays.fill(currentColor, transparent);

        int size = polygon.getPoints().getData1d().size();
        for (int i = 0; i < size; i++) {
            Point3D p1;
            Point3D p2;

            if (!isDrawingOnImage) {
                p1 = getPosition(polygon.getPoints().getData1d().get((i + size) % size), scale, position);
                p2 = getPosition(polygon.getPoints().getData1d().get((i + 1 + size) % size), scale, position);
            } else {
                p1 = polygon.getPoints().getData1d().get((i + size) % size);
                p2 = polygon.getPoints().getData1d().get((i + 1 + size) % size);
            }

            ParametricCurve curve = new LineSegment(
                    new Point3D(p1.get(0) - left, p1.get(1) - top, 0.0),
                    new Point3D(p2.get(0) - left, p2.get(1) - top, 0.0));
            curve.texture(new ColorTexture(colorTemp));
            curve.setIncrU(0.1);
            pixM.plotCurve(curve, new ColorTexture(colorTemp));
        }

        LOGGER.log(Level.INFO, "fillPolygon2D: ({0}, {1})", new Object[]{right - left, bottom - top});

        for (double i = left; i < right; i++) {
            for (double j = top; j < bottom; j++) {
                int xMap = (int) (i - left);
                int yMap = (int) (j - top);

                double[] color = pixM.getValues(xMap, yMap);
                double[] colorP1 = pixM.getValues(xMap + 1, yMap);

                int imageColor = Lumiere.getInt(color);
                int imageColorP1 = Lumiere.getInt(colorP1);

                if (yMap >= currentColor.length) {
                    continue;
                }

                if (imageColor == colorTemp && currentColor[yMap] == colorTemp && imageColorP1 != colorTemp) {
                    currentColor[yMap] = transparent;
                } else if (imageColor == colorTemp && currentColor[yMap] == transparent && imageColorP1 != colorTemp) {
                    currentColor[yMap] = colorTemp;
                } else if (currentColor[yMap] == colorTemp && leftToRightScanPixM(pixM, xMap, yMap, isDrawingOnImage)) {
                    if (!isDrawingOnImage && canvas != null && i < canvas.getWidth() && i >= 0 && j < canvas.getHeight() && j >= 0) {
                        // Canvas drawing intentionally omitted
                    } else if (isDrawingOnImage && bitmap != null && i < bitmap.getWidth() && i >= 0 && j < bitmap.getHeight() && j >= 0) {
                        bitmap.setRgb((int) i, (int) j, colorTemp);
                        pixM.setValues(xMap, yMap, fillColorArrayPolygon);
                        pixels++;
                    }
                }
                count++;
            }
        }

        LOGGER.log(Level.INFO, "Points count : {0} | Points drawn : {1} fillPolygon", new Object[]{count, pixels});
        return pixM;
    }
}
