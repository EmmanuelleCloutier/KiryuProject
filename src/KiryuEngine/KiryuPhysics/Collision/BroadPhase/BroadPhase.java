package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.RigidBody;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.Collider;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class BroadPhase {

    private final Octree octree;

    private final List<BoundingSphere> boundingSpheres =
        new ArrayList<>();

    public BroadPhase(Vector3 center, double halfSize) {

        this.octree = new Octree(center, halfSize);
    }

    //detects potential collisions between rigid bodies
    public Set<CollisionPair> detectCollisions(
        List<RigidBody> rigidBodies
    ) {

        Set<CollisionPair> collisionPairs = new HashSet<>();

        //update bounding spheres
        updateBoundingSpheres(rigidBodies);

        //rebuild the octree
        octree.rebuild(boundingSpheres);

        //search for potential collisions
        for (BoundingSphere sphere : boundingSpheres) {

            List<BoundingSphere> candidates =
                octree.query(sphere);

            for (BoundingSphere other : candidates) {

                RigidBody first = sphere.getRigidBody();
                RigidBody second = other.getRigidBody();

                //ignore collisions between static bodies
                if (first.isStatic() && second.isStatic()) {
                    continue;
                }

                //add the pair without duplicates
                collisionPairs.add(
                    new CollisionPair(first, second)
                );
            }
        }

        return collisionPairs;
    }

    //creates bounding spheres for eligible rigid bodies
    private void updateBoundingSpheres(
        List<RigidBody> rigidBodies
    ) {

        boundingSpheres.clear();

        for (RigidBody body : rigidBodies) {

            Collider collider = body.getCollider();

            //ignore inactive bodies
            if (body.isMarkedForDestruction()
                || collider == null
                || collider.isDeactivated()) {

                continue;
            }

            //only support 3D boxes for now
            if (!(collider instanceof BoxCollider3D)) {
                continue;
            }

            boundingSpheres.add(
                new BoundingSphere(body)
            );
        }
    }

    //getters

    public Octree getOctree() {
        return octree;
    }

    public List<BoundingSphere> getBoundingSpheres() {
        return new ArrayList<>(boundingSpheres);
    }
}