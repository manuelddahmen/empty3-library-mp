# Changelog

## [2027.1.1]

### Breaking / Architectural Changes (1 Module → 3 Modules)
- **Split monolithic project into three Gradle & JPMS modules** under `one.empty3` (`2027.1.1`):
  - **`empty3-core`** (`module empty3.core`): Core 3D geometry, parametric curves/surfaces, `ZBufferImpl` software rasterizer, OBJ/STL import & export, `AlgebraicTree`, and scene persistence (`Loader`, `ModeleIO`, `DataModel`), without runtime JOGL or Google Cloud dependencies.
  - **`empty3-feature`** (`module empty3.feature`): 2D image matrices (`PixM`, `M`, `M3`, `GMatrix`), filters, gradient/edge extraction, polygon rasterization (`PolygonRasterizer`), and neural/feature classifiers (depends on `empty3-core`).
  - **`empty3-apps`** (`module empty3.apps`): Interactive demos, JOGL integrations, and Google Cloud/Firebase/FaceDetect apps (depends on `empty3-core` and `empty3-feature`), isolating heavy app-only BOMs and transitive dependencies away from library consumers.
- **Layering & decoupling**: Moved animation helpers (`Move`, `MoveCollection`, `Path`) into `empty3-core`, extracted `PolygonRasterizer` into `empty3-feature`, deferred GCP `Storage` initialization in `FaceDetectApp`, and decoupled `ModelLoaderOBJ.LoadModelE3` from runtime JOGL presence.

### Added
- **Build & Target Platform**: Configured JDK 25 toolchain emitting Java 21 LTS bytecode (`options.release = 21`, Kotlin `jvmTarget = "21"`, Kotlin `2.4.10`) and Gradle `9.9.x` wrapper.
- **CI, Coverage & Release Tooling**: Added GitHub Actions workflow (`.github/workflows/ci.yml`) running `./gradlew test jar javadoc publishToMavenLocal` with test and JaCoCo (`0.8.14`) report artifacts; enabled strict JReleaser `pomchecker` (`failOnError = true`), resolved optional `signing.publicKey`, removed stale hardcoded `deploymentId`, fixed `empty3-apps/build.gradle` BOM/constraint typos (`libraries-bom:26.39.0`), and hardened `release.bat` (`gradlew.bat`, fail-fast `|| exit /b 1`, `jreleaserDeploy`) to stage and deploy all 3 modules to Maven Central.
- **Automated Hardening & Regression Tests**: Added `LayeringDecouplingTest`, `Phase3HardeningTest`, `DataModelSecurityTest`, `Phase3FeatureMatrixTest`, `PolygonRasterizerTest`, `FaceDetectAppTest`, and expanded `VisualRegressionAndExportTest` (OBJ/STL export assertions and deterministic 120x120 golden-scene `ZBufferImpl` pixel comparisons).

### Changed
- **Core Geometry & Rendering Fixes (`empty3-core`)**: Fixed `Point3D.equals` symmetry and NaN handling, `Point3D.toLongString()` null-texture guard, `Matrix33` constructor defensive copies and validation, lazy `Representable.vectors` initialization and XML cycle guard, `Representable.getVectZ()`, `ITexture.COLOR_ROT_180` transform, and `Sphere` vector access/null guard.
- **Image & Matrix Fixes (`empty3-feature`)**: Fixed `M` and `GMatrix` (`getComponent`/`setComponent`, `plus`, `tild`, `diagonalSum`, `trace` infinite recursion, `dot`, `op`), and `M3` (`columnIn >= 0` bounds check).
- **Serialization & Logging**: Added `java.io.Serializable` to `ITexture`, `DeformMap`, `GTime`, `Render`, and `StructureMatrixListener`; migrated core/loader/data-model diagnostics to SLF4J and try-with-resources.
- **Documentation & Licensing**: Rewrote `README.md`, `USER_GUIDE.md`, and `NOTICE` (clean Apache-2.0 attribution and per-module third-party summary packaged into `META-INF/NOTICE`).

### Security
- **Binary Deserialization Filtering**: Added `Loader.createSceneInputFilter()` (`ObjectInputFilter`) to `Loader.loadBin(File)` and `ModeleIO.charger(Scene, File)`.
- **XXE, Reflective Instantiation & Zip Slip Hardening**: Enabled `XMLConstants.FEATURE_SECURE_PROCESSING` (disabling external DTDs/entities), enforced `DataModel.resolveAllowedClass(...)` allowlisting, and added cross-platform Zip Slip path validation in `DataModel.getEntry(...)`.
- **Removed Library `System.exit` Calls**: Replaced JVM-terminating calls in `StringAnalyzer2`, `Distance`, `GradientFilter`, and `Main2` with explicit exceptions (`IllegalArgumentException` / `IOException`).

---

## Historical Commit Log

f36d4df Version 2026.11.1
b9d3e92 Version 2026.11.1
c957971 Small JFrame for calculator: Update ScriptEditorFrame
6783585 Small JFrame for calculator: Update ScriptEditorFrame
0b6371b Small JFrame for calculator: Update ScriptEditorFrame
446f627 CTry with Gemini finished with ChatGPT. step #1 All tests passed,
83cc8a9 CTry with Gemini step #1 3 tests fails for multiargs functions
86a47bd Cancel: Update TreeTreeNode. 2 tests fails.
8b6e328 Cancel
6790310 Summary of Changes:
1.
AlgebraicTree.java: Enhanced addFunction to support user-defined functions in addition to built-in Math functions.
2.
TreeTreeNode.java:
◦
Fixed 1-letter user-defined function name recognition (e.g., f).
◦
Added getMainAlgebraicTree() traversal to correctly resolve user-defined functions and parameters from the parent tree context.
3.
VariableTreeNodeType.java: Added defensive null checks for parametersValuesVecComputed.
4.
ListInstructions.java: Captured and stored lastResultVec during instruction evaluation to correctly return results for user-defined function evaluations.
7cea90d Summary of Changes:
1.
AlgebraicTree.java: Enhanced addFunction to support user-defined functions in addition to built-in Math functions.
2.
TreeTreeNode.java:
◦
Fixed 1-letter user-defined function name recognition (e.g., f).
◦
Added getMainAlgebraicTree() traversal to correctly resolve user-defined functions and parameters from the parent tree context.
3.
VariableTreeNodeType.java: Added defensive null checks for parametersValuesVecComputed.
4.
ListInstructions.java: Captured and stored lastResultVec during instruction evaluation to correctly return results for user-defined function evaluations.
54a4ebe Summary of Changes:
1.
AlgebraicTree.java: Enhanced addFunction to support user-defined functions in addition to built-in Math functions.
2.
TreeTreeNode.java:
◦
Fixed 1-letter user-defined function name recognition (e.g., f).
◦
Added getMainAlgebraicTree() traversal to correctly resolve user-defined functions and parameters from the parent tree context.
3.
VariableTreeNodeType.java: Added defensive null checks for parametersValuesVecComputed.
4.
ListInstructions.java: Captured and stored lastResultVec during instruction evaluation to correctly return results for user-defined function evaluations.
dbec5bd Summary of Changes:
1.
AlgebraicTree.java: Enhanced addFunction to support user-defined functions in addition to built-in Math functions.
2.
TreeTreeNode.java:
◦
Fixed 1-letter user-defined function name recognition (e.g., f).
◦
Added getMainAlgebraicTree() traversal to correctly resolve user-defined functions and parameters from the parent tree context.
3.
VariableTreeNodeType.java: Added defensive null checks for parametersValuesVecComputed.
4.
ListInstructions.java: Captured and stored lastResultVec during instruction evaluation to correctly return results for user-defined function evaluations.
1057c35 AlgebraicTree: Simplify formulas, derivatives, and simplify expressions + integrate with new formula handling : integrals + functions.
59ba09c AlgebraicTree: Simplify formulas, derivatives, and simplify expressions + integrate with new formula handling : integrals.
7e2b9be AlgebraicTree: Simplify formulas, derivatives, and simplify expressions
7a8f9be Try to make a game.
4f80b52 Try to make a game.
183881f Check for licenses' compatibility
50ced8c Check for licenses' compatibility
b29c27c Check for licenses' compatibility
c1cc80f Check for licenses' compatibility
923c77d def versionName = "2026.10.10"
def moduleName = 'empty3_library_mp'
9cdda4e Updates E3Model OBJ Rendering -> better perfs, better and clean code (helped with ChatGpt)
ea5ac70 Updates E3Model OBJ Rendering -> better perfs, better and clean code (helped with ChatGpt)
2cb3a11 Updates E3Model OBJ Rendering -> better perfs, better and clean code (helped with ChatGpt)
24fad19 Updates E3Model OBJ Rendering -> better perfs, better and clean code (helped with ChatGpt)
18b889d Updates E3Model OBJ Rendering
77d198a Updates E3Model OBJ Rendering
be9fdfe Fix bugs.
Improve perfs.
Version : 2026.9.19
JVM 25
Kotlin 2.4.10
14bed01 Bugged in Box.
7a25f98 Bugged in Box.
c9469d6 Before debugging Box.
d80f4a7 2026.8.31: Fix z-buffer calculation and add polygon drawing optimization.
BUT DOESn't WORK
Sphere reparation OK.
54fc0b3 2026.8.31: Fix z-buffer calculation and add polygon drawing optimization.
BUT DOESn't WORK
Sphere reparation OK.
bf0b335 2026.8.31: Fix z-buffer calculation and add polygon drawing optimization.
BUT DOESn't WORK
fab2929 Try to update on : "Good drawing. Time consuming." Restored. Problem with large shapes (Box)
b607714 Try to update on : "Good drawing. Time consuming." Restored. Problem with large shapes (Box)
d4a29cd Try to update on : "Good drawing. Time consuming."
292a284 Good drawing. Time consuming.
8de972f def JAVA_VERSION = 21
def versionName = "2026.8.28"

