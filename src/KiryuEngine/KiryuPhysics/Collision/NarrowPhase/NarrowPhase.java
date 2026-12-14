package KiryuEngine.KiryuPhysics.Collision.NarrowPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.CollisionPair;
import KiryuEngine.KiryuPhysics.Collision.Collider;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class NarrowPhase {

    //checks for a collision between two colliders
    public boolean intersects(Collider colliderA, Collider colliderB) {

        if (colliderA == null || colliderB == null) {
            return false;
        }

        if (colliderA == colliderB) {
            return false;
        }

        if (colliderA.isDeactivated() || colliderB.isDeactivated()) {
            return false;
        }

        // Box3D vs Box3D
        if (colliderA instanceof BoxCollider3D
            && colliderB instanceof BoxCollider3D) {

            return SAT.intersects(
                (BoxCollider3D) colliderA,
                (BoxCollider3D) colliderB
            );
        }

        return false;
    }

    //checks for a collision between a box and a plane
    public boolean intersects(BoxCollider3D box, Plane plane) {

        if (box == null || plane == null || box.isDeactivated()) {
            return false;
        }

        return PlaneCollision.intersects(box, plane);
    }

    //generates collision data between a box and a plane
    public List<CollisionData> detectCollisions(
        BoxCollider3D box, Plane plane) {

        List<CollisionData> collisions = new ArrayList<>();

        if (box == null || plane == null || box.isDeactivated()) {
            return collisions;
        }

        List<Vector3> vertices =
            PlaneCollision.getPenetratingVertices(box, plane);

        for (Vector3 vertex : vertices) {

            Vector3 contactPoint =
                PlaneCollision.getContactPoint(vertex, plane);

            Vector3 normal =
                new Vector3(plane.getNormal().reverse());

            double penetration =
                PlaneCollision.getPenetration(vertex, plane);

            collisions.add(new CollisionData(
                box,
                null,
                contactPoint,
                normal,
                penetration
            ));
        }

        return collisions;
    }


    public boolean detectCollisions(
        CollisionPair pair
    ) {
        Collider colliderA = pair.getFirst().getCollider();
        Collider colliderB = pair.getSecond().getCollider();

        CollisionData collisions = null;

        if (colliderA == null || colliderB == null || colliderA == colliderB) {
            return false;
        }

        if (colliderA.isDeactivated() || colliderB.isDeactivated()) {
            return false;
        }

        // Box3D vs Box3D
        if (colliderA instanceof BoxCollider3D boxA
            && colliderB instanceof BoxCollider3D boxB) {

            collisions = SAT.intersectsGenerateData(boxA,boxB);

            pair.setCollisionData(collisions);
        }

        return collisions != null;
    }



}