package KiryuEngine.KiryuPhysics.Collision.NarrowPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

//Separating Axis Theorem
public class SAT {

    private static final double EPSILON = 0.000001;

    //computes the three local axes of an oriented box
    public static Vector3[] getBoxAxes(BoxCollider3D box) {

        Quaternion orientation = box.getOrientation();

        return new Vector3[] {
            orientation.rotate(new Vector3(1, 0, 0)),
            orientation.rotate(new Vector3(0, 1, 0)),
            orientation.rotate(new Vector3(0, 0, 1))
        };
    }

    //computes all potential separating axes
    public static List<Vector3> getSeparatingAxes(
        BoxCollider3D boxA, BoxCollider3D boxB) {

        List<Vector3> axes = new ArrayList<>();

        Vector3[] axesA = getBoxAxes(boxA);
        Vector3[] axesB = getBoxAxes(boxB);

        //face normals of box A
        for (Vector3 axis : axesA) {
            axes.add(axis.copy().normalize());
        }

        //face normals of box B
        for (Vector3 axis : axesB) {
            axes.add(axis.copy().normalize());
        }

        //cross products between the edges of both boxes
        for (Vector3 axisA : axesA) {
            for (Vector3 axisB : axesB) {

                Vector3 cross = axisA.crossProduct(axisB);

                // Ignore parallel or nearly parallel axes.
                if (cross.getLengthSquared() > EPSILON * EPSILON) {
                    axes.add(cross.normalize());
                }
            }
        }

        return axes;
    }

    //checks if two oriented boxes intersect
    public static boolean intersects(
        BoxCollider3D boxA, BoxCollider3D boxB) {

        List<Vector3> verticesA =
            PlaneCollision.getBoxVertices(boxA);

        List<Vector3> verticesB =
            PlaneCollision.getBoxVertices(boxB);

        List<Vector3> axes =
            getSeparatingAxes(boxA, boxB);

        for (Vector3 axis : axes) {

            Projection projectionA =
                Projection.project(verticesA, axis);

            Projection projectionB =
                Projection.project(verticesB, axis);

            // A separating axis has been found.
            if (!projectionA.overlaps(projectionB)) {
                return false;
            }
        }

        //no separating axis has been found
        return true;
    }

    @Nullable
    public static CollisionData intersectsGenerateData(
        BoxCollider3D boxA,
        BoxCollider3D boxB
    ) {
        List<Vector3> verticesA = PlaneCollision.getBoxVertices(boxA);
        List<Vector3> verticesB = PlaneCollision.getBoxVertices(boxB);
        List<Vector3> axes = getSeparatingAxes(boxA, boxB);

        double minOverlap = Double.POSITIVE_INFINITY;
        Vector3 bestAxis = null;

        for (int i = 0; i < axes.size(); i++) {
            Vector3 axis = axes.get(i).copy().normalize();
            if (axis.equals(Vector3.ZERO_VECTOR.copy())){
                continue;
            }

            Projection projA = Projection.project(verticesA, axis);
            Projection projB = Projection.project(verticesB, axis);

            if (!projA.overlaps(projB)) {
                return null;
            }

            // Overlap amount on this axis
            double overlap = Math.min(projA.getMax(), projB.getMax())
                - Math.max(projA.getMin(), projB.getMin());

            // Bias face axes (indices 0..5) slightly over edge-edge axes (indices 6..14)
            double bias = (i < 6) ? 1.0 : 1.02;
            if (overlap * bias < minOverlap) {
                minOverlap = overlap;
                bestAxis = axis.copy();
            }
        }

        if (bestAxis == null || minOverlap == Double.POSITIVE_INFINITY) {
            return null;
        }

        // Orient normal from boxA toward boxB using box centers
        Vector3 centerDelta = new Vector3(boxB.getCenter())
            .sub(boxA.getCenter());

        if (bestAxis.dotProduct(centerDelta) > 0) {
            bestAxis = bestAxis.scale(-1.0);
        }

        Vector3 contactPoint = estimateContactPoint(verticesA, verticesB, bestAxis);
        return new CollisionData(
            boxA,
            boxB,
            bestAxis.normalize(),
            contactPoint,
            minOverlap
        );
    }

    private static Vector3 estimateContactPoint(
        List<Vector3> verticesA,
        List<Vector3> verticesB,
        Vector3 normal
    ) {
        // Deepest vertex of A along +normal and B along -normal
        Vector3 deepestA = getSupportVertex(verticesA, normal);
        Vector3 deepestB = getSupportVertex(verticesB, normal.scale(-1.0));
        return new Vector3(deepestA).add(deepestB).scale(0.5);
    }

    private static Vector3 getSupportVertex(List<Vector3> vertices, Vector3 direction) {
        Vector3 best = vertices.get(0);
        double bestDot = best.dotProduct(direction);

        for (int i = 1; i < vertices.size(); i++) {
            double dot = vertices.get(i).dotProduct(direction);
            if (dot > bestDot) {
                bestDot = dot;
                best = vertices.get(i);
            }
        }
        return best;
    }


}