Correct polygons drawing.
0a7b05a def JAVA_VERSION = 21
def versionName = "2026.8.28"

Correct polygons drawing.
fdeaa46 def JAVA_VERSION = 21
def versionName = "2026.8.28"

Correct polygons drawing.
410698f def JAVA_VERSION = 21
def versionName = "2026.8.28"

Correct polygons drawing.
44ff529 def JAVA_VERSION = 21
def versionName = "2026.8.28"

Correct polygons drawing.
3811caf def JAVA_VERSION = 21
def versionName = "2026.8.28"

Correct polygons drawing.
de2f7af Version 2026.8.26-1 correct Y axis calculation
507da68 Version 2026.8.26-1 correct Y axis calculation
8a82ffc Version 2026.8.26-1 correct Y axis calculation
e80bd56 Version 2026.8.26-1 correct Y axis calculation
b3f54da Version 2026.8.26-1 correct Y axis calculation
0fdab49 Merge remote-tracking branch 'refs/remotes/origin/master' into Morphing

# Conflicts:
#	build.gradle
702786c Version 2026.8.26-1 correct Y axis calculation
47f75e0 def versionName = "2026.7.30"
c2730f0 def versionName = "2026.7.30"
87e9fa6 def versionName = "2026.7.30"
73881e5 def versionName = "2026.7.30"
3eed32e Réintégrer les TestObjet depuis empty3-library-3d
e6df6da Merge remote-tracking branch 'origin/Morphing' into Morphing

