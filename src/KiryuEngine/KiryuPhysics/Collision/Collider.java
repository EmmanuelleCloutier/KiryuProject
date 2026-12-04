package KiryuEngine.KiryuPhysics.Collision;

import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.RigidBody;
import org.jetbrains.annotations.NotNull;

public abstract class Collider {

    protected RigidBody rigidBody = null;

    protected boolean bIsDeactivated = false;

    public abstract double getSize();

    public abstract Vector3 getCenter();

    public abstract Quaternion getOrientation();

    public void linkRigidBody(@NotNull RigidBody rigidbody){
        if (this.rigidBody != null) return;

        this.rigidBody = rigidbody;
    }

    public RigidBody getRigidBody(){
        return this.rigidBody;
    }

    public boolean isDeactivated() {
        return bIsDeactivated;
    }

    public void setDeactivated(boolean bIsDeactivated) {
        this.bIsDeactivated = bIsDeactivated;
    }


}
