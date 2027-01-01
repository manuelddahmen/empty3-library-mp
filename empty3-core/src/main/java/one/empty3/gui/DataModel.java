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

package one.empty3.gui;

import one.empty3.library.*;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * Created by manue on 22-07-19.
 */
public class DataModel implements PropertyChangeListener {
    private static final Logger LOGGER = LoggerFactory.getLogger(DataModel.class);
    private static final Set<String> ALLOWED_VALUE_CLASSES = Set.of(
            "java.lang.Boolean",
            "java.lang.Double",
            "java.lang.Float",
            "java.lang.Integer",
            "java.lang.Long",
            "java.lang.String",
            "java.io.File",
            "java.util.ArrayList",
            "java.util.List",
            "java.awt.Color"
    );

    private ArrayList<ITexture> textures = new ArrayList();
    private String fileModel;
    private File newImageFile;
    private String sceneDirectory;

    public DataModel() {
        getDirectory(true);
        Scene scene = new Scene();
        setScene(scene);
        scene.cameraActive(new Camera());
        scene.cameraActive().calculerMatrice(null);
    }

    public DataModel(File inputEcXml) {
        if (inputEcXml != null && !inputEcXml.isDirectory() && inputEcXml.exists()) {
            sceneDirectory = inputEcXml.getParent();
            try {
                DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
                dbFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                dbFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                dbFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                dbFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                dbFactory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
                dbFactory.setXIncludeAware(false);
                dbFactory.setExpandEntityReferences(false);
                DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
                Document doc = dBuilder.parse(inputEcXml);
                doc.getDocumentElement().normalize();
                Element rootElement = doc.getDocumentElement();

                browser(rootElement, new Scene());
            } catch (ParserConfigurationException | SAXException | IOException e) {
                LOGGER.warn("Failed to load DataModel XML from {}", inputEcXml, e);
            }
        }
        LOGGER.info("Model loaded");
    }

    static Class<?> resolveAllowedClass(String className, boolean allowValueTypes) throws ClassNotFoundException {
        if (className == null || className.isBlank()) {
            throw new SecurityException("Missing class name in DataModel XML");
        }
        boolean allowed = className.startsWith("one.empty3.")
                || (allowValueTypes && ALLOWED_VALUE_CLASSES.contains(className));
        if (!allowed) {
            throw new SecurityException("Disallowed class in DataModel XML: " + className);
        }
        Class<?> clazz = Class.forName(className);
        if (!allowValueTypes && !MatrixPropertiesObject.class.isAssignableFrom(clazz)) {
            throw new SecurityException("Class is not a MatrixPropertiesObject: " + className);
        }
        return clazz;
    }

