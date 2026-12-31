package one.empty3.apps.facedetect.jvm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class FaceDetectAppTest {

    @Test
    void faceDetectAppDoesNotEagerlyInitializeGcpStorage() {
        assertDoesNotThrow(() -> new FaceDetectApp(null, null));
    }
}
