package one.empty3;

import one.empty3.library.ColorTexture;
import one.empty3.library.Point3D;
import one.empty3.library.Polygon;
import one.empty3.library.Scene;
import one.empty3.library.Sphere;
import one.empty3.library.core.animation.Animation;
import one.empty3.library.core.animation.Move;
import one.empty3.library.core.animation.MoveCollection;
import one.empty3.library.core.animation.Path;
import one.empty3.libs.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LayeringDecouplingTest {

    @Test
    void sceneAndRepresentableUseCoreAnimationAndPath() {
        Sphere sphere = new Sphere(new Point3D(1.0, 2.0, 3.0), 5.0);
        Path path = sphere.getPath("circle/radius");
        assertNotNull(path);
        assertEquals("circle/radius", path.getPropertyPathString());

        MoveCollection moves = new MoveCollection(0.0, 1.0);
        Move move = new Move("shift", sphere, "vectors:3", 0.0, 1.0, new Point3D(1.0, 0.0, 0.0));
        moves.addAll("walk", 0.0, 1.0, move);

        Animation animation = new Animation(Sphere.class, moves);
        Scene scene = new Scene();
        scene.getAnimations().setElem(animation, 0);
        assertSame(animation, scene.getAnimations().getElem(0));
    }

    @Test
    void polygonWorksWithoutFeatureOrAwtCanvasDependencies() {
        Polygon polygon = new Polygon(
                new Point3D[]{
                        new Point3D(1.0, 1.0, 0.0),
                        new Point3D(5.0, 1.0, 0.0),
                        new Point3D(5.0, 5.0, 0.0),
                        new Point3D(1.0, 5.0, 0.0)
                },
                new ColorTexture(Color.newCol(1f, 0f, 0f))
        );
        assertEquals(4, polygon.getPoints().getData1d().size());
        assertEquals(1.0, polygon.getBoundRect2d().getElem(0).getX(), 1e-6);
        assertEquals(5.0, polygon.getBoundRect2d().getElem(1).getX(), 1e-6);
    }
}
