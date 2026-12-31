# empty3-library-mp

**3D software rendering engine, parametric modeling, image feature extraction, and algebraic expression evaluator for Java & Kotlin.**

`empty3-library-mp` is a modular JVM library targeting **Java 21 LTS** bytecode (compiled with a JDK 25 toolchain and Kotlin `2.4.10`) under the **Apache License 2.0**.

---

## Modules

The Gradle build defines three published modules under group `one.empty3` (version `2026.12.14`):

| Module | Artifact | Purpose |
| :--- | :--- | :--- |
| `:empty3-core` | `one.empty3:empty3-core` | Core 3D geometry (`Point3D`, `Matrix33`, `Representable`, `Scene`, `Camera`), parametric curves & surfaces, `ZBufferImpl` software rasterizer, OBJ/STL import & export, and `AlgebraicTree` math parser. |
| `:empty3-feature` | `one.empty3:empty3-feature` | 2D image matrices (`PixM`, `M`, `M3`, `GMatrix`), filters, gradient/edge extraction, polygon rasterization, and feature classifiers. |
| `:empty3-apps` | `one.empty3:empty3-apps` | Sample applications, interactive 3D pose/mesh demos, JOGL integrations, and Cloud/FaceDetect tools. |

---

## Installation

### Gradle (Kotlin / Groovy DSL)

```groovy
dependencies {
    implementation 'one.empty3:empty3-core:2026.12.14'
    // Optional image feature extraction & filtering:
    implementation 'one.empty3:empty3-feature:2026.12.14'
}
```

### Maven

```xml
<dependency>
    <groupId>one.empty3</groupId>
    <artifactId>empty3-core</artifactId>
    <version>2026.12.14</version>
</dependency>
```

---

## Quick Start

```java
import one.empty3.library.Camera;
import one.empty3.library.ColorTexture;
import one.empty3.library.Point3D;
import one.empty3.library.Scene;
import one.empty3.library.Sphere;
import one.empty3.library.ZBufferImpl;
import one.empty3.libs.Image;

Scene scene = new Scene();
Camera camera = new Camera(new Point3D(0.0, 0.0, -10.0), Point3D.O0, Point3D.Y);
camera.angleXY(Math.PI / 3, Math.PI / 3);
scene.cameraActive(camera);

Sphere sphere = new Sphere(Point3D.O0, 2.0);
sphere.texture(new ColorTexture(0xFFFF0000));
scene.add(sphere);

ZBufferImpl zBuffer = new ZBufferImpl(800, 600);
zBuffer.scene(scene);
zBuffer.draw();

Image rendered = zBuffer.image();
```

For full walkthroughs (OBJ/STL export, parametric surfaces, `PixM` image processing, and safe scene serialization), see [USER_GUIDE.md](USER_GUIDE.md).

---

## Building, Testing, and Running Locally

### Prerequisites
- JDK 25 (configured via Gradle Java Toolchain; emits Java 21 bytecode)
- Gradle Wrapper (`./gradlew` / `.\gradlew.bat`)

### Common Commands

```bash
# Run all unit tests and generate JaCoCo XML/HTML coverage reports
./gradlew test

# Build JARs, sources/javadoc JARs, and verify Javadoc compilation
./gradlew jar javadoc

# Publish all three modules to the local Maven repository (~/.m2/repository)
./gradlew publishToMavenLocal
```

### Included Application Tasks

```bash
./gradlew FaceDetectApp
./gradlew GenerateObjJpg
./gradlew Balade1
./gradlew Voronoi
./gradlew RunPerceptronAndCharacterClassifiers
```

---

## Security & Operations Notes

- **XML & Archive Loading**: [`DataModel`](empty3-core/src/main/java/one/empty3/gui/DataModel.java) enforces `XMLConstants.FEATURE_SECURE_PROCESSING` (disabling external DTDs/entities to prevent XXE), restricts reflective class loading to an explicit allowlist, and guards ZIP entry extraction against path traversal (Zip Slip).
- **Binary Deserialization**: [`Loader`](empty3-core/src/main/java/one/empty3/library/core/script/Loader.java) and [`ModeleIO`](empty3-core/src/main/java/one/empty3/library/core/script/ModeleIO.java) apply `Loader.createSceneInputFilter()` (`ObjectInputFilter`) when reading serialized `.bmoo`/`.bmood`/`.bin` scenes.
- **Logging**: Library classes log through SLF4J (`org.slf4j.Logger`); supply an SLF4J binding such as `slf4j-simple` or `logback-classic` at runtime in your application.

---

## License

Licensed under the **Apache License, Version 2.0**. See [LICENSE](LICENSE) and [NOTICE](NOTICE) for details.
