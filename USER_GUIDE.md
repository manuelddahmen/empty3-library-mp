# User Guide — empty3-library-mp

This guide covers building with `empty3-library-mp`, constructing 3D scenes, rendering with `ZBufferImpl`, exporting geometry, processing images with `empty3-feature`, and working safely with serialization and XML scene files.

---

## 1. Architecture & Modules

| Module | JPMS Module Name | Key Packages |
| :--- | :--- | :--- |
| `:empty3-core` | `empty3.core` | `one.empty3.library`, `one.empty3.library.core.nurbs`, `one.empty3.library.core.export`, `one.empty3.library1.tree`, `one.empty3.gui` |
| `:empty3-feature` | `empty3.feature` | `one.empty3.feature`, `one.empty3.feature.model`, `one.empty3.feature.shape` |
| `:empty3-apps` | `empty3.apps` | `one.empty3.apps.*`, `one.empty3.tests.*` |

All modules compile against a JDK 25 toolchain and target **Java 21** bytecode (`options.release = 21`, Kotlin `jvmTarget = "21"`).

---

## 2. Building & Verification

```bash
# Run tests across all subprojects and generate JaCoCo reports
./gradlew test

# Build libraries and verify Javadoc across all modules
./gradlew jar javadoc

# Install artifacts locally to ~/.m2/repository
./gradlew publishToMavenLocal
```

Test and coverage reports are written per module under:
- `*/build/reports/tests/test/index.html`
- `*/build/reports/jacoco/test/html/index.html`
- `*/build/reports/jacoco/test/jacocoTestReport.xml`

---

## 3. Core 3D Scene & Rendering (`empty3-core`)

### Creating a Scene and Camera

Use `Point3D.X`, `Point3D.Y`, `Point3D.Z`, and `Point3D.O0` for basis axes and origin vectors:

```java
Scene scene = new Scene();
Camera camera = new Camera(
        new Point3D(0.0, 0.0, -10.0), // eye position
        Point3D.O0,                   // look-at target
        Point3D.Y                     // up vector
);
camera.angleXY(Math.PI / 3, Math.PI / 3);
scene.cameraActive(camera);
```

### Adding Geometry & Textures

All scene objects extend `Representable`:
- **Primitives**: `Sphere`, `Polygon`, `TRI`, `Cube`, `Tubulaire`, `Plane3D`
- **Parametric curves & surfaces**: `ParametricCurve`, `ParametricSurface`, `BSpline`, `SurfaceParametricPolygonal`
- **Textures**: `ColorTexture`, `ImageTexture`, `ITexture`

```java
Polygon quad = new Polygon(new Point3D[]{
        new Point3D(-2.0, -2.0, 0.0),
        new Point3D(2.0, -2.0, 0.0),
        new Point3D(2.0, 2.0, 0.0),
        new Point3D(-2.0, 2.0, 0.0)
}, new ColorTexture(0xFFFF0000));
scene.add(quad);
```

### Software Rendering with `ZBufferImpl`

`ZBufferFactory.newInstance(width, height)` or `new ZBufferImpl(width, height)` creates an isolated rasterizer instance (prefer `newInstance` over the static `instance(...)` cache in concurrent or multi-scene code):

```java
ZBufferImpl z = ZBufferFactory.newInstance(800, 600);
z.scene(scene);
z.draw();
Image frame = z.image();
```

### Exporting Geometry (`OBJ` / `STL`)

```java
ObjExport.save(new File("scene.obj"), scene, true);
STLExport.save(new File("scene.stl"), scene, true);
```

---

## 4. Algebraic Expressions (`AlgebraicTree`)

`one.empty3.library1.tree.AlgebraicTree` parses and evaluates symbolic mathematical expressions with parameters:

```java
AlgebraicTree tree = new AlgebraicTree("sin(x) + 2 * y");
tree.construct();
// Bind variables and evaluate
```

---

## 5. Image & Matrix Feature Processing (`empty3-feature`)

- `PixM`: Multi-channel (`[0..1]` double) image matrix supporting normalized pixel access, filters, gradients, and conversions to/from `Image`.
- `M` & `GMatrix`: 2D floating-point matrix abstractions supporting element-wise operations, transpose (`tild()`), trace (`diagonalSum()` / `trace()`), matrix multiplication (`dot(...)`), and `getComponent` / `setComponent`.

---

## 6. Security & Serialization Best Practices

1. **Binary Scene Files**: `Loader.loadBin(File)` and `ModeleIO.charger(Scene, File)` automatically attach `Loader.createSceneInputFilter()`, allowing `one.empty3.*` types and safe JDK value/collection classes while rejecting arbitrary gadget classes and overly deep object graphs.
2. **XML & ZIP Model Loading**: `DataModel` disables external DTDs/entities (`XMLConstants.FEATURE_SECURE_PROCESSING`), validates reflective class names against an allowlist (`resolveAllowedClass`), and rejects ZIP paths containing `..`, leading `/` or `\`, or OS-absolute prefixes.
3. **Exception Handling**: Library components propagate exceptions (`IllegalArgumentException`, `IOException`, etc.) and log diagnostics via SLF4J rather than terminating the host JVM.

---

## 7. Running Sample Applications (`empty3-apps`)

Gradle tasks declared in the root `build.gradle`:

```bash
./gradlew FaceDetectApp
./gradlew GenerateObjJpg
./gradlew Balade1
./gradlew Voronoi
./gradlew RunPerceptronAndCharacterClassifiers
```

Wait-free headless verification of core rendering and exports can be run anytime with:

```bash
./gradlew test
```
