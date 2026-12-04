package KiryuEngine.KiryuPhysics.Collision;


import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuMath.Vector3;

public class BoxCollider2D extends Collider {

  private double size;
  private final Vector3 halfExtents;
  private static final float MIN_HALF_EXTENT = 0.001f;

  public BoxCollider2D(double size) {
    this(size,size);
    this.size = size;
  }
  public BoxCollider2D(double width, double height) {
    this.halfExtents = new Vector3(
        width * 0.5f,
        height * 0.5f,
        MIN_HALF_EXTENT
    );
  }

  public void setSize(double size) {
    this.size = size;
  }

  @Override
  public double getSize() { return size; }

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
