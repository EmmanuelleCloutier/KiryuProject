package KiryuEngine.KiryuPhysics.Collision;

import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuMath.Vector3;

public class BoxCollider3D extends Collider {

  private final Vector3 halfExtents;
  private static final float MIN_HALF_EXTENT = 0.001f;

  public BoxCollider3D(double size) {
    this(size,size, size);
  }
  public BoxCollider3D(double width, double height, double depth) {
    width = Math.max(width,MIN_HALF_EXTENT);
    height = Math.max(height, MIN_HALF_EXTENT);
    depth = Math.max(depth,MIN_HALF_EXTENT);

    this.halfExtents = new Vector3(
        width * 0.5f,
        height * 0.5f,
        depth * 0.5f
    );
  }

  @Override
  public double getSize() { return 0; }

  @Override
  public Vector3 getCenter() {
    return this.rigidBody.getPosition();
  }

  @Override
  public Quaternion getOrientation() {
    return rigidBody.getQRotation();
  }

  public Vector3 getHalfExtents() {
    return halfExtents;
  }
}
