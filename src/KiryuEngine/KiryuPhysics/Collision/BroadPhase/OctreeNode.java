package KiryuEngine.KiryuPhysics.Collision.BroadPhase;

import KiryuEngine.KiryuMath.Vector3;

import java.util.ArrayList;
import java.util.List;

public class OctreeNode {

    private static final int MAX_OBJECTS = 2;
    private static final int MAX_DEPTH = 6;

    private final Vector3 center;
    private final double halfSize;
    private final int depth;

    private final List<BoundingSphere> objects =
        new ArrayList<>();

    private OctreeNode[] children;

    public OctreeNode(
        Vector3 center,
        double halfSize,
        int depth
    ) {
        this.center = center.copy();
        this.halfSize = halfSize;
        this.depth = depth;
    }

    //checks if the node has no children
    public boolean isLeaf() {
        return children == null;
    }

    //checks if a sphere is entirely inside the node
    public boolean contains(BoundingSphere sphere) {

        Vector3 position = sphere.getCenter();
        double radius = sphere.getRadius();

        return Math.abs(position.x - center.x) + radius <= halfSize
            && Math.abs(position.y - center.y) + radius <= halfSize
            && Math.abs(position.z - center.z) + radius <= halfSize;
    }

    //subdivides the node into eight equal regions
    private void subdivide() {

        children = new OctreeNode[8];

        double childHalfSize = halfSize / 2.0;

        for (int i = 0; i < 8; i++) {

            double x = (i & 1) == 0
                ? -childHalfSize : childHalfSize;

            double y = (i & 2) == 0
                ? -childHalfSize : childHalfSize;

            double z = (i & 4) == 0
                ? -childHalfSize : childHalfSize;

            Vector3 childCenter = new Vector3(
                center.x + x,
                center.y + y,
                center.z + z
            );

            children[i] = new OctreeNode(
                childCenter,
                childHalfSize,
                depth + 1
            );
        }
    }

    //finds a child that entirely contains the sphere
    private OctreeNode findChild(BoundingSphere sphere) {

        if (isLeaf()) {
            return null;
        }

        for (OctreeNode child : children) {
            if (child.contains(sphere)) {
                return child;
            }
        }

        return null;
    }

    //inserts a bounding sphere into the node
    public boolean insert(BoundingSphere sphere) {

        if (!contains(sphere)) {
            return false;
        }

        if (!isLeaf()) {

            OctreeNode child = findChild(sphere);

            if (child != null) {
                return child.insert(sphere);
            }
        }

        objects.add(sphere);

        if (isLeaf()
            && objects.size() > MAX_OBJECTS
            && depth < MAX_DEPTH) {

            subdivide();
            redistributeObjects();
        }

        return true;
    }

    //moves existing objects into their respective children
    private void redistributeObjects() {

        for (int i = objects.size() - 1; i >= 0; i--) {

            BoundingSphere sphere = objects.get(i);

            OctreeNode child = findChild(sphere);

            if (child != null && child.insert(sphere)) {
                objects.remove(i);
            }
        }
    }

    //getters

    public Vector3 getCenter() {
        return center.copy();
    }

    public double getHalfSize() {
        return halfSize;
    }

    public int getDepth() {
        return depth;
    }

    public List<BoundingSphere> getObjects() {
        return objects;
    }

    public OctreeNode[] getChildren() {
        return children;
    }
}