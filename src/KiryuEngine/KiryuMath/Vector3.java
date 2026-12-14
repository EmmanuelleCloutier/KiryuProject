package KiryuEngine.KiryuMath;

import static java.lang.Math.sqrt;

public class Vector3 {
    public static final Vector3 ZERO_VECTOR = new Vector3(0,0,0);
    public static final Vector3 ONES_VECTOR = new Vector3(1,1,1);
    public static final Vector3 UNIT_VECTOR = new Vector3(1/sqrt(3),1/sqrt(3),1/sqrt(3));
    public static final Vector3 UP_VECTOR = new Vector3(0,1,0);
    public static final Vector3 DOWN_VECTOR = new Vector3(0,-1,0);
    public static final Vector3 RIGHT_VECTOR = new Vector3(1,0,0);
    public static final Vector3 LEFT_VECTOR = new Vector3(-1,0,0);
    public static final Vector3 FORWARD_VECTOR = new Vector3(0,0,1);
    public static final Vector3 BACKWARD_VECTOR = new Vector3(0,0,-1);

    // Marge d'erreur pour les vérifications d'égalité (.equals)
    public static final float epsilon = 0.00001f;

    public double x;
    public double y;
    public double z;

    public Vector3() {
        this.x = 0;
        this.y = 0;
        this.z = 0;
    }
    public Vector3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    public Vector3(Vector3 vecteur) {
        this.x = vecteur.x;
        this.y = vecteur.y;
        this.z = vecteur.z;
    }

    public Vector3 copy(){
        return new Vector3(this.x,this.y,this.z);
    }

