package Game.codeTP4;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BoxCollider3D;
import KiryuEngine.KiryuPhysics.RigidBody;
import processing.core.PApplet;

public class TerrainTP4 {

    float y; //Position en hauteur du terrain
    float depth;
    float width;

    RigidBody sol;

    public TerrainTP4(float y, float width, float depth) {
        this.y = y;
        this.width = width;
        this.depth = depth;

        this.sol = new RigidBody(1,
                new Vector3(width/2, this.y, 0),
                Vector3.ZERO_VECTOR.copy(),
                new BoxCollider3D(width, 5, depth)
                );
    }

    public void draw_terrain(PApplet sketch) {

        sketch.pushMatrix();

        sketch.stroke(255);

        sketch.translate(width/2, this.y, 0);
        sketch.fill(75,0,0);
        sketch.box(width, 5, depth);

        sketch.popMatrix();

    }

    /**
     * Renvoi si le projectile a touché ou dépassé le sol
     * @param pos : la position du projectile
     * @return
     */
    public boolean checkOnGround(Vector3 pos) {
        return pos.y > this.y;

    }

    public RigidBody getSol() {
        return sol;
    }
}
