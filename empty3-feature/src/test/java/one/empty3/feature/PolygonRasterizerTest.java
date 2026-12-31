package one.empty3.feature;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PolygonRasterizerTest {

    @Test
    void polygonRasterizerScansPixM() {
        PixM pixM = new PixM(10, 10);
        pixM.setValues(2, 3, 1.0, 1.0, 1.0);
        pixM.setValues(6, 3, 1.0, 1.0, 1.0);
        assertTrue(PolygonRasterizer.leftToRightScanPixM(pixM, 4, 3, true));
    }
}
