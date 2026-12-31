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

import one.empty3.gui.DataModel;
import one.empty3.library.Camera;
import one.empty3.library.Scene;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class TestSerialization {

    /**
     * Tests that a scene edited via DataModel can be saved to XML and loaded back.
     * Verifies:
     * - XML file is created and non-empty
     * - XML content includes the Scene class name and Camera class name
     * - Loaded DataModel produces a non-null Scene
     */
    @Test
    public void testSceneSerializationWithDataModel(@TempDir Path tempDir) throws IOException {
        DataModel dataModel = new DataModel();
        dataModel.setScene(new Scene());
        Scene scene = dataModel.getScene();
        scene.setAuthor("TestAuthor1");
        scene.setDescription("Test scene for serialization");

        Camera camera = new Camera();
        scene.cameraActive(camera);
        File savedFile = tempDir.resolve("testSer.mood.xml").toFile();
        assertNotNull(scene.cameraActive(), "Scene should have an active camera before save");

        dataModel.save(savedFile.getAbsolutePath());

        assertTrue(savedFile.exists(), "Saved XML file should exist on disk");
        assertTrue(savedFile.length() > 0, "Saved XML file should not be empty");

        String xmlContent = Files.readString(savedFile.toPath());
        assertTrue(xmlContent.contains(Scene.class.getName()),
                "XML should reference Scene class: " + Scene.class.getName());
        assertTrue(xmlContent.contains(Camera.class.getName()),
                "XML should reference Camera class: " + Camera.class.getName());

        DataModel loadedModel = new DataModel(savedFile);
        Scene loadedScene = loadedModel.getScene();

        assertNotNull(loadedScene, "Loaded scene should not be null");
    }
}