# Conflicts:
#	src/main/java/one/empty3/library/tests/lucrece_rain/Sunset.java
#	src/main/java/one/empty3/library/tests/test4/Balade.java
#	src/main/java/one/empty3/library/tests/test4/Balade1.java
#	src/main/java/one/empty3/library/tests/test4/Paysage.java
#	src/main/java/one/empty3/library/tests/tests2/TestSphere/TestSphere.java
#	src/main/java/one/empty3/library/tests/tests2/ballecouleur/TestBalleCouleur001.java
#	src/main/java/one/empty3/library/tests/tests2/rotation/TestRotationsObjets.java
6bd62f9 Réintégrer les TestObjet depuis empty3-library-3d
2f8b873 Réintégrer les TestObjet depuis empty3-library-3d
23c51d9 Réintégrer les TestObjet depuis empty3-library-3d
34b2b3c Fixed : squares rendered as square.
c459352 Fixed : squares rendered as square.
8d881b0 Create TestAxesSpheres.java
ae026ed Fixed : squares rendered as square.
a5d0b06 Fixed : squares rendered as square.
a6e7748 Fixed : squares rendered as square.
2369fae Save as .png : transparency solved.
27a74b1 Save as png : transparent
1ad933f Save as png : transparent
46b59c1 Release 2026.6.6
0a73c6b Commit last version
fdb7c9c Commit last version
fe3a166 Release 2026.6.6
4d4fd38 Release 2026.4.26-25
e7c213b Release 2026.4.26-25
57fb852 Release 2026.4.26-25
de78ff3 Release 2026.4.26-25
2154658 adds samples from new agent
28de2c8 adds samples from new agent
57cdabc adds samples from new agent
69dc5f3 adds samples from new agent
a780586 adds samples from new agent
beebc28 adds samples from new agent
86f06fb adds samples from new agent
50b9e0f adds samples from new agent
c09b91c adds samples from new agent
6ef3767 adds samples from new agent
a81c4de adds samples from new agent
a7dbe2a adds samples from new agent
eb09fcb adds samples from new agent
057d06f adds samples from new agent
d227ac4 adds samples from new agent
1312fa5 adds samples from new agent
5f32fa0 adds samples from new agent
b409a66 Add detect text String from Image image
3e6181f Add detect text String from Image image
ee0528f next include kotlin
01ec3c4 Update copyright
d90bb19 Update copyright
7e7699e Version 2026.1.12
cef870d Version 2026.1.12
7c701b2 Version 2026.1.7
4b2f92d Version 2025.12.28-1
355ef65 Creates T3D (FS :-) )
Tube (cylindre à âme courbe et sculptée par une image en niveauc de gris (0-255)
2220bf2 Creates T3D (FS :-) )
Tube (cylindre à âme courbe et sculptée par une image en niveauc de gris (0-255)
d6559a6 Creates T3D (FS :-) )
Tube (cylindre à âme courbe et sculptée par une image en niveauc de gris (0-255)
9b0649d Creates T3D (FS :-) )
Tube (cylindre à âme courbe et sculptée par une image en niveauc de gris (0-255)
124ec0c Creates T3D (FS :-) )
Tube (cylindre à âme courbe et sculptée par une image en niveauc de gris (0-255)
948caf1 Creates T3D (FS :-) )
Tube (cylindre à âme courbe et sculptée par une image en niveauc de gris (0-255)
aec2187 Update copyright
60944e4 Version 2025.11.1 (with modules, not published yet)
8a83257 Version 2025.11.1 (with modules, not published yet)
67aa220 Version 2025.11.1 (with modules, not published yet)
f6d7486 Version 2025.10.26
49a6f2a Version 2025.10.20
6c5f9d5 Version 2025.10.20
4b1116a one\empty3\empty3-library-mp\2025.9.2
be354e5 one\empty3\empty3-library-mp\2025.9.2
6b9dcb8 one\empty3\empty3-library-mp\2025.9.2
1a9d035 one\empty3\empty3-library-mp\2025.9.2
5206450 one\empty3\empty3-library-mp\2025.9.2
52b6f37 one\empty3\empty3-library-mp\2025.9.2
462b47a Merge remote-tracking branch 'origin/Morphing' into Morphing
4a2bd1d CHANGES:
facedetect video: moved to
        "one.empty3:motion-weaver-cloud-run-movie-generator"
        license = 'Apache-2.0'
        authors = ['Manuel D DAHMEN']
8dfe44f Update FaceDetectAppHttp.java: set maxFaces 100
51d8d0d CHANGES:
facedetect video: moved to
        "one.empty3:motion-weaver-cloud-run-movie-generator"
        license = 'Apache-2.0'
        authors = ['Manuel D DAHMEN']
73a651f CHANGES:
facedetect video: moved to
        "one.empty3:motion-weaver-cloud-run-movie-generator"
        license = 'Apache-2.0'
        authors = ['Manuel D DAHMEN']
462b5c5 Attach images ok.
1440a20 Attach images ok.
21a1d96 Attach images ok.
b20126a Attach images ok.
480ddcd Attach images ok.
028c72e Attach images ok.
89cb314 Attach images ok.-1
10440ac Merge remote-tracking branch 'origin/Morphing' into Morphing

# Conflicts:
#	src/main/java/one/empty3/apps/facedetect/video/MovieGenerator2.java
825283a Attach images ok.-1
00d9995 Create app.yaml
dc3eb2b Update MovieGenerator2.java
bb4c901 Attach images ok.-1
00aaa0b Progressing. Version 0.1
+.exe (made with jpackage.exe on Windows see jpackage.videoeffects.bat modifications for other platforms.
0604ccd First draft. Progressing.
6834162 First draft. Progressing.
f963816 First draft. Progressing.
d6cc35b First draft. Progressing.
3600345 First draft. Progressing.
4310633 First draft. Progressing.
5c163b8 First draft. Progressing.
66526f6 Code completed. First draft. Progressing.
eae186f Code completed. First draft. Progressing.
688a094 Code completed. First draft. Progressing.
df10068 Code completed. First draft. Progressing.
214eab4 Code completed. First draft.
2889761 Code complmted. First draft.
0e94e08 Code complmted. First draft.
e6eb27b Code complmted. First draft.
1ca764c Code complmted. First draft.
f09407b Code complmted. First draft.
ec59485 Code complmted. First draft.
63a08a1 Code complmted. First draft.
4eba834 Code complmted. First draft.
34aec16 Code complmted. First draft.
fb32b34 Code complmted. First draft.
710ce54 Code complmted. First draft.
7dfc652 Code complmted. First draft.
3e1496f Code complmted. First draft.
b6e7531 Code complmted. First draft.
d69cc2b Code complmted. First draft.
843c9fb Code complmted. First draft.
da49379 Code complmted. First draft.
600c802 Code complmted. First draft.
39267af Code complmted. First draft.
d926239 Code complmted. First draft.
d2f10cd Code complmted. First draft.
cc6b29d Code complmted. First draft.
7a07eda Code complmted. First draft.
9fc067e Code complmted. First draft.
ee8de2f Code complmted. First draft.
4321d24 Code complmted. First draft.
850c21c Code complmted. First draft.
882b792 Code complmted. First draft.
748d091 Code complmted. First draft.
74e0bd1 Code complmted. First draft.
08ae652 Code complmted. First draft.
122cf24 Code complmted. First draft.
7454c5a Code complmted. First draft.
27d4396 Code complmted. First draft.
4505057 TMP
b3e052b SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d8ea89f SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5fcf21b SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5a99a14 SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4ceb081 SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
02b5798 SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fde2e6c SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4f3c7f3 SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
dbc6a61 SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a27421f SUMMER EDITION 2025 Alpha
2025.7.12

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7cd7c8e SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2d410c7 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1c8d799 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
db61bb4 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c2aea42 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
48e7b29 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a4208e2 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6cd269e SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f3712fc SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
db66814 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2b7eb13 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6afb8bb SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
46ea9ab SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
850256d SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f51f68b SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
05aba9a SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b6f7ca0 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
39f15e6 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8e802a9 SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7f243ba SUMMER EDITION 2025 Alpha
2025.6.29

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
bc7bc38 SUMMER EDITION 2025 Alpha
2025.6.22

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f920ebe SUMMER EDITION 2025 Alpha
2025.6.22

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0490adf SUMMER EDITION 2025 Alpha
2025.6.22

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a38d8c1 SUMMER EDITION 2025 Alpha

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0e3e350 Seringue et tubes

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
446f5e9 Seringue et tubes

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
813cf3a Seringue et tubes

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
60a8113 Seringue et tubes

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
88d19e5 Seringue et tubes

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
71b5cad Seringue et tubes

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c0e6fa0 Seringue et tubes

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b53f849 Exception in thread "Thread-0" java.lang.OutOfMemoryError: Java heap space: failed reallocation of scalar replaced objects

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e9343f7 Copy float[] optimized array[][][] for imageAB
Stable (?) with JVM 21 and Kotlin 2.0.0
Repair ZBufferImpl : TRY#1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
57ec323 Copy float[] optimized array[][][] for imageAB
Stable (?) with JVM 21 and Kotlin 2.0.0
Repair ZBufferImpl : TRY#1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
af1f8fd Copy float[] optimized array[][][] for imageAB

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
07ed177 Copy float[] optimized array[][][] for imageAB

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f556ce0 Copy float[] optimized array[][][] for imageAB

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c0cfc88 Copy float[] optimized array[][][] for imageAB

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
72d102f Copy float[] optimized array[][][] for imageAB

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8283e6a Copy float[] optimized array[][][] for imageAB

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1fd3c6f New gemini improved ConvexHull

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e3b1ffe New gemini improved ConvexHull

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e0f5dd7 New gemini improved ConvexHull

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0e97446 New gemini improved ConvexHull

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e8fc401 Fixed: Dimension is in java.awt replaced.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
19a9bfd Fixed: Dimension is in java.awt replaced.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e314c54 Fixed: Dimension is in java.awt replaced.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d5eec9a Fixed: Dimension is in java.awt replaced.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
54a1fd3 Fixed: Dimension is in java.awt replaced.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ca112a9 black image in Android app. Next: try to replace all Color.getRGB by Color.getRgb
Roll back: putting all color.getRgb to color.getRGB()

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b177ec4 black image in Android app. Next: try to replace all Color.getRGB by Color.getRgb
Roll back: putting all color.getRgb to color.getRGB()

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a2e4986 black image in Android app. Next: try to replace all Color.getRGB by Color.getRgb

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
27b5eae still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2
2025.4.9 seems ok.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1f2a9ae still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2
2025.4.9 seems ok.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2c8ce01 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2
2025.4.9 seems ok.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
cd302f8 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9019560 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
dbf4359 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
72b9150 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fced769 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3edf0ab still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
92eaa0d still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*
2025.4.4-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
812710b still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"
private -> Public in Distance*

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
de54535 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1f634db still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c166bfe still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1b61bb1 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a30a692 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1ef1874 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a8070e3 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry-1"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3109d0a still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8a9930c still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ed4bd1e still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
88b21e8 still needs developments
Black -> White (ImageTexture)
2025.3.28
Version "Blueberry"

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fde1b80 still needs developments
Black -> White (ImageTexture)
2025.3.28

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
729bff7 still needs developments
Black -> White (ImageTexture)
2024.3.28

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
634bb76 still needs developments
Black -> White (ImageTexture)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
67bb592 still needs developments
Black -> White (ImageTexture)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fca45b1 still needs developments
Black -> White (ImageTexture)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
91a4669 still needs developments

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
46c79a9 still needs developments

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
75a442d still needs developments

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
df69857 still needs developments

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b9a1926 still needs developments

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3430e4d still needs developments

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9e27a54 still needs developments

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3175728 2025.3.14
Added: FacDetectApp
si+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
cf637e2 2025.3.14
Added: FacDetectApp
si+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3d55ee7 2025.3.14
Added: FacDetectApp
si+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5f30b5f 2025.3.14
Added: FacDetectApp
si+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5e8f2e8 2025.3.14
Added: FacDetectApp
si+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ac49e1b 2025.3.14
Added: FacDetectApp
si

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f640b0f 2025.3.14
Added: FacDetectApp
si

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1446c03 2025.3.14
Added: FacDetectApp
si

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4e76b0f 2025.3.14
Added: FacDetectApp
si

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b33e41b 2025.3.14
Added: FaceDetectApp

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
42f4da5 2025.3.14
Added: FacDetectApp
si

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
cf7e06a 2025.3.14
Added: FacDetectApp
si

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3b2e501 2025.2.15-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
503dace 2025.1.28

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
94cebd3 2025.1.28

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
784f38b 2025.1.22-2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
709ef85 2025.1.26-1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e77974c Images desktop
2025-1-22

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
081e866 Images desktop
2025-1-22

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
02d99f0 commit
919fca1 Changed E3Model for model placement on scene.
(getOrig, getVecX, getVecY, getVecZ)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e270245 Changed E3Model for model placement on scene.
(getOrig, getVecX, getVecY, getVecZ)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
82e7c46 Changed E3Model for model placement on scene.
(getOrig, getVecX, getVecY, getVecZ)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
da76375 Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem
Error : set(int,int,double) changes compNo

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
83deb57 Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem
Error : set(int,int,double) changes compNo

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a85f2e9 Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2231c1b Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0bcf84a Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ae8b266 Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
203081d Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d56a9f6 Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
06f8d98 Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a4fd731 Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
74c5f5a Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
93d7b50 Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
73c103b Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
58c943a Retrieved from github
Build successful 2024.11.24-3
Color.WHITE, Color.BLACK problem

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e5d130f Retrieved from github
Build successful 2024.11.24
c6bcbc1 Retrieved from github
Build successful 2024.11.24
d5d106c Retrieved from github
Build successful 2024.11.8
9a583a9 Retrieved from github
c44c59c Try to make the lib mutliplatform.
c1486e3 Try to make the lib mutliplatform.
d8a4a23 Correction of StringAnalyzer3 and TestStringAnalyzer9: 2-1/10 (2/10 <- soft revert)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
db6d4b0 Correction of StringAnalyzer3 and TestStringAnalyzer9: 2-1/10 (2/10 <- soft revert)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b761160 Correction of StringAnalyzer3 and TestStringAnalyzer9: 2-1/10 (2/10 <- soft revert)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9ee933c Correction of StringAnalyzer3 and TestStringAnalyzer9: 2-1/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9b6fa16 Correction of StringAnalyzer3 and TestStringAnalyzer9: 2/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c1b516c Correction of StringAnalyzer3 and TestStringAnalyzer9: 1/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7550f47 Calculator.
Simple test on calc1.txt file. Works better.
Wish you the best with FaceDetect.gui app (type ./gradlew.bat FaceDetect.gui)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
cd7f7da Calculator.
Simple test on calc1.txt file. Works better.
Wish you the best with FaceDetect.gui app (type ./gradlew.bat FaceDetect.gui)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d8bd589 Calculator.
Simple test on calc1.txt file. Works better.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f03a7c6 Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
try fail retry

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7604d72 Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
try fail retry

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2022fc0 Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
try fail retry

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
aa0cee3 DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)
DisstanceAb=DistanceProxLinear4 :
- Matching point B neighborhood, take correspondent of A (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a4c9e0b DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)
DisstanceAb=DistanceProxLinear4 :
- Matching point B neighborhood, take correspondent of A (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
905290f DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)
DisstanceAb=DistanceProxLinear4 :
- Matching point B neighborhood, take correspondent of A (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4a71b89 DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)
DisstanceAb=DistanceProxLinear4 :
- Matching point B neighborhood, take correspondent of A (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9a19bea DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)
DisstanceAb=DistanceProxLinear4 :
- Matching point B neighborhood, take correspondent of A (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0665fe9 DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)
DisstanceAb=DistanceProxLinear4 :
- Matching point B neighborhood, take correspondent of A (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b43ad7c DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4ff4928 DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
dd7bd99 DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ee770bb DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fdc2128 DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0c04d7a DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5203825 DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
61bf45d DisstanceAb=DistanceProxLinear1 :
- Deform image along grid (image->images)
DisstanceAb=DistanceProxLinear3 :
- Deform image along grid (image->texture obj computation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
592eccb DistanceProxLinear1: spécial effet
(new it doesn't work)

DistanceProxLinear3: isolate face

2, 4: I have to work on it.

+++ Integrate with your Google Cloud API Vision +++ (local use, need to configure account, paid - non free)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1aeef7a DistanceProxLinear1: spécial effet
(new it doesn't work)

DistanceProxLinear3: isolate face

2, 4: I have to work on it.

+++ Integrate with your Google Cloud API Vision +++ (local use, need to configure account, paid - non free)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
87d9c43 DistanceProxLinear1: spécial effet
(new it doesn't work)

DistanceProxLinear3: isolate face

2, 4: I have to work on it.

+++ Integrate with your Google Cloud API Vision +++ (local use, need to configure account, paid - non free)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
290c2d4 DistanceProxLinear1: spécial effet
(new it doesn't work)

DistanceProxLinear3: isolate face

2, 4: I have to work on it.

+++ Integrate with your Google Cloud API Vision +++ (local use, need to configure account, paid - non free)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6d2f634 DistanceProxLinear1: spécial effet
(new it doesn't work)

DistanceProxLinear3: isolate face

2, 4: I have to work on it.

+++ Integrate with your Google Cloud API Vision +++ (local use, need to configure account, paid - non free)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4b0a48b DistanceProxLinear1: spécial effet
DistanceProxLinear3: isolate face
2, 4: I have to work on it.
+++ Integrate with your Google Cloud API Vision +++ (local use, need to configure account, paid - non free)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5b9b82f Morphing
Progress 1 Linear2 -> Polygons =>
mogwai.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
93e393c Morphing
Progress 1 Linear2 -> Polygons =>
mogwai.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
be1a9ea Morphing
Progress 1 Linear2 -> Polygons =>
mogwai.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e8ee5d0 Morphing
Progress 1 Linear2 -> Polygons =>
mogwai.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a8ab705 Morphing
Progress 1 Linear2 -> Polygons =>
mogwai.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e210cf9 Morphing
Progress 1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7bd520b Morphing
dfd3594 sum, avg, product function for Vectors.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
211873d sum, avg, product function for Vectors.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e87faeb sum, avg, product function for Vectors.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
79b677d Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
try fail retry

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
84a9da2 Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
try fail retry

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7df14b4 Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
try fail retry

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
28f0be9 Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
try fail retry
a813bb7 Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
6c3f65c Commit rapide.
Black rectangle for object
Model shape => add plane blender2.obj
16a110d Rerun tests, fresh local project. (delete .idea, and editor config)
Use 10G for the IDE, 6G for application.
Try to ameliorate: DistanceBezier3
0846b9b Rerun tests, fresh local project. (delete .idea, and editor config)
Use 10G for the IDE, 6G for application.
Try to ameliorate: DistanceBezier3
b3b0a93 Rerun tests, fresh local project. (delete .idea, and editor config)
Use 10G for the IDE, 6G for application.
Try to ameliorate: DistanceBezier3
658a502 Rerun tests, fresh local project. (delete .idea, and editor config)
Use 10G for the IDE, 6G for application.
Try to ameliorate: DistanceBezier3 (new method, he thinks walking)
3d35065 C'est presque ça. Serait-ce un probleme de proportions?
DistanceProxLinear1 = BLACK, not ok
DistanceProxLinear2 = ok, low resolution
DistanceProxLinear3 = WHITE, not ok

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b604cb6 C'est presque ça. Serait-ce un probleme de proportions?
DistanceProxLinear1 = BLACK, not ok
DistanceProxLinear2 = ok, low resolution
DistanceProxLinear3 = WHITE, not ok

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d644d08 C'est presque ça. Serait-ce un probleme de proportions?

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
be892ae C'est presque ça. Serait-ce un probleme de proportions?

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f9849f7 C'est presque ça. Serait-ce un probleme de proportions?

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c35f846 First result. -> image on my site or in files.
Hmm. I broke the scene, think of going on, but there are chickens here.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
38703ef First result. -> image on my site or in files.
Hmm. I broke the scene, think of going on, but there are chickens here.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6be0e79 First result. -> image on my site or in files.
Hmm. I broke the scene, think of going on, but there are chickens here.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
50874de First result. -> image on my site or in files.
Hmm. I broke the scene, think of going on, but there are chickens here.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
514f9cc First result. -> image on my site or in files.
Hmm. I broke the scene, think of going on, but there are chickens here.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9e83b12 face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a0299ba face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d790e2a face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2da6d68 face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d02e30f face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ce58f85 face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9533343 face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a05392c face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5de1350 face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9c90ada face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a803cae face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
18d3dc2 face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d95bff7 face white, colors red (face color) above and below the face;
First result. -> image on my site or in files.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9a72868 face white, colors red (face color) above and below the face;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8b7bd8a face white, colors red (face color) above and below the face;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2de246b EditPolygonsMappings works a bit. +

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
bf1419d EditPolygonsMappings works a bit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f2abd59 EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
480b550 EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
62a40dd EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
60d5572 EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
857021d EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a606491 EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2db5dff EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
88ad87f EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
38ad916 EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
66ca766 EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
404699e EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3890cfe EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5717a3e EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9b794f2 EditPolygonsMappings

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0dbcc06 TestStringAnalyzer7.kt
Now TokenName2, TokenType2 are ok.
Try TokenExpression2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e98054d TestStringAnalyzer7.kt
Now TokenName2, TokenType2 are ok.
Try TokenExpression2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4333e30 TestStringAnalyzer7.kt
Now TokenName2, TokenType2 are ok.
Try TokenExpression2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3f81401 TestStringAnalyzer7.kt
Now TokenName2, TokenType2 are ok.
Try TokenExpression2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0673cf3 TestStringAnalyzer7.kt
Now TokenName2, TokenType2 are ok.
Try TokenExpression2

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6f48837 TestStringAnalyzer7.kt

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
39b1ce3 Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4d01d03 Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
480153e Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
76d45a9 Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d543488 Merge branch 'main' of https://github.com/manuelddahmen/empty3-library-3d
ba46864 Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b0cbeae Merge pull request #1 from manuelddahmen/dependabot/maven/commons-net-commons-net-3.9.0

Bump commons-net:commons-net from 3.5 to 3.9.0
1e791fa Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
341a620 Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
74e9f5b Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6f2e2e5 Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5d18ade Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3019e61 Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8ec4323 Fix vulnerabilities

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c5f93b7 Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
471e1f7 Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1a5a748 Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
dfac9a7 Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
69a3349 Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
245b564 Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f7b9300 Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f28114a Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a4a7d7a Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
be36de9 Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
090ee9b Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
be2f33e Un mapping spécial a été ajouté au ZBufferImpl après le texturage image/obj.faceWithUV, qui permet de choisir les couleurs d'une image, où les coordonnées uv sont les coordonnées x1,y1,x2,y2 des points du polygones qui contient la forme reconnue par le détecteur de visage. A partir de là il faut choisir manuellement les correspondances des points du polygons dans l'objet u,v.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2e8806b Draw face oval attempt impl #0

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5bb6594 Draw face oval attempt impl #0

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
91f8e8a Draw face oval attempt impl #0

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
318b31b Draw face oval attempt impl #0

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3cc17a4 Draw face oval attempt impl #0

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e47202f Draw face oval attempt impl #0

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b3a668e Draw face oval attempt impl #0

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
66d50af Draw face oval attempt impl #0

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3c06f18 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
94fae21 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ae58596 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e2cf017 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
201c99c Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
95bed90 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
70626d8 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
22495d0 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5dc4d47 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fa80d94 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
945db13 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e3f4dc6 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c9d2065 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
37dce77 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
99c208e Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ecb1631 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
205c4cd Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b9aa196 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5b4d416 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6307f9e Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5a4561b Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c5eca26 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7ba7752 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0c31678 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fda909f Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5938e70 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
09115a7 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
335bf68 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
aa08030 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
18f40c8 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
228cdbf Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2b2736c Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7368607 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e007d4f Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6a7dd28 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d361707 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9bc1328 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b654e08 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
97470a0 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fd0c248 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a1fba54 Remove googleformat references.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
257a65c TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
cb6290c TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8e819a5 TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
470f3ab Merge branch 'main' of https://gitlab.com/dathewolf/empty3_miror
49777dd TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8b8f15a TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
977101f TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
173850f TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
64b76c5 TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
78660bd TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e752fff TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4feccb0 TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3abd5b8 TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c4d7831 TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

+ AlgebraicTree : signe moins ->> Résolu;

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3407cfd TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7e4787d TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
91ba79a TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
768d035 TestStringAnalyzer5.kt
- New features in incubation;
tokenNew (construction definition, call)
- new Array[] (declaration, construct, items' access)

Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b88a6f2 Update .gitlab-ci.yml file
92b8696 Delete .gitlab-ci.yml
5374643 tokenIf/Else, tokenIf ++ while ++++for(;;) +for(:)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
37df5d9 tokenIf/Else, tokenIf ++ while ++++for(;;)
Delete class StringAnalyzer1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8e3d8e3 tokenIf/Else, tokenIf ++ while +++for(;;)
Delete class StringAnalyzer1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ee7a3b4 tokenIf/Else, tokenIf ++ while ++for(;;)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3bd2f3d Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.++ tokenIf/Else, tokenIf
+Clone Construct (Stack of indented instructions for parsing)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
517651b Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.++ tokenIf/Else, tokenIf
+Clone Construct (Stack of indented instructions for parsing)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9885292 Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.++ tokenIf/Else, tokenIf
+Clone Construct (Stack of indented instructions for parsing)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2e530f3 Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.++ tokenIf/Else, tokenIf
+Clone Construct (Stack of indented instructions for parsing)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
99f8c6b Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.
+Clone Construct (Stack of indented instructions for parsing)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
902589e Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
695a0b1 Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4699644 Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e1c2e18 Revert 20h20 30/04/2024
On 31/03/24 revert to  30/04/2024. à tester.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e45fcd5 Revert 20h20 30/04/2024

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
787bcd7 Revert 20h20 30/04/2024

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8cecd14 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)
Ok for if/else,while but one method only

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c8a0cf0 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)
Ok for if/else,while but one method only

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6d82d32 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)
Ok for if/else,while but one method only

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
081d02a StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)
Ok for if/else,while but one method only

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4a0ee25 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)
Ok for if/else,while but one method only

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
050a4f5 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)
Ok for if/else,while but one method only

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b44bb47 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)
After while error??

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2aff5d4 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
55a3c4e StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
810c267 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if/for (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e831432 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (4/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6144f75 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (4/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3d74922 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (4/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a0be0b8 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (4/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
834cd77 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (4/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5910c95 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (4/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
293cd34 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (4/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3b76657 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (4/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ffba475 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (3/5)

Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7ef67f5 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (3/5)
Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
20238c4 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (3/5)
Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
88f65a1 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (3/5)
Acked-by: Manuel Dahmen <dathewolf@gmail.com>
Good sunday, 7D WE commit.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
60ea297 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (1/5)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
bdb1f08 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation) (1/5)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b911f3a StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a0af00d StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
aee301d StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a4b2916 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
50b58be StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6f1f470 StringAnalyzer1 7/20
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2a14b39 StringAnalyzer1 6/10
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6d7b768 StringAnalyzer1 6/10
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
456a4d4 StringAnalyzer1 6/10
Release 2024.2.1
+imports
+if (in preparation)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
3bb09f2 StringAnalyzer1 6/10
Release 2024.2.1
+imports

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
49dfbd5 StringAnalyzer1 6/10
Release 2024.2.1
+imports

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
daac221 StringAnalyzer1 6/10
Release 2024.2.1
+imports

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
90a686b StringAnalyzer1 6/10
Release 2024.2.1
+imports

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4610b92 StringAnalyzer1 6/10
Release 2024.2.1
(Good voice, mmm Bonne voie, commits to be perpetrated :-)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9a04bae StringAnalyzer1 5/10
Release 2024.2.1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c9ddc8b StringAnalyzer1 5/10
Release 2024.2.1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ae3751b StringAnalyzer1 5/10
Release 2024.2.1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0e7507e StringAnalyzer1 5/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
05e4ebd StringAnalyzer1 5/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2f98799 StringAnalyzer1 5/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
08ca8b3 StringAnalyzer1 5/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b347c9e StringAnalyzer1 5/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d2638d0 StringAnalyzer1 5/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d22855c StringAnalyzer1++

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
738148b StringAnalyzer1++

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
586f7d4 StringAnalyzer1++

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
44715e9 New class analyze StringAnalyser. 5/10
Jogl

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e85bea9 New class analyze StringAnalyser. 5/10
Jogl

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f7ba499 New class analyze StringAnalyser. 5/10
Jogl

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
87db30a New class analyze StringAnalyser. 5/10
Jogl

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1ff18e2 New class analyze StringAnalyser. 5/10
Jogl

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2287180 New class analyze StringAnalyser. 5/10
GL

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
2c2eb73 New class analyze StringAnalyser. 5/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f81340e New class analyze StringAnalyser. 5/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
bc7a7ec New class analyze StringAnalyser. 4/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4def099 New class analyze StringAnalyser.3/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d26987a New class analyze StringAnalyser.3/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
101c0ec New class analyze StringAnalyser.3/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
abae3c4 New class analyze StringAnalyser.3/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
58871aa New class analyze StringAnalyser.3/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1d68e0e New class analyze StringAnalyser.3/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0138572 New class analyze StringAnalyser.3/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9dc3b7c New class analyze StringAnalyser.3/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9ee4999 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.2+/10

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1aff245 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
eb085a4 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f1a86c2 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ae64027 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a8b9023 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7fd2f82 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
85fa9af + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0c748ef + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
bab9786 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
fdf494f + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
58755c0 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.+

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e51ec77 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b458de9 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a44ec87 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.
New class analyze StringAnalyser.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1a33127 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
292eb51 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 1/1 (revert to my Android Calculator App)
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8f8fe54 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 0/1
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ae93b29 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode. Addition vectors 0/1
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
68cffe1 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode.
Game works again.
TextDialog in feature processing
Include spaces in AlgebraicTree formulas.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d87228f + Mesh Editor.
#2 ExportAs ok
Improving TreeNode.
Game works again.
TextDialog in feature processing

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
78de3d7 + Mesh Editor.
#2 ExportAs ok
Improving TreeNode.
Game works again.
TextDialog in feature processing

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
bf5bd8a + Mesh Editor.
#2 ExportAs ok
Improving TreeNode.
Game works again.
TextDialog in feature processing

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
09282b9 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1d8b74f + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ee1cbb0 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
81514a1 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9c68ea9 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
78a084b + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e43d8e4 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d60b4e9 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
5633639 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ad9cc3c + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
25f68a1 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.
Game works again.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
15163c9 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
17f2c3a + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a9d0020 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d86d4c5 + Mesh Editor.
#1 ExportAs ok
Improving TreeNode.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
c3f820f + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
#1 ExportAs ok
7f2f060 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
#1 ExportAs ok
6b263ac + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
#1 ExportAs ok
a0e9053 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
#1 ExportAs ok
03d44a8 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
#1 ExportAs ok
609d63a + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
#1 ExportAs ok
c18fe37 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
#1 ExportAs ok
c63e464 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ce6d677 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0f829a9 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
a5e60e6 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
9b79948 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
43a8c87 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ad07616 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
4384eb9 + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
ed722de + Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
e522f12 Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.
+ Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f0dd2bf Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.
+ Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8837b6e Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.
+ Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
f8114a7 Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.
+ Mesh Editor.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0fa2a6f Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
92f46de Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
cf6bceb Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
895dc8a Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
1a79e91 Kotlin version of ExampleUnitTest1 => TestAlgbricTreeVector
Updated: one.empty3.library1.tree.AlgebricTree.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
28c9fed Commit for Version 2023.11-1

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
7f1890d Fixed DRAW_LINES in ZBufferImpl issue.
Instable #2 ... Updated: ZBufferImpl clean code.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
36b6637 Fixed DRAW_LINES in ZBufferImpl issue.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
8eefe61 Fixed DRAW_LINES in ZBufferImpl issue.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
6a89f60 Try to rewrite (last commit was good)

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
881bdb1 Planete Terre. + rotations.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
d6b3944 Rotate Sphere? Error was: rotate X,Z (equator's plane) erroneous.
Try with a light.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
b5dd44b Rotate Sphere? Error was: rotate X,Z (equator's plane) erroneous.
Try with a light.

Signed-off-by: Manuel Daniel Dahmen <manuel.dahmen@gmx.com>
0fa4d65 Rotate Sphere? Error was: rotate X,Z (equator's plane) erroneous.

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
a08276e Rotate Sphere? Error was: rotate X,Z (equator's plane) erroneous.

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
0593bdf Rotate Sphere? Error was: rotate X,Z (equator's plane) erroneous.

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
689d97f Rotate Sphere? Error was: rotate X,Z (equator's plane) erroneous.

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
88317e3 Rotate Sphere?

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
ad41646 Rotate Sphere?

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
352c7f2 +

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
3b167de +

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
12c4c83 +

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
792cff8 +

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
247cc4c +

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
113ea1d +

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
0884274 Update September 2023
Change compute of point's deep.
            case PERSPECTIVE_OEIL:
                return x3d.moins(eye.getElem()).norme();//.getZ();
                // REVERT

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
6ceb394 Update September 2023
Change compute of point's deep.
            case PERSPECTIVE_OEIL:
                return x3d.moins(eye.getElem()).norme();//.getZ();

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
029fc07 Update September 2023

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
9670595 Update September 2023

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
d375f4a Update September 2023

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
5ef4b4e Update September 2023

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
48d7123 Update September 2023

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
ce1cbdd Update September 2023

Signed-off-by: manuel dahmen <manuel.dahmen@gmx.com>
030907c TestObj : return of .obj import/export (#1)
401db7f Bump commons-net:commons-net from 3.5 to 3.9.0

Bumps commons-net:commons-net from 3.5 to 3.9.0.

---
updated-dependencies:
- dependency-name: commons-net:commons-net
  dependency-type: direct:production
...

Signed-off-by: dependabot[bot] <support@github.com>
e779ab7 TestObj : return of .obj import/export (#1)
3f6d309 TestObj : return of .obj import/export (#1)
aefac4d TestObj : return of .obj import/export (#1)
66a700e Update README.md
3d0ef24 Create CONTRIBUTING.md
de85d7d Galerie.java
06da5e7 Go for May2023 version.
125786e Go for May2023 version.
13f183e Go for May2023 version.
1614bb3 Go for May2023 version.
488edd7 Go for May2023 version.
32d3f8a MorphUI : delete call to camera.calculerMatrice( )
add button "hide grids"
working on full size images.
065a39d MorphUI : delete call to camera.calculerMatrice( )
add button "hide grids"
working on full size images.
1651419 MorphUI : delete call to camera.calculerMatrice( )
add button "hide grids"
working on full size images.
5b948de MorphUI : delete call to camera.calculerMatrice( )
add button "hide grids"
working on full size images.
bba4e2c MorphUI : delete call to camera.calculerMatrice( )
add button "hide grids"
working on full size images.
9c7148e MorphUI : delete call to camera.calculerMatrice( )
add button "hide grids"
working on full size images.
0aec388 MorphUI : delete call to camera.calculerMatrice( )
9277e47 MorphUI : delete call to camera.calculerMatrice( )
af87fb9 MorphUI : delete call to camera.calculerMatrice( )
61546b7 ImageTexture.java : from File
c0b4b3f OrientableParametricSurface
e5f3bbd OrientableParametricSurface
dc4e1e2 OrientableParametricSurface
92feec8 OrientableParametricSurface
861035b OrientableParametricSurface
e0d6463 OrientableParametricSurface
cb7d8bd OrientableParametricSurface
49ffaf3 OrientableParametricSurface
4496db9 OrientableParametricSurface
81c1833 OrientableParametricSurface
e763e15 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
bebd14b Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
545569f Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
e56f9c4 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
223df8d Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
4372038 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
31f1b93 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
93f6475 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
f008c68 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
0856f49 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
b97f51e Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
ea49112 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
705e9e5 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
bf0e14c Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
6add92c Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
8c81c91 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
7b1e38f Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
1199eb0 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
6616c32 Try to improve processes GUI and image processing runtime.
+NullPointerException-
Works again, wrong class type assignation test.
db9f9c9 Try to improve processes GUI and image processing runtime.
+NullPointerException-
1f91286 Try to improve processes GUI and image processing runtime.
+NullPointerException-
6bcb109 Try to improve processes GUI and image processing runtime.
+NullPointerException-
76d1d51 Try to improve processes GUI and image processing runtime.
ee97780 Try to improve processes GUI and image processing runtime.
08d94a2 Try to improve processes GUI and image processing runtime.
ee8fde7 Try to improve processes GUI and image processing runtime.
e827303 Try to improve processes GUI and image processing runtime.
c50a047 Try to improve processes GUI and image processing runtime.
c69092c Try to improve processes GUI and image processing runtime.
b2369c0 Try to improve processes GUI and image processing runtime.
f8b06c0 Process image in Desktop java gui.
1b90b9f Process image in Desktop java gui.
9b73f94 PixMAndroidVersion tests.
Last effect is Beautiful like on Android PixMAndroidVersion, Histo4Contours android version on Desktop java gui.
28687af PixMAndroidVersion tests.
Last effect is Beautiful like on Android PixMAndroidVersion, Histo4Contours android version on Desktop java gui.
7525b82 PixMAndroidVersion tests.
Last effect is Beautiful like on Android PixMAndroidVersion, Histo4Contours android version on Desktop java gui.
c26cf6f PixMAndroidVersion tests.
Last effect is Beautiful like on Android PixMAndroidVersion, Histo4Contours android version on Desktop java gui.
d8c1d86 PixMAndroidVersion tests.
Last effect is Beautiful like on Android PixMAndroidVersion, Histo4Contours android version on Desktop java gui.
a164995 PixMAndroidVersion tests.
e066414 PixMAndroidVersion tests.
8b663c9 Update copyright
eb7b0c4 Update copyright
034e54a Introduce Flatlaf theme from formdev.com
d8f15d8 Introduce Flatlaf theme from formdev.com
b0a50dd Introduce Flatlaf theme from formdev.com
8c64b1a Introduce Flatlaf theme from formdev.com
8ac7801 Introduce Flatlaf theme from formdev.com
742c2c4 Introduce Flatlaf theme from formdev.com
a14640b TestVoiture
677d9f7 TestVoiture
597e3c6 ZBufferImpl : respect de la profondeur.
Z à l'endroit hippie.
4c24ab8 ZBufferImpl : respect de la profondeur.
Z à l'endroit hippie.
02a26e5 ZBufferImpl : respect de la profondeur.
Z à l'endroit hippie.
ccd5744 Certaines erreurs de calcul arrivent: imprécisions, comportements non désirés.
c51aac7 OCR1.java ABCDEFG...
56062f6 OCR1.java ABCDEFG...
d1ff600 OCR1.java ABCDEFG...
ae5260e OCR1.java ABCDEFG...
06672da OCR1.java ABCDEFG...
9a96fec OCR1.java ABCDEFG...
5eb11af OCR1.java ABCDEFG...
98dc2d5 OCR1.java ABCDEFG...
de60b9b OCR1.java ABCDEFG...
6b1cb9a Add from App
Remove IOException from ProcessFile
354f749 Add from App
Remove IOException from ProcessFile
bd1f112 Add from App
Remove IOException from ProcessFile
6c22b97 Add from App
Remove IOException from ProcessFile
7eda728 Add from App
Remove IOException from ProcessFile
1108d5d Add from App
Remove IOException from ProcessFile
62ecede Add from App
Remove IOException from ProcessFile
84c7cdf Add from App
ebeb00c Add from App
cba81a7 Add from App
62eb02a Revert Point3D:
- old class: Point3D class, coordArr StructureMatrix (class of List of Double)
- new class: Point3D class, coordArr Double[3]

GFG.java: Fourier series for approximation.
Starts to look like... have lightnings...
4dfbe2e Revert Point3D:
- old class: Point3D class, coordArr StructureMatrix (class of List of Double)
- new class: Point3D class, coordArr Double[3]

GFG.java: Fourier series for approximation.
Starts to look like...
6f2545a Revert Point3D:
- old class: Point3D class, coordArr StructureMatrix (class of List of Double)
- new class: Point3D class, coordArr Double[3]

GFG.java: Fourier series for approximation.
973ed22 Revert Point3D:
- old class: Point3D class, coordArr StructureMatrix (class of List of Double)
- new class: Point3D class, coordArr Double[3]

GFG.java: Fourier series for approximation.
d4e72d1 Revert Point3D:
- old class: Point3D class, coordArr StructureMatrix (class of List of Double)
- new class: Point3D class, coordArr Double[3]
d8a76a5 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
Build ok.
5cf1189 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
Build ok.
d596ba2 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
Build ok.
3c437dc open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
Build ok.
db76a34 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
Build ok.
e539e17 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
Build ok.
ee86fbb open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
Build ok.
e388725 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
Build ok.
62eafbb open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
7b2eba8 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
111a104 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
50d3e33 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
f7cc72b open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
834ccd4 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
2ad4353 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
Algorithm ImageControls preview déformation Amélioré.
17df41d open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
d449f4b open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
Exception in Polygons.java
aaec0a8 open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
728d13f open/save project Works
FIXED: Grid saving/opening.
Insert ROW/COL, oK
9e48962 open/save project Works
FIXED: Grid saving/opening.
d981167 open/save project Works
FIXED: Grid saving/opening.
ba1c87c open/save project Works
FIXED: Grid saving/opening.
509e675 open/save project Works
FIXED: Grid saving/opening.
82dbb0c open/save project Works
FIXED: Grid saving/opening.
9d2c173 open/save project Works
FIXED: Grid saving/opening.
f546147 open/save project Works
FIXED: Grid saving/opening.
9f3b7f8 open/save project Works
FIXED: Grid saving/opening.
1489396 open/save project Works
Grid saving/opening: NOT WORKING.
8adbb7f open/save project Works
Grid saving/opening: NOT WORKING.
b57132f open/save project Works
Grid saving/opening: NOT WORKING.
ac91323 open/save project Works
Grid saving/opening: NOT WORKING.
e81ea45 open/save project Works
Grid saving/opening: NOT WORKING.
22adc4a open/save project Works
7781faf open/save project Works
eed3594 open/save project Works
369f032 open/save project Works
af67138 open/save project Works
96a11d4 open/save project Works
35776f0 open/save project
258b161 open/save project
2d882dd open/save project
d43f152 open/save project
2647688 open/save project
dfcad2c 2023.1
+ add signing
2a85a1b 2023.1
+ add signing
71f6476 2023.1
+ add signing
b8ec754 2023.1
+ add signing
119249b 2023.1
+ add signing
ca3deec 2023.1
+ add signing
c641ce8 2023.1
c0c3498 Morphing method seems OK
746ab44 Morphing method seems OK
56ce786 Morphing method seems OK
3a91c3e Morphing method seems OK
ec4e28e Morphing method seems OK
923a3a8 Morphing method seems OK
3d8a1dc Tried 1 method for morphing.
ec7a57b Tried 1 method for morphing.
61541dc Tried 1 method for morphing.
4e10f11 Tried 1 method for morphing.
182647f Tried 1 method for morphing.
5ca22c1 Update Licence copyright to Apache Version 2.0
6004f24 Update Licence copyright to Apache Version 2.0
f6e3fee Update Licence copyright to Apache Version 2.0
41afdd8 Update Licence copyright to Apache Version 2.0
0b4e60c Image centered
Add serialization (ObjectOutputStream)
Nouvelle texture morphing (à déboguer)
a5fd89b Image centered
Add serialization (ObjectOutputStream)
Nouvelle texture morphing (à déboguer)
f99908e Image centered
Add serialization (ObjectOutputStream)
Nouvelle texture morphing (à déboguer)
79b9504 Image centered
Add serialization (ObjectOutputStream)
d13af9f Image centered
Add serialization (ObjectOutputStream)
55c8f62 Image centered
Add serialization (ObjectOutputStream)
df453f6 Image centered
Add serialization (ObjectOutputStream)
5f15170 Image centered
Add serialization (ObjectOutputStream)
81df650 Image centered
Add serialization (ObjectOutputStream)
d9c070d Image centered
Add serialization
206be33 Image centered
b59b6f4 Image centered
5c2a662 Image centered
5eb80f6 Image centered
35bcf30 Image centered
ede8f22 Image centered
ff49f8d Image centered
7fc7bc0 Image centered
85c7435 Image centered
26bfc2e Image centered
9b6edc9 Image centered
901326e Image centered
0354b35 Image centered
4ec4a25 Image centered
8be5fce Image centered
3eb0288 Image centered
51618de Image centered
1d2b120 Image centered
8beab62 Image centered
9cf4a66 Image centered
a8d0a61 Image centered
ace105d Image centered
2955bf1 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
d72e448 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
55d0e66 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
f6a2c78 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
4a6d02b Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
2ace62c Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
f64a2d9 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
2f140f0 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
6128321 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
96efa0e Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
2c6495b Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
b640b6a Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
ef45a9e Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
e7db068 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
5415687 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
f073132 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
9758352 Try morphing
Fix: Repair : ImageTexture.java
Try to camera transformation error.
c5fa56a Try morphing
Fix: Repair : ImageTexture.java
d7be657 Try morphing
Fix: Repair : ImageTexture.java
e69948b Try morphing
Fix: Repair : ImageTexture.java
02fa636 Try morphing
Fix: Repair : ImageTexture.java
659ee4d Try morphing
Fix: Repair : ImageTexture.java
97168a4 Try morphing
Fix: Repair : ImageTexture.java
3282a74 Try morphing
Fix: Repair : ImageTexture.java
368cfe6 Try morphing
Fix: Repair : ImageTexture.java
dc92d23 Try morphing
Fix: Repair : ImageTexture.java
56d6ef1 Try morphing
f3c5af9 Try morphing
2026387 Try morphing
2326ddb Try morphing
7c37e4a Try morphing
34b9fc4 Try morphing
2dd53c6 Try morphing
5678179 Try morphing
3febd01 Try morphing
4f2d67e Try morphing
0ae0be7 Try morphing
7bedf89 Try morphing
66bcb23 Try morphing
0479a24 Try morphing
ab86cc1 Try morphing
d4e949f Try morphing
21ee3e7 Try morphing
1d6b308 Try morphing
89bee7d Try morphing
42d314e Try morphing
8c5cc5f Licence Apache
5726538 Licence Apache
8b478d9 Licence Apache
96de1ed Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"

Force: spheres.
58aafb0 Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"

Force: spheres.
9d2457b Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"

Force: spheres.
2de3991 Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"
fd96ccf Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"
3dd8d79 Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"
4fea4ca Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"
8692ed5 Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"
094f683 Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"
89c95ce Test planètes
Try to repair "camera moves" instead of "camera moves and rotates"
df4eb3b Test planètes
0b889fc Test planètes
98fb682 Test planètes
53ce0bd New game start development
7519952 New game start development
21cda58 New game start development
719cb2a New game start development
a409b5f New game start development
f80d791 New game start development
1ab3047 New game start development
f688747 New game start development
fb5ece1 New game start development
ffe16b3 New game start development
704c4c4 New game start development
49f2958 New game start development
4e1c081 New game start development
345ce83 New game start development
ab50bce New game start development
31987c9 New game start development
d3c9167 New game start development
8ae8e5c Relive batch picture app
2bd0c94 Relive batch picture app
3f07f76 Relive batch picture app
78927dd Relive batch picture app
9781da1 Matrix, DL
ResolutionCharacter6
4e9d785 Matrix, DL
ResolutionCharacter6
4e37861 Matrix, DL
ResolutionCharacter6
9224df9 Matrix, DL
ResolutionCharacter6
6f06e15 Matrix, DL
ResolutionCharacter6
25d406c Matrix, DL
ResolutionCharacter6
9edc1da Matrix, DL
ResolutionCharacter6
6c1b0e1 Matrix, DL
ResolutionCharacter6
ee41891 Matrix, DL
ResolutionCharacter6
e4d1ba1 Matrix, DL
71a8df6 Matrix, DL
e8f36a4 Matrix, DL
4e6a641 Matrix, DL
9fa2077 Tests: passed
584b0dd Tests: passed
2d65287 Tests: passed
84c3ced Tests: passed
04806f6 Tests: passed
af078e9 Library: update Algebr
ffcad43 Netnet skip tests.
e02f274 Test correct sans écriture de fichier
e192082 Test correct sans écriture de fichier
61b88cd Replaced all System.out by Logger.getAnonymousLogger()
- Reduce size list : OK
- compare for letters comparison: In progress
550930c Replaced all System.out by Logger.getAnonymousLogger()
- Reduce size list : OK
- compare for letters comparison: In progress
b52a4e0 Replaced all System.out by Logger.getAnonymousLogger()
- Reduce size list : OK
- compare for letters comparison: In progress
8f72a69 Replaced all System.out by Logger.getAnonymousLogger()
- Reduce size list : OK
- compare for letters comparison: In progress
ea5a759 Replaced all System.out by Logger.getAnonymousLogger()
- Reduce size list : OK
- compare for letters comparison: In progress
49c8180 Replaced all System.out by Logger.getAnonymousLogger()
- Reduce size list : OK
- compare for letters comparison: In progress
566d261 Replaced all System.out by Logger.getAnonymousLogger()
5237567 Version 2022-08-27
Image Compare
List of rectangles reduction
483605d Version 2022-08-27
Image Compare
List of rectangles reduction
4fbee8b Version 2022-08-27
Image Compare
bd42990 Version 2022-08-27
Image Compare
6de7bf9 Version 2022-08-27
Image Compare
845ba11 Version 2022-08-27
Image Compare
f710648 Version 2022-08-27
bbcde38 Try to add Deep Learning library
Scripts: build app exe launchers.
329b224 Try to add Deep Learning library
5c3e580 Add webcam stop button
Try PixM diff for character's resolution.
3c22ce7 Try to fix...
Letter A, B, C Separated
Who stole my code?
Ca refinctionne. Effacer les rectangles superflus?
3f295d6 Try to fix...
Letter A, B, C Separated
Who stole my code?
Ca refinctionne. Effacer les rectangles superflus?
a63089d Try to fix...
Letter A, B, C Separated
Who stole my code?
Ca refinctionne. Effacer les rectangles superflus?
7d45a42 Try to fix...
Letter A, B, C Separated
Who stole my code?
Ca refinctionne. Effacer les rectangles superflus?
79c2a4b Try to fix...
Letter A, B, C Separated
Who stole my code?
Ca refinctionne. Effacer les rectangles superflus?
1f90d28 Try to fix...
Letter A, B, C Separated
Who stole my code?
3fe70dc Try to fix...
Letter A, B, C Separated
43c2f28 Try to fix...
df851fb Try to fix... thanks.
On m'a tout volé bien avant le vomi tu connais?
18a8d72 Commit pour le système anti-nazes =)
8c5b373 Commit pour le système anti-nazes =)
5be8124 ResolutionCharacter4 seems to work very well.
410d4e8 ResolutionCharacter4 seems to work very well.
43e068d ResolutionCharacter4 seems to work very well.
2e0c428 Nearly all characters detected.
BUG: paires de caractères isolées.++
1d84ca5 Nearly all characters detected.
BUG: paires de caractères isolées.++
580128f Nearly all characters detected.
BUG: paires de caractères isolées.+
2c7805e Nearly all characters detected.
BUG: paires de caractères isolées.
6d0d126 Nearly all characters detected.
BUG: paires de caractères isolées.
ee1a491 Nearly all characters detected.
BUG: paires de caractères isolées.
b829a8f Nearly all characters detected.
de44996 OCR+2
5a14737 OCR+2
a28b353 OCR+1
81bfa0b OCR+1
173606e OCR
3365083 mesh
3a3c699 mesh
6b1cfe3 mesh
5a798a7 mesh
06e0882 mesh
2c670e3 Typo
38f4c8d Current task: Debug recognize image pattern letters
Upgrade Gradle dependencies.
POM.xml up2date for Maven Central (Free Nexus)
a43f9d9 Current task: Debug recognize image pattern letters
Upgrade Gradle dependencies.
POM.xml up2date for Maven Central (Free Nexus)
4c78a66 Current task: Debug recognize image pattern letters
Upgrade Gradle dependencies.
14462c5 Current task: Debug recognize image pattern letters
Upgrade Gradle dependencies.
987d799 Current task: Debug recognize image pattern letters
894a0d2 Current task: Debug recognize image pattern letters
80f1899 Current task: Debug recognize image pattern letters
e674924 Current task: Debug recognize image pattern letters
2a89d81 Current task: Debug recognize image pattern letters
84bdd03 Current task: Debug recognize image pattern letters
675e194 Current task: Debug recognize image pattern letters
252e002 Current task: Debug recognize image pattern letters
29c14e1 Current task: Debug recognize image pattern letters
8f98550 Current task: Debug recognize image pattern letters
ceb830a Current task: Debug recognize image pattern letters
a20afef Réseau de neurones
7c7f36a Réseau de neurones
36cb1f9 Réseau de neurones
e0a6e0c Réseau de neurones
cfb58f6 Réseau de neurones
2b12078 Merge remote-tracking branch 'space/master'
5524033 Version 2
Inclure plus de cas réussis
Version 1
Essayer de faire progresser l'algorithme: Certains caractères sont entourés.
Version _
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
c2e660c Space.kts, project key
8be2123 Update Space Auth
6f1021b Version 2
Inclure plus de cas réussis
Version 1
Essayer de faire progresser l'algorithme: Certains caractères sont entourés.
Version _
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
2c0cf4c Version 2
Inclure plus de cas réussis
Version 1
Essayer de faire progresser l'algorithme: Certains caractères sont entourés.
Version _
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
739a373 Version 2
Inclure plus de cas réussis
Version 1
Essayer de faire progresser l'algorithme: Certains caractères sont entourés.
Version _
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
ca0aecc Version 2
Inclure plus de cas réussis
Version 1
Essayer de faire progresser l'algorithme: Certains caractères sont entourés.
Version _
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
a6e53ca Version 1
Essayer de faire progresser l'algorithme
Version _
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
613c7ec Version 1
Essayer de faire progresser l'algorithme
Version _
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
bf8e5a0 Version 1
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
Quel talent!
ed3b6a6 Version 1
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
Quel talent!
1e5e22d Version 1
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
Quel talent!
134a715 Version 1
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
Quel talent!
8517261 Version 1
Darkenizer la page.
Version 0
Détecter les points sur les i et les :
eb81db1 Version 1.0-0..1
52d888c Version 1.0-0..
bc7cff1 Version 1.0-0..
d7124a0 Version 1.0-0..
6044956 Version 1.0-0..
59693e9 Version 1.0-0..
ca65b46 Version 0.0
30a97bc Version 0.0
791f608 Version 0.0
5639401 Version 0.0
24b6d81 Version 0.0
e551cb0 Error < or >
819c93b ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
Progrès. Doit augmenter -XmX1500m ou 2000m
06a9222 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
Progrès. Doit augmenter -XmX1500m ou 2000m
8b94199 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
Progrès. Doit augmenter -XmX1500m ou 2000m
7ecbaf6 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
Progrès. Doit augmenter -XmX1500m ou 2000m
a7b76fc ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
Progrès. Doit augmenter -XmX1500m ou 2000m
0f881f0 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
Progrès. Doit augmenter -XmX1500m ou 2000m
b29fb21 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
Progrès. Doit augmenter -XmX1500m ou 2000m
47d81bd ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
d68ed53 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
67d22db ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
800afc5 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
df98cf8 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
279a272 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
84ac2c7 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
83bd99c ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
9a69576 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
0f60a87 ocr t++ Commencer à décrire les caractères
Patterns : vue horizontale
dc8f479 ocr t++ Commencer à décrire les caractères
4da3d92 ocr t++
4dd892b ocr
5a513b8 ocr
8b0ff83 ocr
0f7b7e0 New test with line detections
5020723 Try OCR
Chanfrein Evaluer les distances au point de couleur caractères.
Comparer Chanfrein reconstruit sur décor vierge, avec caractères d'origine sur fond d'origine.
0ce2ad6 Try OCR
Chanfrein Evaluer les distances au point de couleur caractères.
Comparer Chanfrein reconstruit sur décor vierge, avec caractères d'origine sur fond d'origine.
cb6d3c7 Try OCR
Chanfrein Evaluer les distances au point de couleur caractères.
Comparer Chanfrein reconstruit sur décor vierge, avec caractères d'origine sur fond d'origine.
dc1181c Try OCR
Chanfrein Evaluer les distances au point de couleur caractères.
Comparer Chanfrein reconstruit sur décor vierge, avec caractères d'origine sur fond d'origine.
5b2f858 Try OCR
a0c1faa Try OCR
42288f8 Try OCR
b3fd0e5 Try OCR
1504982 Try OCR
f4f417b Try OCR
bca3a3e No signing
4f4f219 No signing
d6ef76c Revert TO
d774727 " syntax
2f5ca65 Correct 2
a519216 default
634b951 Correct
3245f79 No signing
7115fb2 No signing
d3fbf14 No signing
a90c1d0 No signing
34f45c8 No signing
cc1ea42 No siginig
a4bb3ab Remove keyring pgp
b9c2a46 Delete SF button
de5a0a7 Try:
Execution failed for task ':generatePomFileForMavenPublication'.
> Could not apply withXml() to generated POM
   > Unable to read secret key from file: c:\users\manue\Manuel Daniel Dahmen (me)_0x22EE55E4_public.asc (it may not be a PGP secret key ring)
cfc25e8 Try:
Execution failed for task ':generatePomFileForMavenPublication'.
> Could not apply withXml() to generated POM
   > Unable to read secret key from file: c:\users\manue\Manuel Daniel Dahmen (me)_0x22EE55E4_public.asc (it may not be a PGP secret key ring)
f5583f7 Try:
Execution failed for task ':generatePomFileForMavenPublication'.
> Could not apply withXml() to generated POM
   > Unable to read secret key from file: c:\users\manue\Manuel Daniel Dahmen (me)_0x22EE55E4_public.asc (it may not be a PGP secret key ring)
a799eb5 Try:
Execution failed for task ':generatePomFileForMavenPublication'.
> Could not apply withXml() to generated POM
   > Unable to read secret key from file: c:\users\manue\Manuel Daniel Dahmen (me)_0x22EE55E4_public.asc (it may not be a PGP secret key ring)
f0907ec Try:
Execution failed for task ':generatePomFileForMavenPublication'.
> Could not apply withXml() to generated POM
   > Unable to read secret key from file: c:\users\manue\Manuel Daniel Dahmen (me)_0x22EE55E4_public.asc (it may not be a PGP secret key ring)
7c1c70b build.gradle build.gradle.kts.
build.gradle Cloud Space
Move Gradle 7.0.0-beta01
Deleted test for compilation.
Update password
144eb1c build.gradle build.gradle.kts.
build.gradle Cloud Space
Move Gradle 7.0.0-beta01
Deleted test for compilation.
Update password
c4474ba build.gradle build.gradle.kts.
build.gradle Cloud Space
Move Gradle 7.0.0-beta01
Deleted test for compilation.
Update password
af4fe55 build.gradle build.gradle.kts.
build.gradle Cloud Space
Move Gradle 7.0.0-beta01
Deleted test for compilation.
Update password
b82817c build.gradle build.gradle.kts.
build.gradle Cloud Space
Move Gradle 7.0.0-beta01
Deleted test for compilation.
273e4cd build.gradle build.gradle.kts.
build.gradle Cloud Space
Move Gradle 7.0.0-beta01
Deleted test for compilation.
fd0362f build.gradle build.gradle.kts.
build.gradle Cloud Space
Move Gradle 7.0.0-beta01
32a6db5 build.gradle build.gradle.kts.
build.gradle Cloud Space
Move Gradle 7.0.0-beta01
2a11a1d build.gradle build.gradle.kts.
build.gradle Cloud Space
bb9e31a build.gradle build.gradle.kts.
build.gradle Cloud Space
9a1dcb9 Merge remote-tracking branch 'space/master'
887a0d7 build.gradle build.gradle.kts.
dc98fb4 Jobs
f0b7c6f Script for build
454bc05 Commit Build and publish
fcca3c8 build.gradle build.gradle.kts.
198e5df Merge remote-tracking branch 'space/master'
bba24a9 build.gradle build.gradle.kts.
6a7c6b8 space
1910f4b build.gradle build.gradle.kts.
cb18077 Repair EcDrawer
b2d0272 Repair EcDrawer
5112a8b Repair EcDrawer
6390d2b Repair EcDrawer
1ebb8dc Repair EcDrawer
0c47fdc Repair EcDrawer
5f6da13 Repair EcDrawer
e396946 Feature Hist4Contour.
Corriger index (filter n°)
b5f92c2 Feature Hist4Contour.
Corriger index (filter n°)
7974f5d Feature Hist4Contour.
Corriger index (filter n°)
3f4857e Feature Hist4Contour.
Corriger index (filter n°)
549c0f3 Feature Hist4Contour.
Corriger index (filter n°)
71079f2 Feature Hist4Contour.
Corriger index (filter n°)
e4519c7 Feature Hist4Contour.
Corriger index (filter n°)
359f716 Feature Hist4Contour
580147a Feature Hist4Contour
f730cec Feature Hist4Contour
aa1f688 Feature Hist4Contour
ec0906b Feature Hist4Contour
eb86685 Feature Hist4Contour
4aef513 Repair Opad Game?
ee017be Repair Opad Game?
cbf2651 Repair Opad Game?
e2409fd Solved : include resources in Jar
a76d33d Solved : include resources in Jar
a63054c Initial commit
45a0ada Initial commit