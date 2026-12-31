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
 *
 *
 */

/*
 Vous êtes libre de :
 */
package one.empty3.library.core.script;

import one.empty3.library.Representable;
import one.empty3.library.Scene;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public class ModeleIO {
    private static final Logger LOGGER = LoggerFactory.getLogger(ModeleIO.class);

    public static boolean sauvergarder(Representable o, File file) {
        try (FileOutputStream fos = new FileOutputStream(file);
             ObjectOutputStream dos = new ObjectOutputStream(fos)) {
            dos.writeObject(o);
            return true;
        } catch (IOException e) {
            LOGGER.warn("Failed to serialize Representable to {}", file, e);
            return false;
        }
    }

    public static boolean sauvergarder(Scene sc, File file) {
        sc.dumpDATA();
        try (FileOutputStream fos = new FileOutputStream(file);
             ObjectOutputStream dos = new ObjectOutputStream(fos)) {
            dos.writeObject(sc);
            return true;
        } catch (IOException e) {
            LOGGER.warn("Failed to serialize Scene to {}", file, e);
            return false;
        }
    }


    public static boolean sauvergarderTXT(Scene sc, File file) {
        String txt = sc.toString();
        try (FileOutputStream dos = new FileOutputStream(file);
             BufferedOutputStream pw = new BufferedOutputStream(dos)) {
            pw.write(txt.getBytes(), 0, txt.length());
            return true;
        } catch (IOException e) {
            LOGGER.warn("Failed to write scene text to {}", file, e);
            return false;
        }
    }

    public Scene charger(Scene sc, File file) {
        try (FileInputStream fis = new FileInputStream(file);
             ObjectInputStream dos = new ObjectInputStream(fis)) {
            dos.setObjectInputFilter(Loader.createSceneInputFilter());
            return (Scene) dos.readObject();
        } catch (ClassNotFoundException e) {
            LOGGER.warn("Class not found while loading scene from {}", file, e);
            return null;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


}
