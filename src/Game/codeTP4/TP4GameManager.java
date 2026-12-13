package Game.codeTP4;

import KiryuEngine.KiryuMath.Quaternion;
import KiryuEngine.KiryuMath.Vector3;

import KiryuEngine.KiryuPhysics.Collision.BroadPhase.OctreeNode;
import KiryuEngine.KiryuPhysics.World;
import KiryuEngine.KiryuRendering.ThreeDimentional.Mesh;
import KiryuEngine.KiryuRendering.ThreeDimentional.MeshRenderer;
import KiryuEngine.KiryuRendering.ThreeDimentional.OctreeSpheresGenerator;
import KiryuEngine.KiryuRendering.utils.ColoredSphere;
import processing.core.PApplet;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;



public class TP4GameManager {

    private final PApplet sketch;
    private final World world;

    private final int[] score = {0, 0}; //équipe blue : 0, équipe rouge : 1
    private boolean meshThrow = false; //Est ce que un mesh est dans les airs
    private final TerrainTP4 terrain;

    //Mesh
    MeshRenderer meshRenderer;

    //Paramètre initiaux du projectile
    private final Vector3 projectileOrigin; //Position initiale du projectile
    private Vector3 startShootPosition;
    float rotation = 0;

    //Projectile
    private final Projectile3DTP4[] projectiles = new Projectile3DTP4[7]; //projectile lancé
    int currentProjectile = 0;

    //Tracé du projectile
    private final List<Vector3> projectileTrace = new ArrayList<>();
    private int compteur = 0;

    // Récupérateur de cercles pour le tracé de l'octree
    private final OctreeSpheresGenerator octreeSpheres = new OctreeSpheresGenerator();

    //pas besoin de ca, c'est dans le world
    //collision
//    private BroadPhase broadPhase;
//    private NarrowPhase narrowPhase = new NarrowPhase();

    public TP4GameManager(PApplet sketch) {

        this.sketch = sketch;

        world = new World();
        world.isGravityAllowed(true);

        world.setBroadPhaseEnabled(true);
        world.setNarrowPhaseEnabled(true);


        this.terrain = new TerrainTP4(
            sketch.height*0.95f,
                this.sketch.width,
                1000, world
        );


        octreeSpheres.setColors(Color.BLUE, Color.RED, OctreeNode.MAX_DEPTH);


        meshRenderer = new MeshRenderer(this.sketch);
        this.projectileOrigin = new Vector3(sketch.width*0.20f,sketch.height/2f, 0);
        setupMesh();

        //cette partie est inutile la broad phase est initialiser dans le world
        // meme chose pour la narrow phase, il faut juste les enable comme
        // a la ligne 62-63

        //Détection de collision
        //Initialiser le broadPhase
//        this.broadPhase = new BroadPhase(
//                new Vector3(sketch.width/2, sketch.height/2, 0),
//                Math.max(sketch.width/2, sketch.height/2) + 100);

    }

    public void setupMesh(){

        Mesh [] meshs = new Mesh[7];
        Projectile3DTypeTP4[] projectilesType = new Projectile3DTypeTP4[7];

        meshs[0] = new Mesh("src/Game/data/models/cochonet/cochonet.obj");
        meshRenderer.addMesh(meshs[0]);
        projectilesType[0] = Projectile3DTypeTP4.COCHONET;


        meshs[1] = new Mesh("src/Game/data/models/fruit/fruit_blue.obj");
        meshRenderer.addMesh(meshs[1]);
        projectilesType[1] = Projectile3DTypeTP4.FRUIT;

        meshs[2] = new Mesh("src/Game/data/models/fruit/red_fruit.obj");
        meshRenderer.addMesh(meshs[2]);
        projectilesType[2] = Projectile3DTypeTP4.FRUIT;

        meshs[3] = new Mesh("src/Game/data/models/conserve/conserve_blue.obj");
        meshRenderer.addMesh(meshs[3]);
        projectilesType[3] = Projectile3DTypeTP4.CONSERVE;


        meshs[4] = new Mesh("src/Game/data/models/conserve/conserve_red.obj");
        meshRenderer.addMesh(meshs[4]);
        projectilesType[4] = Projectile3DTypeTP4.CONSERVE;

        meshs[5] = new Mesh("src/Game/data/models/chocolat/chocolate_blue.obj");
        meshRenderer.addMesh(meshs[5]);
        projectilesType[5] = Projectile3DTypeTP4.CHOCOLAT;

        meshs[6] = new Mesh("src/Game/data/models/chocolat/chocolate_red.obj");
        meshRenderer.addMesh(meshs[6]);
        projectilesType[6] = Projectile3DTypeTP4.CHOCOLAT;

        for (int i = 0; i < projectiles.length; i++)
            projectiles[i] = new Projectile3DTP4(
                this.projectileOrigin,
                new Quaternion(),
                projectilesType[i],
                meshs[i]
            );

    }

//Update

