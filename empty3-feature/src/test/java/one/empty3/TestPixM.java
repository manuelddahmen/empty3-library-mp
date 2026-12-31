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

package one.empty3;

import one.empty3.feature.PixM;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import one.empty3.libs.Image;

import one.empty3.libs.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestPixM {
    public final int dim = 100;
    @Test
    public void testPixM(@TempDir Path tempDir) throws IOException {


        PixM pixM1 = new PixM(dim, dim);
        PixM pixM2 = new PixM(dim, dim);
        PixM pixM3 = new PixM(dim, dim);
        fillWithIntColor(pixM1, 0xFFC5D3);
        fillWithAwtColor(pixM2, new Color(0xFFC5D3));
        fillWithEmpty3Color(pixM3, new one.empty3.libs.Color(0xFFC5D3));
        assertTrue(getWithAwtColor(pixM1, new Color(0xFFC5D3)));
        assertTrue(getWithAwtColor(pixM2, new Color(0xFFC5D3)));
        assertTrue(getWithAwtColor(pixM3, new Color(0xFFC5D3)));
        assertTrue(getWithIntColor(pixM1, 0xFFC5D3));
        assertTrue(getWithIntColor(pixM2, 0xFFC5D3));
        assertTrue(getWithIntColor(pixM3, 0xFFC5D3));
        assertTrue(getWithEmpty3Color(pixM1, new one.empty3.libs.Color(0xFFC5D3)));
        assertTrue(getWithEmpty3Color(pixM2, new one.empty3.libs.Color(0xFFC5D3)));
        assertTrue(getWithEmpty3Color(pixM3, new one.empty3.libs.Color(0xFFC5D3)));

        for(PixM pixM : new PixM[]{pixM1, pixM2, pixM3}) {
            for (int i = 0; i < dim; i++) {
                for (int j = 0; j < dim; j++) {
                    assertEquals(0xFFC5D3, pixM.getInt(i, j) & 0xFFFFFF);
                }
            }
        }

        File f1 = tempDir.resolve("tests-pixM1.png").toFile();
        File f2 = tempDir.resolve("tests-pixM2.png").toFile();
        File f3 = tempDir.resolve("tests-pixM3.png").toFile();
        File f1b = tempDir.resolve("tests-pixM1-1.png").toFile();
        File f2b = tempDir.resolve("tests-pixM2-1.png").toFile();
        File f3b = tempDir.resolve("tests-pixM3-1.png").toFile();
        File out2 = tempDir.resolve("out2.png").toFile();

        assertTrue(pixM1.getImage().saveToFile(f1.getAbsolutePath()));
        assertTrue(pixM2.getImage().saveToFile(f2.getAbsolutePath()));
        assertTrue(pixM3.getImage().saveToFile(f3.getAbsolutePath()));
        assertTrue(pixM1.getImage().saveToFile(f1b.getAbsolutePath()));
        assertTrue(pixM2.getImage().saveToFile(f2b.getAbsolutePath()));
        assertTrue(pixM3.getImage().saveToFile(f3b.getAbsolutePath()));

        pixM1 = new PixM(new one.empty3.libs.Image(f1));
        pixM2 = new PixM(new one.empty3.libs.Image(f2));
        pixM3 = new PixM(new one.empty3.libs.Image(f3));

        for(PixM pixM : new PixM[]{pixM1, pixM2, pixM3}) {
            for (int i = 0; i < dim; i++) {
                for (int j = 0; j < dim; j++) {
                    assertEquals(0xFFC5D3, pixM.getInt(i, j) & 0xFFFFFF);
                }
            }
        }

        assertTrue(getWithAwtColor(pixM1, new Color(0xFFC5D3)));
        assertTrue(getWithAwtColor(pixM2, new Color(0xFFC5D3)));
        assertTrue(getWithAwtColor(pixM3, new Color(0xFFC5D3)));

        pixM1 = new PixM(new one.empty3.libs.Image(f1b));
        pixM2 = new PixM(Image.staticLoadFile(f2b));
        pixM3 = new PixM(new one.empty3.libs.Image(f3b));

        for(PixM pixM : new PixM[]{pixM1, pixM2, pixM3}) {
            for (int i = 0; i < dim; i++) {
                for (int j = 0; j < dim; j++) {
                    assertEquals(0xFFC5D3, pixM.getInt(i, j) & 0xFFFFFF);
                }
            }
        }

        assertTrue(getWithAwtColor(pixM1, new Color(0xFFC5D3)));
        assertTrue(getWithAwtColor(pixM2, new Color(0xFFC5D3)));
        assertTrue(getWithAwtColor(pixM3, new Color(0xFFC5D3)));

        PixM pixM = pixM1.copySubImage(2, 2, 8, 8);
        new PixM(dim, dim).pasteSubImage(pixM, 2, 2, 8, 8);
        assertTrue(pixM.getImage().saveToFile(out2.getAbsolutePath()));

    }
    public void fillWithAwtColor(PixM p, Color color) {
        for (int i = 0; i < p.getColumns(); i++) {
            for (int j = 0; j < p.getLines(); j++) {
                p.setValues(i, j, color.getRed()/255., color.getGreen()/255., color.getBlue()/255.);
            }
        }
    }
    public void fillWithEmpty3Color(PixM p, one.empty3.libs.Color color) {
        for (int i = 0; i < p.getColumns(); i++) {
            for (int j = 0; j < p.getLines(); j++) {
                p.set(p.index(i, j), color.getRgb()&0xFFFFFF);
            }
        }
    }
    public void fillWithIntColor(PixM p, int color) {
        for (int i = 0; i < p.getColumns(); i++) {
            for (int j = 0; j < p.getLines(); j++) {
                p.set(p.index(i, j), color&0xFFFFFF);
            }
        }
    }
    public boolean getWithAwtColor(PixM p, Color color) {
        for (int i = 0; i < p.getColumns(); i++) {
            for (int j = 0; j < p.getLines(); j++) {
                int color2 = p.getInt(i, j)&0xFFFFFF;
                if (color2 != (color.getRGB()&0xFFFFFF)) {
                    return false;
                }
            }
        }
        return true;
    }
    public boolean getWithEmpty3Color(PixM p, one.empty3.libs.Color color) {
        for (int i = 0; i < p.getColumns(); i++) {
            for (int j = 0; j < p.getLines(); j++) {
                int color2 = p.getInt(i, j)&0xFFFFFF;
                if (color2 != (color.getRgb()&0xFFFFFF)) {
                    return false;
                }
            }
        }
        return true;
    }
    public boolean getWithIntColor(PixM p, int color) {
        for (int i = 0; i < p.getColumns(); i++) {
            for (int j = 0; j < p.getLines(); j++) {
                int color2 = p.getInt(i, j)&0xFFFFFF;
                if (color2 != (color&0xFFFFFF)) {
                    return false;
                }
            }
        }
        return true;
    }
}
