package KiryuEngine.KiryuPhysics.Collision.NarrowPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;

import java.util.ArrayList;
import java.util.List;

public class PlaneCollision {

    //computes the eight vertices of an oriented box
    public static List<Vector3> getBoxVertices(BoxCollider3D box) {

        List<Vector3> vertices = new ArrayList<>();

        Vector3 center = box.getCenter();
        Vector3 halfExtents = box.getHalfExtents();
        Quaternion orientation = box.getOrientation();

        for (int x = -1; x <= 1; x += 2) {
            for (int y = -1; y <= 1; y += 2) {
                for (int z = -1; z <= 1; z += 2) {

                    Vector3 localVertex = new Vector3(
                        x * halfExtents.x,
                        y * halfExtents.y,
                        z * halfExtents.z
                    );

                    Vector3 worldVertex =
                        orientation.rotate(localVertex);

                    worldVertex.add(center);

                    vertices.add(worldVertex);
                }
            }
        }

        return vertices;
    }

    //checks if a point touches or penetrates the plane
    public static boolean intersects(Vector3 point, Plane plane) {

        return plane.getSignedDistance(point) <= 0.0;
    }

    //checks if a box intersects the plane's solid half-space
    public static boolean intersects(BoxCollider3D box, Plane plane) {

        for (Vector3 vertex : getBoxVertices(box)) {

            if (intersects(vertex, plane)) {
                return true;
            }
        }

        return false;
    }

    //computes the contact point on the plane
    public static Vector3 getContactPoint(Vector3 point, Plane plane) {

        return plane.getClosestPoint(point);
    }

    //computes the penetration depth of a point
    public static double getPenetration(Vector3 point, Plane plane) {

        return plane.getPenetration(point);
    }

    //returns all vertices touching or penetrating the plane
    public static List<Vector3> getPenetratingVertices(
        BoxCollider3D box, Plane plane) {

        List<Vector3> penetratingVertices = new ArrayList<>();

        for (Vector3 vertex : getBoxVertices(box)) {

            if (intersects(vertex, plane)) {
                penetratingVertices.add(vertex);
            }
        }

        return penetratingVertices;
    }
}