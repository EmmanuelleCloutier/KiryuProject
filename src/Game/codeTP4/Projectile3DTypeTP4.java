package Game.codeTP4;

import KiryuEngine.KiryuMath.Matrix3;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider2D;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.Collision.Collider;
import KiryuEngine.KiryuPhysics.Collision.SphereCollider;
import KiryuEngine.KiryuPhysics.InertiaTensor;

public enum Projectile3DTypeTP4 {

    FRUIT(Default.DEFAULT_FRUIT_MASS,
            Default.DEFAULT_FRUIT_COLLIDER,
            Default.DEFAULT_FRUIT_INERTIAMATRIX),
    CONSERVE(Default.DEFAULT_CONSERVE_MASS,
            Default.DEFAULT_CONSERVE_COLLIDER,
            Default.DEFAULT_CONSERVE_INERTIAMATRIX),
    COCHONET(Default.DEFAULT_COCHONET_MASS,
            Default.DEFAULT_COCHONET_COLLIDER,
            Default.DEFAULT_COCHONET_INERTIAMATRIX),
    CHOCOLAT(Default.DEFAULT_CHOCOLAT_MASS,
            Default.DEFAULT_CHOCOLAT_COLLIDER,
            Default.DEFAULT_CHOCOLAT_INERTIAMATRIX);


    public final double mass;
    public final Collider collider;
    public final Matrix3 inertiaMatrix;

    Projectile3DTypeTP4(double mass, Collider collider, Matrix3 inertiaMatrix) {
        this.mass = mass;
        this.collider = collider;
        this.inertiaMatrix = inertiaMatrix;
    }

    public class Default{

        public static double DEFAULT_FRUIT_MASS = 5;
        public static Collider DEFAULT_FRUIT_COLLIDER = new SphereCollider(37.5);
        public static Matrix3 DEFAULT_FRUIT_INERTIAMATRIX = InertiaTensor.getSphereInertiaTensor(37.5, DEFAULT_FRUIT_MASS);

        public static double DEFAULT_CONSERVE_MASS = 8;
        public static Collider DEFAULT_CONSERVE_COLLIDER = new BoxCollider3D(75, 87.5, 75);
        public static Matrix3 DEFAULT_CONSERVE_INERTIAMATRIX = InertiaTensor.getCylinderInertiaTensor(37.5, 87.5,DEFAULT_CONSERVE_MASS);

        public static double DEFAULT_COCHONET_MASS = 2;
        public static Collider DEFAULT_COCHONET_COLLIDER = new SphereCollider(25);
        public static Matrix3 DEFAULT_COCHONET_INERTIAMATRIX = InertiaTensor.getSphereInertiaTensor(25, DEFAULT_COCHONET_MASS);

        public static double DEFAULT_CHOCOLAT_MASS = 5;
        public static Collider DEFAULT_CHOCOLAT_COLLIDER = new BoxCollider3D(100, 400, 12.5);
        public static Matrix3 DEFAULT_CHOCOLAT_INERTIAMATRIX = InertiaTensor.getParallelepipedeInertiaTensor(25, 100, DEFAULT_CHOCOLAT_MASS);



    }


}