    private List<Element> getChildElements(Element element) {
        List<Element> list = new ArrayList<>();
        NodeList nodeList = element.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                list.add((Element) node);
            }
        }
        return list;
    }

    private List<Element> getChildElements(Element element, String tagName) {
        List<Element> list = new ArrayList<>();
        NodeList nodeList = element.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && (tagName == null || node.getNodeName().equals(tagName))) {
                list.add((Element) node);
            }
        }
        return list;
    }

    private Element getFirstChildElement(Element element, String tagName) {
        NodeList nodeList = element.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && (tagName == null || node.getNodeName().equals(tagName))) {
                return (Element) node;
            }
        }
        return null;
    }

    private String getAttributeValue(Element element, String name) {
        if (element.hasAttribute(name)) {
            String val = element.getAttribute(name);
            return val.isEmpty() ? null : val;
        }
        return null;
    }

    private String getLocalName(Element element) {
        String localName = element.getLocalName();
        return localName != null ? localName : element.getNodeName();
    }

    private void browser(Element element, MatrixPropertiesObject representable) {
        String classVal = getAttributeValue(element, "class");
        try {
            Class<?> aClass1 = resolveAllowedClass(classVal, false);
            if (aClass1.equals(Scene.class)) {
                this.scene = new Scene();
                representable = scene;
            }
            {
                if (representable instanceof Representable)
                    ((Representable) representable).declareProperties();
                // TODO TEST EQUALITY CLASSES
            }
            List<Element> childElements = getChildElements(element);
            for (int i = 0; i < childElements.size(); i++) {
                Element element1 = childElements.get(i);
                String name = getAttributeValue(element1, "name");
                if (name != null) {
                    if (name.contains("/"))
                        name = name.split("/")[0];
                    StructureMatrix declaredProperty = representable.getDeclaredProperty(name);
                    if (declaredProperty == null)
                        LOGGER.debug("Element {} (class {}): StructureMatrix is null for property {}", element, getAttributeValue(element, "class"), name);
                    else
                        browser(element1, (StructureMatrix) declaredProperty);
                }

            }

        } catch (ClassNotFoundException e) {
            LOGGER.warn("Class not found while browsing DataModel XML: {}", classVal, e);
        } catch (ClassesNotEqualException e) {
            throw new RuntimeException(e);
        }

    }

    private void browser(Element structureElement, StructureMatrix sm) throws ClassNotFoundException, ClassesNotEqualException {
        if (structureElement == null || sm == null) {
            throw new ClassesNotEqualException(structureElement == null ? null : structureElement.getClass(), sm == null ? null : sm.getClass());
        }
        String classAttr = getAttributeValue(structureElement, "class");
        if (!StructureMatrix.class.getName().equals(classAttr)) {
            Class<?> resolved = resolveAllowedClass(classAttr, true);
            throw new ClassesNotEqualException(resolved, StructureMatrix.class);
        }

        String smClassName = getAttributeValue(structureElement, "typeClass");
        try {
            Class<?> aClass = resolveAllowedClass(smClassName, true);
            Element data = getFirstChildElement(structureElement, "Data");
            String dimAttr = getAttributeValue(structureElement, "dim");
            if (data == null || dimAttr == null) {
                return;
            }
            int dim = Integer.parseInt(dimAttr);
            if (dim < 0) {
                return;
            }
            sm.init(dim, aClass);
            List<Element> cellElements = getChildElements(data, "Cell");
            int size = cellElements.size();
            for (int i = 0; i < size; i++) {
                int l, c;
                Element cell = cellElements.get(i);
                l = Integer.parseInt(getAttributeValue(cell, "l"));
                c = Integer.parseInt(getAttributeValue(cell, "c"));
                List<Element> cellChildren = getChildElements(cell);
                if (cellChildren.size() > 0) {

                    Object valueOf = null;
                    valueOf = valueOf(cellChildren.get(0));
                    Object elemLc = null;
                    if (valueOf == null)
                        elemLc = browser(cellChildren.get(0), sm, dim, l, c);
                    if (valueOf != null || elemLc != null) {

                        if (valueOf instanceof Representable && size > 0 && size == 3) {
                            LOGGER.debug("{}", valueOf);
                        }


                        switch (dim) {
                            case 0:
                                if (valueOf != null) {
                                    sm.setElem(valueOf);

                                } else {
                                    sm.setElem(elemLc);
                                }
                                break;
                            case 1:
                                if (valueOf != null) {
                                    sm.setElem(valueOf, c);

                                } else {
                                    sm.setElem(elemLc, c);
                                }
                                break;
                            case 2:
                                if (valueOf != null) {
                                    sm.setElem(valueOf, l, c);

                                } else {
                                    sm.setElem(elemLc, l, c);
                                }
                                break;
                        }
                    }
                }

            }
        } catch (ClassNotFoundException e) {
            LOGGER.warn("Class not found for StructureMatrix typeClass: {}", smClassName, e);
        }

    }

    private Object valueOf(Element simple) {
        String localName = getLocalName(simple);
        String value = simple.getTextContent();
        switch (localName) {
            case "Double":
                return Double.parseDouble(value);
            case "Integer":
                return Integer.parseInt(value);
            case "String":
            case "String:":
                return value;
            case "Boolean":
                return Boolean.parseBoolean(value);
            case "File":
                return new File(value);
        }
        return null;

    }

    private Object browser(Element matrixContainedObjet, StructureMatrix sm, int dim, int l, int c) {

        try {
            Class<?> rClass = resolveAllowedClass(getAttributeValue(matrixContainedObjet, "class"), false);
            Object o = rClass.getDeclaredConstructor().newInstance();
            if (rClass.getMethod("getDeclaredProperty", String.class) != null) {
                if (o instanceof Representable) {
                    ((Representable) o).declareProperties();
                }
                switch (dim) {
                    case 0:
                        sm.setElem(o);
                        browser(matrixContainedObjet, (MatrixPropertiesObject) o);
                        break;
                    case 1:
                        sm.setElem(o, c);
                        browser(matrixContainedObjet, (MatrixPropertiesObject) o);
                        break;
                    case 2:
                        sm.setElem(o, l, c);
                        browser(matrixContainedObjet, (MatrixPropertiesObject) o);
                        break;
                }
            } else {
                throw new ClassesNotEqualException(rClass, (Class<? extends MatrixPropertiesObject>) o.getClass());
            }
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException | ClassNotFoundException
                 | NoSuchMethodException | ClassesNotEqualException e) {
            LOGGER.warn("Failed to instantiate element while browsing DataModel XML", e);
        }
        return null;
    }

    /*
            switch (localName)
            {
                case "StructureMatrix":
                    break;
                case "Representable":
                    break;
                case "Data":
                    break;
                case "Double":
                    break;
                case "Integer":
                    break;
                case "String:" :
                    break;
                case "Boolean":
                    break;
                case "File":
                    break;
            }

     */
    private Scene scene;

    public Scene getScene() {
        return scene;
    }

    public void setScene(Scene scene) {

        this.scene = scene;
    }

    public void saveAs(File file) throws IOException {
        this.fileModel = file.getAbsolutePath();
        save(fileModel);

    }

    public String getDirectory(boolean isNew) {
        if (isNew) {
            this.sceneDirectory = new Config().getMap().get("folderoutput")
                    + "/storage/scene-" + System.nanoTime();
            new File(sceneDirectory).mkdirs();
        }
        return sceneDirectory;
    }

    public String getDefaultFilename() {
        return getDirectory(false) + "/" + "scene-" + System.nanoTime() + "";
    }


    public void save(String fileModel) throws IOException {
        LOGGER.info("Save Data Model");


        try {
            Scene scene = getScene();
            StringBuilder stringBuilder = new StringBuilder();
            scene.xmlRepresentation(getDirectory(false), stringBuilder, (Representable) scene);

            File out = new File((fileModel != null ? fileModel : getDefaultFilename()));
            LOGGER.debug("Saving DataModel to {}", out.getAbsolutePath());
            String xml = stringBuilder.toString();
            try (PrintWriter pw = new PrintWriter(out)) {
                pw.print(xml);
            }
        } catch (NullPointerException ex) {
            LOGGER.warn("NullPointerException while saving DataModel", ex);
        }

    }

    public void copy(File a, File b)
            throws IOException {

        Path copied = Paths.get(b.getCanonicalPath());
        Path originalPath = a.toPath();
        Files.copy(originalPath, copied, StandardCopyOption.REPLACE_EXISTING);
    }

    /*
        public static DataModel load(File file) throws FileNotFoundException {
            XStream stream = new XStream();
            DataModel dataModel = new DataModel();
            dataModel.setScene((Scene) stream.fromXML(new FileInputStream(file)));

            return dataModel;

        }
    */
    private void addFile(ZipOutputStream zipOut, FileInputStream fis, ZipEntry zipEntry) throws IOException {
        zipOut.putNextEntry(zipEntry);
        byte[] bytes = new byte[1024];
        int length;
        while ((length = fis.read(bytes)) >= 0) {
            zipOut.write(bytes, 0, length);
        }
    }

    static ZipEntry getEntry(ZipFile zipIn, String zipEntry) throws IOException {
        if (zipEntry == null
                || zipEntry.isEmpty()
                || zipEntry.startsWith("/")
                || zipEntry.startsWith("\\")
                || zipEntry.contains("..")
                || Paths.get(zipEntry).isAbsolute()) {
            throw new IOException("Unsafe zip entry path: " + zipEntry);
        }
        return zipIn.getEntry(zipEntry);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {

        }
    }

    public void addTexture(ITexture sel) {
        this.textures.add(sel);
    }


    public String getNewImageFile() {
        return getDefaultFilename() + ".jpg";
    }

    public String getFileModel() {
        return getDefaultFilename() + ".moodz";
    }

    public String getNewStlFile() {

        return getDefaultFilename() + ".stl";
    }

    public String getNewObjFile() {
        return getDefaultFilename() + ".obj";
    }


    class MoodModelCell {
        private String idContainer;
        private String propertyName;
        private String propertyDescription;
        private String FullObjectClassName;
        private boolean isListType;
        private String ListFullObjectClassName;
        private boolean isArrayType;
        private String ArrayFullObjectClassName;
        private String propertyDim;
        private String propertyIndices;
        private Object propertyValue;

        public String getIdContainer() {
            return idContainer;
        }

        public void setIdContainer(String idContainer) {
            this.idContainer = idContainer;
        }

        public String getPropertyName() {
            return propertyName;
        }

        public void setPropertyName(String propertyName) {
            this.propertyName = propertyName;
        }

        public String getPropertyDescription() {
            return propertyDescription;
        }

        public void setPropertyDescription(String propertyDescription) {
            this.propertyDescription = propertyDescription;
        }

        public String getFullObjectClassName() {
            return FullObjectClassName;
        }

        public void setFullObjectClassName(String fullObjectClassName) {
            FullObjectClassName = fullObjectClassName;
        }

        public boolean isListType() {
            return isListType;
        }

        public void setListType(boolean listType) {
            isListType = listType;
        }

        public String getListFullObjectClassName() {
            return ListFullObjectClassName;
        }

        public void setListFullObjectClassName(String listFullObjectClassName) {
            ListFullObjectClassName = listFullObjectClassName;
        }

        public boolean isArrayType() {
            return isArrayType;
        }

        public void setArrayType(boolean arrayType) {
            isArrayType = arrayType;
        }

        public String getArrayFullObjectClassName() {
            return ArrayFullObjectClassName;
        }

        public void setArrayFullObjectClassName(String arrayFullObjectClassName) {
            ArrayFullObjectClassName = arrayFullObjectClassName;
        }

        public String getPropertyDim() {
            return propertyDim;
        }

        public void setPropertyDim(String propertyDim) {
            this.propertyDim = propertyDim;
        }

        public String getPropertyIndices() {
            return propertyIndices;
        }

        public void setPropertyIndices(String propertyIndices) {
            this.propertyIndices = propertyIndices;
        }


        public void setPropertyValue(Object propertyValue) {
            this.propertyValue = propertyValue;
        }

        public Object getPropertyValue() {
            return propertyValue;
        }
    }


    @Override
    public String toString() {
        Scene scene = getScene();
        StringBuilder stringBuilder = new StringBuilder();
        scene.xmlRepresentation(getDirectory(false), stringBuilder, (Representable) scene);
        String xml = stringBuilder.toString();
        return xml;
    }
}
