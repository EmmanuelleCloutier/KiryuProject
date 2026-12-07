package KiryuEngine.KiryuPhysics.Collision.NarrowPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;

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
}