    public void update(float deltaTime) {

        System.out.println("av : " + projectiles[0].getRigidBody().getPosition());
        world.updatePhysics(deltaTime);
        System.out.println("ap : " + projectiles[0].getRigidBody().getPosition());
        //updateCollisionDetection();

        //Un Projectile est lancé
        if (this.meshThrow) {

            compteur++;
            if (compteur > 100) {
                this.projectileTrace.add(projectiles[currentProjectile-1].getReferencePoint());
            }

            ///A RETIRER QUAND ON AURA MIS 4 RIGIDBODY SUR CHAQUE MUR //TODO
            //On veut lancer le cochonet sur le terrain
            if (isProjectileOutsideScreen()) {
                currentProjectile -= 1;
                projectiles[currentProjectile].reloadProjectile(
                        world,
                        projectileOrigin,
                        Quaternion.fromAxisAngle(Vector3.UP_VECTOR.copy(), rotation));
                this.meshThrow = false;
            }

            else if (terrain.checkOnGround(this.projectiles[currentProjectile-1].getPos())) {
                this.meshThrow = false;
            }

            List<ColoredSphere> octreeColoredSpheres = octreeSpheres.getOctreeColoredSpheres(world.getBroadPhase().getOctree());
            for (ColoredSphere sphere : octreeColoredSpheres) {
                //IO.println(sphere);
                sketch.pushMatrix();
                sketch.translate(
                        (float) sphere.getCenter().x,
                        (float) sphere.getCenter().y,
                        (float) sphere.getCenter().z
                );
                sketch.fill(sphere.getColor().getRGB());
                sketch.sphere((float) sphere.getRadius());
                sketch.popMatrix();
            }

        }
        if (!this.meshThrow) {
            if (currentProjectile >= projectiles.length) {
                
                this.computeScore();
                this.resetGame();

            }
        }

    }

    /**
     * Détermine l'équipe gagnante et modifie le score en conséquence
     */
    public void computeScore() {
        double minDistance = this.projectiles[0].getPos().distance(this.projectiles[1].getPos());
        int minId = 1;

        for (int i = 2; i < projectiles.length; i++) {
            double dist = this.projectiles[0].getPos().distance(this.projectiles[i].getPos());
            if (dist < minDistance) {
                minDistance = dist;
                minId = i;
            }
        }

        score[(minId+1)%2]++;
    }

    /**
     * Permet de réinitialiser le jeu entre deux parties (n'affecte pas le score)
     */
    public void resetGame() {

        for (Projectile3DTP4 projectile : projectiles) {
            projectile.reloadProjectile(
                world,
                projectileOrigin,
                Quaternion.fromAxisAngle(Vector3.UP_VECTOR.copy(), rotation));
        }
        this.currentProjectile = 0;
    }

