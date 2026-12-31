# empty3-library-mp

**3D software rendering engine, parametric modeling, image feature extraction, and algebraic expression evaluator for Java & Kotlin.**

`empty3-library-mp` is a modular JVM library targeting **Java 21 LTS** bytecode (compiled with a JDK 25 toolchain and Kotlin `2.4.10`) under the **Apache License 2.0**.

---

## Architecture: 1 Monolithic Module → 3 Focused Modules

Previously, all rendering code, image-processing pipelines, desktop Swing/JOGL utilities, and Google Cloud/Firebase sample apps lived in a single artifact. That forced any consumer of the 3D engine to pull in heavy transitive dependencies (JOGL, Google Cloud SDK, Firebase Admin, Netty, gRPC, MiGLayout).

Starting with **`2027.1.1`**, the codebase is split into **three Gradle & JPMS subprojects** under group `one.empty3`:

```text
empty3-core  (no JOGL runtime requirement, no Google Cloud/Firebase)
   ▲
   ├── empty3-feature  (depends on empty3-core; adds 2D image matrices & filters)
   │
   └── empty3-apps     (depends on empty3-core + empty3-feature; adds JOGL, Cloud, Swing/UI demos)
```

| Module | Artifact | JPMS Module | Purpose |
| :--- | :--- | :--- | :--- |
| `:empty3-core` | `one.empty3:empty3-core:2027.1.1` | `empty3.core` | Core 3D geometry (`Point3D`, `Matrix33`, `Representable`, `Scene`, `Camera`), parametric curves & surfaces, `ZBufferImpl` software rasterizer, OBJ/STL import & export, `AlgebraicTree` math parser, and `DataModel`/`Loader` persistence. |
| `:empty3-feature` | `one.empty3:empty3-feature:2027.1.1` | `empty3.feature` | 2D image matrices (`PixM`, `M`, `M3`, `GMatrix`), filters, gradient/edge extraction, polygon rasterization (`PolygonRasterizer`), growth/L-systems, and feature classifiers. |
| `:empty3-apps` | `one.empty3:empty3-apps:2027.1.1` | `empty3.apps` | Sample applications, interactive 3D pose/mesh demos, JOGL integrations, and Cloud/FaceDetect tools. |

### Migrating from Previous Single-Module Releases
- If you only need 3D modeling, software rendering, OBJ/STL I/O, or `AlgebraicTree`, depend solely on `one.empty3:empty3-core:2027.1.1`.
- If you also use `PixM`, filters, or image feature extraction, add `one.empty3:empty3-feature:2027.1.1`.
- If you run the JOGL/Swing/Google Cloud demo applications, depend on `one.empty3:empty3-apps:2027.1.1`.
- Note for `empty3-apps`: `empty3.core` and `empty3.feature` no longer require JOGL or Google Cloud at runtime; `ModelLoaderOBJ` loads E3 models without JOGL on the classpath, and `FaceDetectApp` initializes GCP `Storage` lazily.

---

## Installation

### Gradle (Kotlin / Groovy DSL)

```groovy
dependencies {
    implementation 'one.empty3:empty3-core:2027.1.1'
    // Optional image feature extraction & filtering:
    implementation 'one.empty3:empty3-feature:2027.1.1'
    // Optional demo applications, JOGL, and Google Cloud integrations:
    // implementation 'one.empty3:empty3-apps:2027.1.1'
}
```

### Maven

```xml
<dependency>
    <groupId>one.empty3</groupId>
    <artifactId>empty3-core</artifactId>
    <version>2027.1.1</version>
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

## Building, Testing, and Publishing

### Prerequisites
- JDK 25 (configured via Gradle Java Toolchain; emits Java 21 bytecode)
- Gradle Wrapper (`./gradlew` / `gradlew.bat`)

### Common Commands

```bash
# Run all unit tests and generate JaCoCo XML/HTML coverage reports
./gradlew test

# Build JARs, sources/javadoc JARs, and verify Javadoc compilation
./gradlew jar javadoc

# Publish all three modules to the local Maven repository (~/.m2/repository)
./gradlew publishToMavenLocal

# Stage artifacts for Maven Central and validate JReleaser configuration
./gradlew check publish jreleaserConfig
```

On Windows, [release.bat](release.bat) automates `clean`, `check publish`, `jreleaserConfig`, and `jreleaserDeploy` to publish all three modules to Maven Central (`central.sonatype.com`).

### Included Application Tasks

```bash
./gradlew FaceDetectApp
./gradlew GenerateObjJpg
./gradlew Balade1
./gradlew Voronoi
./gradlew RunPerceptronAndCharacterClassifiers
```

---

## Key Improvements in 2027.1.1

- **Modularization & Layering**: Clean split into `empty3-core`, `empty3-feature`, and `empty3-apps` with explicit `module-info.java` descriptors and decoupled animation/rasterizer helpers (`Move`, `MoveCollection`, `Path`, `PolygonRasterizer`).
- **Geometry, Matrix & Serialization Fixes**: Symmetric `NaN`-safe `Point3D.equals`, null-safe `Point3D.toLongString()`, defensive `Matrix33` constructors, lazy `Representable.vectors` initialization with XML cycle guard, `ITexture.COLOR_ROT_180` fix, `M`/`GMatrix`/`M3` matrix fixes, and `Serializable` support across `ITexture`, `DeformMap`, `GTime`, `Render`, and `StructureMatrixListener`.
- **Security & Reliability Hardening**:
  - [`DataModel`](empty3-core/src/main/java/one/empty3/gui/DataModel.java): Enables `XMLConstants.FEATURE_SECURE_PROCESSING` (disabling external DTDs/entities to block XXE), enforces a reflective class allowlist (`resolveAllowedClass`), and prevents cross-platform Zip Slip traversal in `getEntry`.
  - [`Loader`](empty3-core/src/main/java/one/empty3/library/core/script/Loader.java) & [`ModeleIO`](empty3-core/src/main/java/one/empty3/library/core/script/ModeleIO.java): Apply `Loader.createSceneInputFilter()` (`ObjectInputFilter`) when deserializing `.bmoo`/`.bmood`/`.bin` scenes.
  - **No `System.exit` in library code**: Replaced JVM-terminating calls in `StringAnalyzer2`, `Distance`, `GradientFilter`, and `Main2` with explicit exceptions; migrated core diagnostics to SLF4J (`org.slf4j.Logger`).
- **CI, Coverage & Packaging**: GitHub Actions CI workflow ([.github/workflows/ci.yml](.github/workflows/ci.yml)), JaCoCo (`0.8.14`) XML/HTML reports, strict JReleaser `pomchecker` (`failOnError = true`), and cleaned [NOTICE](NOTICE) packaged into every module's `META-INF/NOTICE`.

---

## License

Licensed under the **Apache License, Version 2.0**. See [LICENSE](LICENSE) and [NOTICE](NOTICE) for details.