    /**
     * Remplace les coordonnées du vecteur.
     * @param x Abscisse.
     * @param y Ordonnée.
     * @param z Cote.
     */
    public void set(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    /**
     * Remplace les coordonnées du vecteur.
     * @param other Second vecteur.
     */
    public void set(Vector3 other) {
        this.x = other.x;
        this.y = other.y;
        this.z = other.z;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (!(other instanceof Vector3 vOther))
            return false;

        return this.equals(vOther);
    }

    /**
     * Renvoie si les deux vecteurs ont les mêmes coordonnées.
     * @param other Second vecteur.
     * @return Booléen. <i>"Les deux vecteurs sont égaux."</i>
     */
    public boolean equals(Vector3 other) {
        return Math.abs(this.x - other.x) < epsilon &&
            Math.abs(this.y - other.y) < epsilon &&
            Math.abs(this.z - other.z) < epsilon;
    }

    /**
     * Renvoie si le vecteur possède des coordonnées spécifiques.
     * @param x Abscisse.
     * @param y Ordonnée.
     * @param z Cote.
     * @return Booléen. <i>"Le vecteur possède ces coordonnées."</i>
     */
    public boolean equals(double x, double y, double z) {
        return Math.abs(this.x - x) < epsilon &&
            Math.abs(this.y - y) < epsilon &&
            Math.abs(this.z - z) < epsilon;
    }

    /**
     * Représente le vecteur sous la forme d'une chaîne de caractères.
     * @return Chaîne de caractères (x, y, z), précis à la troisième décimale.
     */
    @Override
    public String toString() {
        return String.format("(%.3f, %.3f, %.3f)", x, y, z);
    }


    /**
     * Calcule la norme (ou longueur) du vecteur au carré.
     * @return Norme <code>L² = x² + y² + z²</code>
     */
    public double getLengthSquared() {
        return x * x + y * y + z * z;
    }

    /**
     * Calcule la norme (ou longueur) du vecteur.
     * @return Norme <code>L = sqrt(x² + y² + z²)</code>
     */
    public double getLength() {
        return sqrt(getLengthSquared());
    }

    /**
     * Calcule la distance au carré entre deux vecteurs.
     * @param other Second vecteur.
     * @return Distance <code>D² = Δx² + Δy² + Δz²</code>
     */
    public double distanceSquared(Vector3 other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        double dz = this.z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    /**
     * Calcule la distance entre deux vecteurs.
     * @param other Second vecteur.
     * @return Distance <code>D = sqrt(Δx² + Δy² + Δz²)</code>
     */
    public double distance(Vector3 other) {
        return Math.sqrt(distanceSquared(other));
    }


    /**
     * Normalise le vecteur actuel.
     * @return Soi, avec une longueur de 1.
     */
    public Vector3 normalize() {

        double lenSq = getLengthSquared();

        if (lenSq <= epsilon) {
            return Vector3.ZERO_VECTOR.copy();
        }

        double invLen = 1.0f / Math.sqrt(lenSq);
        this.x *= invLen;
        this.y *= invLen;
        this.z *= invLen;

        return this;
    }

    /**
     * Normalise le vecteur actuel.
     * @return Soi, avec une longueur de 1.
     */
    public static Vector3 getVectorNormal(Vector3 vector) {

        double lenSq = vector.getLengthSquared();

        if (lenSq <= epsilon) {
            return Vector3.ZERO_VECTOR.copy();
        }

        Vector3 normalizedVector = new Vector3();
        normalizedVector.set(vector);
        double invLen = 1.0f / Math.sqrt(lenSq);
        normalizedVector.x *= invLen;
        normalizedVector.y *= invLen;
        normalizedVector.z *= invLen;

        return normalizedVector;
    }


    /**
     * Multiplie un vecteur par un scalaire.
     * @param val Coefficient à appliquer au vecteur.
     * @return Nouveau vecteur.
     */
    public Vector3 scale(double val) {
         this.x *= val;
         this.y *= val;
         this.z *= val;
         return this;
    }

    /**
     * Retourne le vecteur, équivalent à multiplier par -1.
     * @return Nouveau vecteur.
     */
    public Vector3 reverse() {
        this.x *= -1;
        this.y *= -1;
        this.z *= -1;
        return this;
    }

    /**
     * Ajoute un vecteur.
     * @param other Second vecteur.
     * @return Soi. Vecteur <code>v = v + v2</code>.
     */
    public Vector3 add(Vector3 other) {
        this.x += other.x;
        this.y += other.y;
        this.z += other.z;
        return this;
    }

    /**
     * Soustrait un vecteur.
     * @param other Second vecteur.
     * @return Soi. Vecteur <code>v = v - v2</code>.
     */
    public Vector3 sub(Vector3 other) {
        this.x -= other.x;
        this.y -= other.y;
        this.z -= other.z;
        return this;
    }

    /**
     * Multiplie les deux vecteurs par composantes.
     * @param other Second vecteur.
     * @return Soi. Vecteur <code>v = v * v2</code>.
     */
    public Vector3 mul(Vector3 other) {
        this.x *= other.x;
        this.y *= other.y;
        this.z *= other.z;
        return this;
    }


    /**
     * Calcule le produit scalaire des deux vecteurs.
     * @param other Second vecteur.
     * @return Produit <code>S = xa*xb + ya*yb + za*zb</code>
     */
    public double dotProduct(Vector3 other) {
        return (this.x * other.x) +
                (this.y * other.y) +
                (this.z * other.z);
    }

    /**
     * Calcule le produit vectoriel des deux vecteurs.
     * @param other Second vecteur.
     * @return Nouveau vecteur.
     */
    public Vector3 crossProduct(Vector3 other) {
        double x = this.y*other.z - this.z*other.y;
        double y = this.z*other.x - this.x*other.z;
        double z = this.x*other.y - this.y*other.x;
        return new Vector3(x, y, z);
    }

    /**
     * Renvoie si les deux vecteurs sont orthogonaux/perpendiculaires.
     * @param other Second vecteur.
     * @return Booléen. <i>"Les deux vecteurs sont orthogonaux."</i>
     */
    public boolean isOrthogonal(Vector3 other) {
        return Math.abs(this.dotProduct(other)) < epsilon;
    }

    /**
     * Renvoie si les deux vecteurs sont colinéaires/parallèles.
     * @param other Second vecteur.
     * @return Booléen. <i>"Les deux vecteurs sont colinéaires."</i>
     */
    public boolean isCollinear(Vector3 other) {
        return this.crossProduct(other).equals(Vector3.ZERO_VECTOR);
    }


    public void clear(){
        this.x = 0;
        this.y = 0;
        this.z = 0;
    }

    public Vector3 multiplyMatrix(Matrix3 m) {

        Vector3 res = new Vector3();

        res.x = this.x * m.getElement(0) + this.y * m.getElement(3) + this.z * m.getElement(6);
        res.y = this.x * m.getElement(1) + this.y * m.getElement(4) + this.z * m.getElement(7);
        res.z = this.x * m.getElement(2) + this.y * m.getElement(5) + this.z * m.getElement(8);

        return res;

    }

}