    //le world update deja les collisions

//    public void updateCollisionDetection() {
//        /**
//        //Détection de projectile entre eux
//        List<RigidBody> rigidBodies = new ArrayList<>();
//        for (int i = 0; i < currentProjectile; i++) {
//            rigidBodies.add(projectiles[i].getRigidBody());
//        }
//
//        Set<CollisionPair> pairs = this.broadPhase.detectCollisions(rigidBodies);
//
//         //for all pair in pairs
//         //si narrowPhase.intersect(pair.getA, pair.getB) : résolve la collision
//
//        if (pairs.size() > 0) System.out.println("Pairs: " + pairs.size());
//         */
//
//        //Collision plan-projectile
//
//        for (int i = 0; i < currentProjectile; i++) {
//            if (terrain.intersect(narrowPhase, (BoxCollider3D)projectiles[i].getRigidBody().getCollider()) != null) {
//                //System.out.println("num proj : " + i + " - terrain");
//            }
//        }
//
//
//    }

//draw

    public void draw() {

        sketch.background(125);
        sketch.lights();

        sketch.camera(
            sketch.width/2f,
                sketch.height/2f,
            1000,
            sketch.width/2f,
            sketch.height/2f,
            0,
            0,
            1,
            0
        );

        //draw le terrain
        terrain.draw_terrain(sketch);

        //draw the projectiles
        for (int i = 0; i < this.currentProjectile; i++) {
            this.projectiles[i].drawProjectile(this.meshRenderer);
        }
        drawProjBeforeShoot();

        //draw trace
        if (meshThrow) {
            for (Vector3 v : projectileTrace) {
                sketch.pushMatrix();
                sketch.translate((float) v.x, (float) v.y, (float) v.z);
                sketch.sphere(2);
                sketch.popMatrix();
            }
        }

        //draw the ui
        this.drawUI();


    }

    public void drawUI() {

        sketch.hint(sketch.DISABLE_DEPTH_TEST);
        sketch.camera();
        sketch.ortho();

        //Draw Score
        String scoreText = "Bleu: " + score[0] + " - Rouge: "  + score[1];

        sketch.textSize(32);
        sketch.fill(255);
        sketch.text(scoreText, sketch.width/2f, 32);

        //Tracer la visé
        if (this.startShootPosition != null) {
            sketch.line((float)this.startShootPosition.x, (float)this.startShootPosition.y, sketch.mouseX, sketch.mouseY);
        }


        sketch.hint(sketch.ENABLE_DEPTH_TEST);
    }


    //Input

    public void startShoot() {
        if (!this.meshThrow ) {
            this.startShootPosition = new Vector3(sketch.mouseX, sketch.mouseY, 0);
        }
    }

    //Shoot the projectiles
    public void shoot() {

        if (!this.meshThrow && this.startShootPosition != null) {

            this.projectileTrace.clear();
            this.meshThrow = true;

            //Calcul de la trajectoire
            Vector3 endShootPosition = new Vector3(sketch.mouseX, sketch.mouseY, 0);
            Vector3 shootForce = this.startShootPosition.copy().sub(endShootPosition);
            this.projectiles[currentProjectile].hit(startShootPosition, shootForce, world);
            this.projectiles[currentProjectile].setReferencePoint(startShootPosition);

            this.startShootPosition = null;
            currentProjectile ++;
        }
    }


    public void drawProjBeforeShoot(){

        if (this.currentProjectile < projectiles.length && !meshThrow) {
            if (startShootPosition == null) rotation += 1;
            Quaternion quat = Quaternion.fromAxisAngle(
                    Vector3.UP_VECTOR.copy(),
                    rotation
            );

            this.projectiles[currentProjectile].setRotation(quat);
            this.projectiles[currentProjectile].drawProjectile(this.meshRenderer);
        }

    }

    private boolean isProjectileOutsideScreen() {
        Vector3 position = this.projectiles[currentProjectile-1].getPos();
        System.out.println(((position.x < 0) || (position.x > sketch.width)) + " pos " + position.toString());
        return (position.x < 0) || (position.x > sketch.width);
    }
}
