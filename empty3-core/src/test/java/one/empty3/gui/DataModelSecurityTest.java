/*
 * Copyright (c) 2026. Manuel Daniel Dahmen
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 */
package one.empty3.gui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class DataModelSecurityTest {

    @Test
    void xxeDoctypeIsRejectedSafely(@TempDir Path tempDir) throws IOException {
        Path xml = tempDir.resolve("xxe.xml");
        Files.writeString(xml, """
                <?xml version="1.0" encoding="UTF-8"?>
                <!DOCTYPE foo [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]>
                <Representable class="one.empty3.library.Scene">&xxe;</Representable>
                """);
        DataModel model = assertDoesNotThrow(() -> new DataModel(xml.toFile()));
        assertNull(model.getScene());
    }

    @Test
    void classAllowlistRejectsArbitraryClasses() throws ClassNotFoundException {
        assertEquals(one.empty3.library.Sphere.class,
                DataModel.resolveAllowedClass("one.empty3.library.Sphere", false));
        assertEquals(Double.class,
                DataModel.resolveAllowedClass("java.lang.Double", true));
        assertThrows(SecurityException.class,
                () -> DataModel.resolveAllowedClass("java.lang.ProcessBuilder", true));
        assertThrows(SecurityException.class,
                () -> DataModel.resolveAllowedClass("java.lang.String", false));
    }

    @Test
    void getEntryRejectsZipSlipPaths(@TempDir Path tempDir) throws IOException {
        Path zipPath = tempDir.resolve("test.zip");
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath.toFile()))) {
            zos.putNextEntry(new ZipEntry("safe.txt"));
            zos.write("ok".getBytes());
            zos.closeEntry();
        }
        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
            assertNotNull(DataModel.getEntry(zipFile, "safe.txt"));
            assertThrows(IOException.class, () -> DataModel.getEntry(zipFile, "../escape.txt"));
            assertThrows(IOException.class, () -> DataModel.getEntry(zipFile, "/abs/path.txt"));
        }
    }
}
