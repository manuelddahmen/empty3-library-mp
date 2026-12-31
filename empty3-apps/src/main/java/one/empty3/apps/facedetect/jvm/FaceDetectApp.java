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

package one.empty3.apps.facedetect.jvm;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.vision.v1.Vision;
import com.google.api.services.vision.v1.VisionScopes;
import com.google.api.services.vision.v1.model.*;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.common.collect.ImmutableList;
import one.empty3.library.Point3D;


import one.empty3.libs.Image;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.util.List;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FaceDetectApp {
    private static final String OUTPUT_BUCKET_NAME = "output-pictures";
    private static final String INPUT_BUCKET_NAME = "input-pictures";
    private static volatile Storage storage;
    private static final String APPLICATION_NAME = "MeshMask";
    private static final int MAX_RESULTS = 10;
    private static String projectId;
    private final Vision vision;
    private HashMap<String, one.empty3.library.Polygon> polys = new HashMap<>();
    private HashMap<String, one.empty3.library.Polygon> polysDraw = new HashMap<>();
    private String[][][] landmarks0 = {{{"LEFT_EYE", "RIGHT_EYE", "FOREHEAD_GLABELLA"}}};
    private String[][][] landmarks = {{{"LEFT_EYE", "RIGHT_EYE", "FOREHEAD_GLABELLA"}}};
    private PrintWriter dataWriter;


    public FaceDetectApp(Vision visionService) {
        this.vision = visionService;
    }

    public FaceDetectApp(Vision visionService, Storage storageService) {
        this.vision = visionService;
        if (storageService != null) {
            storage = storageService;
        }
    }

    public static synchronized Storage getStorage() {
        if (storage == null) {
            StorageOptions.Builder builder = StorageOptions.newBuilder();
            if (projectId != null && !projectId.isBlank()) {
                builder.setProjectId(projectId);
            }
            storage = builder.build().getService();
        }
        return storage;
    }

    public static synchronized void setStorage(Storage storageService) {
        storage = storageService;
    }


    public FaceDetectApp() {

        try {
            this.vision = getVisionService();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }
    }


    public void initStructurePolygons() {
        landmarks = new String[][][]{
                {
                        {"LEFT_EAR_TRAGION", "CHIN_LEFT_GONION", "CHIN_GNATHION", "LEFT_CHEEK_CENTER"},
                        {"MOUTH_LEFT", "UPPER_LIP", "MOUTH_RIGHT", "MOUTH_CENTER"},
                        {"LEFT_EYE_LEFT_CORNER", "LEFT_EYE_TOP_BOUNDARY", "LEFT_EYE_RIGHT_CORNER", "LEFT_EYE_BOTTOM_BOUNDARY"},
                        {"LEFT_OF_LEFT_EYEBROW", "LEFT_EYEBROW_UPPER_MIDPOINT", "RIGHT_OF_LEFT_EYEBROW"},
                        {"MIDPOINT_BETWEEN_EYES", "NOSE_TIP", "NOSE_BOTTOM_LEFT"},
                },
                {
                        {"RIGHT_EAR_TRAGION", "CHIN_RIGHT_GONION", "CHIN_GNATHION", "RIGHT_CHEEK_CENTER"},
                        {"MOUTH_LEFT", "LOWER_LIP", "MOUTH_RIGHT", "MOUTH_CENTER"},
                        {"RIGHT_EYE_LEFT_CORNER", "RIGHT_EYE_TOP_BOUNDARY", "RIGHT_EYE_RIGHT_CORNER", "RIGHT_EYE_BOTTOM_BOUNDARY"},
                        {"LEFT_OF_RIGHT_EYEBROW", "RIGHT_EYEBROW_UPPER_MIDPOINT", "RIGHT_OF_RIGHT_EYEBROW"},
                        {"MIDPOINT_BETWEEN_EYES", "NOSE_TIP", "NOSE_BOTTOM_RIGHT"},
                }, {
                {"NOSE_TIP", "NOSE_BOTTOM_RIGHT", "NOSE_BOTTOM_CENTER", "NOSE_BOTTOM_LEFT"}

        }
        };
        polys = new HashMap<>();
    }

    public void frontal(Image img, FaceAnnotation faceAnnotation) {
        String[] landmarks0 = new String[]{"LEFT_EAR_TRAGION", "RIGHT_EAR_TRAGION", "CHIN_GNATHION", "BETWEEEN_EYES"};
        Position[] leftTragion = {null};
        final Position[] rightTragion = {null};
        final Position[] chinGnathion = {null};
        final Position[] noseTip = {null};
        faceAnnotation.getLandmarks().stream().forEach(new Consumer<Landmark>() {
            @Override
            public void accept(Landmark landmark) {
                if (landmark.getType().equals(landmarks0[0])) {
                    leftTragion[0] = landmark.getPosition();
                } else if (landmark.getType().equals(landmarks0[1])) {
                    rightTragion[0] = landmark.getPosition();
                } else if (landmark.getType().equals(landmarks0[2])) {
                    chinGnathion[0] = landmark.getPosition();
                } /*else if (landmark.getType().equals(landmarks0[3])) {
                    noseTip[0] = landmark.getPosition();
                }*/
            }
        });
        if (leftTragion[0] != null && rightTragion[0] != null && chinGnathion[0] != null) {
            Point3D le = new Point3D((double) leftTragion[0].getX(), (double) leftTragion[0].getY(), 0.0);
            Point3D re = new Point3D((double) rightTragion[0].getX(), (double) rightTragion[0].getY(), 0.0);
            Point3D me = new Point3D((double) chinGnathion[0].getX(), (double) chinGnathion[0].getY(), 0.0);
            //Point3D ne = new Point3D((double) noseTip[0].getX(), (double) noseTip[0].getY(), 0.0);

            Double a = le.moins(re).norme();
            Point3D vecLr = re.moins(le);
            Point3D frontal = me.plus(
                    le.plus(vecLr.mult(0.5)).moins(me).mult(2)
            );
            //Point3D quatroFrontol1 = me.plus(le.plus(vecLr.mult(0.5)).moins(me).mult(2));

        }
    }

    /**
     * Connects to the Vision API using Application Default Credentials.
     */
    public static Vision getVisionService() throws IOException, GeneralSecurityException {
        GoogleCredentials credential =
                GoogleCredentials.getApplicationDefault().createScoped(VisionScopes.all());
        JsonFactory jsonFactory = GsonFactory.getDefaultInstance();
        return new Vision.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                jsonFactory,
                new HttpCredentialsAdapter(credential))
                .setApplicationName(APPLICATION_NAME)
                .build();
    }

    public List<FaceAnnotation> detectFaces(Image image, int maxResults) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        image.toOutputStream(byteArrayOutputStream);
        byte[] data = byteArrayOutputStream.toByteArray();
        AnnotateImageRequest request =
                new AnnotateImageRequest()
                        .setImage(new com.google.api.services.vision.v1.model.Image().encodeContent(data))
                        .setFeatures(
                                ImmutableList.of(
                                        new Feature().setType("FACE_DETECTION").setMaxResults(maxResults)));
        Vision.Images.Annotate annotate =
                vision
                        .images()
                        .annotate(new BatchAnnotateImagesRequest().setRequests(ImmutableList.of(request)));
        // Due to a bug: requests to Vision API containing large images fail when GZipped.
        annotate.setDisableGZipContent(true);

        BatchAnnotateImagesResponse batchResponse = annotate.execute();
        assert batchResponse.getResponses().size() == 1;
        AnnotateImageResponse response = batchResponse.getResponses().get(0);
        if (response.getFaceAnnotations() == null) {
            throw new IOException(
                    response.getError() != null
                            ? response.getError().getMessage()
                            : "Unknown error getting image annotations");
        }
        return response.getFaceAnnotations();
    }
    /**
     * Gets up to {@code maxResults} faces for an image stored at {@code path}.
     */
    public List<FaceAnnotation> detectFaces(Path path, int maxResults) throws IOException {
        byte[] data = Files.readAllBytes(path);
        return detectFaces((Image) Image.getFromInputStream(new ByteArrayInputStream(data)), maxResults);
    }


    /**
     * Annotates an image {@code img} with a polygon around each face in {@code faces}.
     */
    private void annotateWithFaces2(Image img, FaceAnnotation face) {
        one.empty3.library.Polygon poly1 = new one.empty3.library.Polygon();
        one.empty3.library.Polygon polygonDraw = new one.empty3.library.Polygon();
        BoundingPoly boundingPoly = face.getBoundingPoly();
        for (int i = 0; i < boundingPoly.getVertices().size(); i++) {
            Vertex current = boundingPoly.getVertices().get(i);
            // Populates polygons with valid bounding vertices coordinates
            if (current.getX() != null && current.getY() != null) {
                poly1.getPoints().setElem(new Point3D((double) current.getX(), (double) current.getY(), 0.0), i);
                polygonDraw.getPoints().getData1d().add(new Point3D((double)current.getX(), (double)current.getY(), 0.0));
            }
        }
        //poly.addPoint(boundingPoly.getVertices().get(0).getX(),
        //        boundingPoly.getVertices().get(0).getY());
    }

    int landmarkIndex = 0;

    private void writePolygonsData(Image img, FaceAnnotation face) {
        face.getLandmarks().forEach(new Consumer<Landmark>() {
            @Override
            public void accept(Landmark landmark) {
                System.out.printf("Landmark #%d\n", landmarkIndex);
                Logger.getAnonymousLogger().log(Level.INFO, "TYPE " + landmark.getType());
                Logger.getAnonymousLogger().log(Level.INFO, "POSITION " + landmark.getPosition());
                Iterator<Map.Entry<String, Object>> iterator = landmark.entrySet().iterator();
                iterator.forEachRemaining(new Consumer<Map.Entry<String, Object>>() {
                    @Override
                    public void accept(Map.Entry<String, Object> next) {
                        //Map.Entry<String, Object> next = iterator.next();
                        System.out.printf("Landmark # %d KEY{%s} TYPE {%s}: %s\n", landmarkIndex, String.valueOf(next.getKey()), String.valueOf(next.getValue().getClass().getCanonicalName()), String.valueOf(next.getValue()));
                        landmarkIndex++;

                    }
                });
                {
                }
            }
        });
    }

    private void writePolygonsDataPoly(Image img, FaceAnnotation face) {
        for (int i = 0; i < landmarks.length; i++) {
            for (int j = 0; j < landmarks[i].length; j++) {
                one.empty3.library.Polygon polyDraw1 = new one.empty3.library.Polygon();
                one.empty3.library.Polygon poly = new one.empty3.library.Polygon();
                for (int i1 = 0; i1 < landmarks[i][j].length; i1++) {
                    String landMarkType = landmarks[i][j][i1];
                    int finalI = i1;
                    face.getLandmarks().forEach(landmark -> {
                        if (landmark.getType().equals(landMarkType) &&
                                landmark.getPosition().getX() != null && landmark.getPosition().getY() != null) {
                            polyDraw1.getPoints().getData1d().add(new Point3D ((double) landmark.getPosition().getX(),
                                     (double) landmark.getPosition().getY(), 0.0));
                            poly.getPoints().setElem(new Point3D((double) landmark.getPosition().getX(), (double) landmark.getPosition().getY(), 0.0), finalI);
                        }
                    });
                }

            }
        }
    }

    /**
     * Annotates an image {@code img} with a polygon defined by {@code face}.
     */
    private void annotateWithFace(Image img, FaceAnnotation face) {
        one.empty3.library.Polygon poly = new one.empty3.library.Polygon();
        for (Vertex vertex : face.getFdBoundingPoly().getVertices()) {
            if (vertex.getX() != null && vertex.getY() != null) {
                poly.getPoints().getData1d().add(new Point3D((double)vertex.getX(), (double)vertex.getY(), 0.0));
            }
        }
        polysDraw.put("FACE_RECT", poly);
    }

    /**
     * Annotates an image using the Vision API.
     */
    public static void main(String[] args) throws IOException, GeneralSecurityException {

        if (args.length != 3) {
            System.err.println("Usage:");
            System.err.printf(
                    "\tgradle one.empty3.apps.facedetect.gcp.FaceDetectApp %s inputImagePath outputImagePath outPutTxtCordPath\n", FaceDetectApp.class.getCanonicalName() + "\n\n");
            System.exit(1);
        }
        Path inputPath = Paths.get(args[0]);
        Path outputPath = Paths.get(args[1]);
        Path outputPathTxt = Paths.get(args[2]);
        if (!outputPath.toString().toLowerCase().endsWith(".jpg") && !outputPath.toString().toLowerCase().endsWith(".png")) {
            System.err.println("outputImagePath must have the file extension 'jpg' or 'png'.");
            System.exit(1);
        }
        if (!outputPathTxt.toString().toLowerCase().endsWith(".txt")) {
            System.err.println("outputPathTxt must have the file extension 'txt'.");
            System.exit(1);
        }
        final File annotationData = outputPathTxt.toAbsolutePath().toFile();
        final File imageOut = outputPath.toAbsolutePath().toFile();

        FaceDetectApp app = new FaceDetectApp(getVisionService());
        List<FaceAnnotation> faces = app.detectFaces(inputPath, MAX_RESULTS);
        System.out.printf("Found %d face%s\n", faces.size(), faces.size() == 1 ? "" : "s");
        System.out.printf("Writing to file %s\n", outputPath);
        Image img = (Image)Image.getFromFile(inputPath.toFile());


        try {
            app.dataWriter = new PrintWriter(new FileOutputStream(annotationData));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        faces.forEach(faceAnnotation -> {
            app.initStructurePolygons();
            //app.frontal(img, faceAnnotation);
            //app.annotateWithFaces(img, faceAnnotation);
            //app.annotateWithFaces2(img, faceAnnotation);
            //app.writePolygonsDataPoly(img, faceAnnotation);
            //app.writePolygonsData(img, faceAnnotation);
            app.writeFaceData(img, faceAnnotation);
        });

        img.saveFile(imageOut);

        app.dataWriter.close();

        ///uploadFile(annotationData);

        ///uploadFile(imageOut);
    }
    public String loadTextFormImage(Image image) throws IOException, GeneralSecurityException {



        FaceDetectApp app = new FaceDetectApp(getVisionService());
        List<FaceAnnotation> faces = app.detectFaces(image, MAX_RESULTS);
        System.out.printf("Found %d face%s\n", faces.size(), faces.size() == 1 ? "" : "s");


        StringWriter stringWriter = new StringWriter();
        app.dataWriter = new PrintWriter(stringWriter);

        faces.forEach(faceAnnotation -> {
            app.initStructurePolygons();
            //app.frontal(img, faceAnnotation);
            //app.annotateWithFaces(img, faceAnnotation);
            //app.annotateWithFaces2(img, faceAnnotation);
            //app.writePolygonsDataPoly(img, faceAnnotation);
            //app.writePolygonsData(img, faceAnnotation);
            app.writeFaceData(image, faceAnnotation);
        });

        app.dataWriter.close();

        ///uploadFile(annotationData);

        ///uploadFile(imageOut);

        return stringWriter.toString();
    }
    private void writeFaceData(Image img, FaceAnnotation faceAnnotation) {

        for (int i = 0; i < landmarks.length; i++) {
            for (int j = 0; j < landmarks[i].length; j++) {
                for (int k = 0; k < landmarks[i][j].length; k++) {
                    int finalI = i;
                    int finalJ = j;
                    int finalK = k;
                    Optional<Landmark> landmark1 = faceAnnotation.getLandmarks().stream().filter(landmark ->
                            landmark.getType() != null && landmark.getType().equals(landmarks[finalI][finalJ][finalK])).findFirst();
                    if (!landmark1.isEmpty()) {
                        Landmark landmark2 = landmark1.get();
                        dataWriter.println(landmark2.getType());
                        dataWriter.println((double) landmark2.getPosition().getX() / img.getWidth());
                        dataWriter.println((double) landmark2.getPosition().getY() / img.getHeight());
                        dataWriter.println();
                    }
                }
            }
        }
    }

    private void annotateWithFaces(Image img, FaceAnnotation faceAnnotation) {
    }

    // upload file to GCS
    public static void uploadFile(File filename) throws IOException {
        Storage storageClient = getStorage();
        // The blob ID identifies the newly created blob, which consists of a bucket name and an object
        // name
        BlobId blobId = BlobId.of(OUTPUT_BUCKET_NAME, filename.getName());
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).build();


        // upload the file and print the status
        storageClient.createFrom(blobInfo, Paths.get(filename.getAbsolutePath()));
        Logger.getAnonymousLogger().log(Level.INFO, "File " + filename.getAbsolutePath() + " uploaded to bucket " + OUTPUT_BUCKET_NAME + " as " + filename);
    }

    public HashMap<String, Point3D> loadTxt(Image image, String selectedFile) {
        HashMap<String, Point3D> pointsInImage = new HashMap<String, Point3D>();
        if (image != null ) {
            try {
                Scanner bufferedReader = new Scanner(new StringReader(selectedFile));
                String line = "";
                while (bufferedReader.hasNextLine()) {
                    line = bufferedReader.nextLine().trim();
                    Point3D point = new Point3D();
                    String landmarkType;
                    double x;
                    double y;
                    if (!line.isEmpty()) {
                        landmarkType = line;
                        // X
                        line = bufferedReader.nextLine().trim();
                        x = Double.parseDouble(line);
                        // Y
                        line = bufferedReader.nextLine().trim();
                        y = Double.parseDouble(line);
                        // Blank line
                        line = bufferedReader.nextLine().trim();

                        pointsInImage.put(landmarkType, new Point3D(x, y, 0.0));
                    }
                }
                Logger.getAnonymousLogger().log(Level.INFO, "Loaded {0} points in image", pointsInImage.size());
                bufferedReader.close();

                // Initialize surface bezier
                Logger.getAnonymousLogger().log(Level.INFO, "Loaded {0} points in model view", pointsInImage.size());

            } catch ( RuntimeException ex) {
                Logger.getAnonymousLogger().log(Level.SEVERE, "Seems file is not good ", ex);
                throw new RuntimeException(ex);
            }
        } else {
            Logger.getAnonymousLogger().log(Level.INFO, "Loaded image first before points", pointsInImage.size());
        }


        return pointsInImage;
    }

}