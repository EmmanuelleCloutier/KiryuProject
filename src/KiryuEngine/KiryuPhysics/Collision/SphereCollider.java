package KiryuEngine.KiryuPhysics.Collision;


import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuMath.Vector3;

public class SphereCollider2D extends Collider {

    private double rayon;

    public SphereCollider2D(double rayon) {
        this.rayon = rayon;
    }

    public void setRayon(double rayon) {
        this.rayon = rayon;
    }

    @Override
    public double getSize() { return rayon; }

    @Override
    public Vector3 getCenter() {
        return this.rigidBody.getPosition();
    }

    @Override
    public Quaternion getOrientation() {
        return new Quaternion();
    }

}
