package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.RigidBody;

public class BoundingSphere {

    private final RigidBody rigidBody;
    private final double radius;

    public BoundingSphere(RigidBody rigidBody) {

        if (!(rigidBody.getCollider() instanceof BoxCollider3D)) {
            throw new IllegalArgumentException(
                "BoundingSphere requires a BoxCollider3D"
            );
        }

        this.rigidBody = rigidBody;

        BoxCollider3D box =
            (BoxCollider3D) rigidBody.getCollider();

        this.radius = box.getHalfExtents().getLength();
    }

    //returns the current center of the bounding sphere
    public Vector3 getCenter() {
        return rigidBody.getPosition();
    }

    //returns the radius of the bounding sphere
    public double getRadius() {
        return radius;
    }

    //returns the associated rigid body
    public RigidBody getRigidBody() {
        return rigidBody;
    }

    //checks if two bounding spheres overlap
    public boolean intersects(BoundingSphere other) {

        double distanceSquared =
            getCenter().distanceSquared(other.getCenter());

        double radiusSum = radius + other.radius;

        return distanceSquared <= radiusSum * radiusSum;
    }
}