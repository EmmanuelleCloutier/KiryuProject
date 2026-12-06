package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuMath.Vector3;

import java.util.ArrayList;
import java.util.List;

public class Octree {

    private OctreeNode root;

    private final Vector3 center;
    private final double halfSize;

    public Octree(Vector3 center, double halfSize) {

        if (halfSize <= 0) {
            throw new IllegalArgumentException(
                "Octree halfSize must be positive"
            );
        }

        this.center = center.copy();
        this.halfSize = halfSize;

        clear();
    }

    //resets the entire octree
    public void clear() {

        root = new OctreeNode(
            center,
            halfSize,
            0
        );
    }

    //inserts a bounding sphere into the octree
    public boolean insert(BoundingSphere sphere) {
        return root.insert(sphere);
    }

    //rebuilds the octree using current object positions
    public void rebuild(List<BoundingSphere> spheres) {

        clear();

        for (BoundingSphere sphere : spheres) {

            if (!insert(sphere)) {
                throw new IllegalArgumentException(
                    "Bounding sphere is outside the octree"
                );
            }
        }
    }

    //finds potential collisions for a bounding sphere
    public List<BoundingSphere> query(BoundingSphere sphere) {

        List<BoundingSphere> results = new ArrayList<>();

        queryNode(root, sphere, results);

        return results;
    }

    //searches relevant nodes
    private void queryNode(
        OctreeNode node,
        BoundingSphere sphere,
        List<BoundingSphere> results
    ) {

        //ignore regions that cannot intersect the sphere
        if (!intersectsNode(node, sphere)) {
            return;
        }

        //check objects stored in the current node
        for (BoundingSphere other : node.getObjects()) {

            // Avoid comparing a body with itself
            if (sphere.getRigidBody() == other.getRigidBody()) {
                continue;
            }

            if (sphere.intersects(other)) {
                results.add(other);
            }
        }

        //search children
        if (!node.isLeaf()) {

            for (OctreeNode child : node.getChildren()) {
                queryNode(child, sphere, results);
            }
        }
    }

    //checks intersection between a sphere and a node
    private boolean intersectsNode(
        OctreeNode node,
        BoundingSphere sphere
    ) {

        Vector3 nodeCenter = node.getCenter();
        Vector3 sphereCenter = sphere.getCenter();

        double half = node.getHalfSize();

        double dx = Math.max(
            Math.abs(sphereCenter.x - nodeCenter.x) - half,
            0.0
        );

        double dy = Math.max(
            Math.abs(sphereCenter.y - nodeCenter.y) - half,
            0.0
        );

        double dz = Math.max(
            Math.abs(sphereCenter.z - nodeCenter.z) - half,
            0.0
        );

        double distanceSquared =
            dx * dx + dy * dy + dz * dz;

        double radius = sphere.getRadius();

        return distanceSquared <= radius * radius;
    }

    //getters

    public OctreeNode getRoot() {
        return root;
    }

    public Vector3 getCenter() {
        return center.copy();
    }

    public double getHalfSize() {
        return halfSize;
    }
}