package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.NarrowPhase.CollisionData;
import KiryuEngine.KiryuPhysics.RigidBody;

public class CollisionPair {

    private final RigidBody first;
    private final RigidBody second;

    private CollisionData collisionData;

    public CollisionPair(RigidBody a, RigidBody b) {
        if (shouldSwap(a, b)) {
            this.first = b;
            this.second = a;
        } else {
            this.first = a;
            this.second = b;
        }
    }

    //getters

    public RigidBody getFirst() {
        return first;
    }

    public RigidBody getSecond() {
        return second;
    }

    public CollisionData getCollisionData() {
        return collisionData;
    }

    public void setCollisionData(CollisionData collisionData) {
        this.collisionData = collisionData;
    }

    //checks if two pairs contain the same rigid bodies
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof CollisionPair)) {
            return false;
        }

        CollisionPair other = (CollisionPair) obj;

        return (first == other.first && second == other.second)
            || (first == other.second && second == other.first);
    }

    private static boolean shouldSwap(RigidBody a, RigidBody b) {

        int idA = System.identityHashCode(a);
        int idB = System.identityHashCode(b);
        return idA > idB;
    }
}