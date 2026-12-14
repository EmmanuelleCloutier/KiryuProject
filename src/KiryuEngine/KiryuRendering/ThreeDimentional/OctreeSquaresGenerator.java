package KiryuEngine.KiryuRendering.ThreeDimentional;

import KiryuEngine.KiryuPhysics.Collision.BroadPhase.Octree;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.OctreeNode;
import KiryuEngine.KiryuRendering.utils.ColoredSquare;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OctreeSquaresGenerator {
    private final List<Color> colors = new ArrayList<>();

    /**
     * Initialise le dégradé de couleurs selon la profondeur souhaitée.
     * @param startColor Couleur associée à la profondeur minimale (= 0).
     * @param endColor Couleur associée à la profondeur maximale.
     * @param maxDepth Profondeur maximale.
     */
    public void setColors(Color startColor, Color endColor, int maxDepth) {
        colors.clear();
        colors.add(startColor);

        for (double i = 1; i < maxDepth; i++) {
            double ratio = i / maxDepth;
            Color color = new Color(
                    (int) (startColor.getRed() + (endColor.getRed() - startColor.getRed()) * ratio),
                    (int) (startColor.getGreen() + (endColor.getGreen() - startColor.getGreen()) * ratio),
                    (int) (startColor.getBlue() + (endColor.getBlue() - startColor.getBlue()) * ratio),
                    (int) (startColor.getAlpha() + (endColor.getAlpha() - startColor.getAlpha()) * ratio)
            );
            colors.add(color);
        }
        colors.add(endColor);
    }

    /**
     * Renvoie tous les carrés de l'octree.
     * @param octree Octree.
     * @return Liste des carrés à dessiner, avec position, taille et couleur.
     */
    public List<ColoredSquare> getOctreeColoredSquares(Octree octree) {
        List<ColoredSquare> squares = new ArrayList<>();
        List<OctreeNode> nodes = new ArrayList<>();
        nodes.add(octree.getRoot());

        while (!nodes.isEmpty()) {
            OctreeNode node = nodes.removeFirst();
            ColoredSquare square = new ColoredSquare(
                    node.getCenter(),
                    node.getHalfSize() * 2,
                    colors.get(node.getDepth())
            );
            squares.add(square);

            if (!node.isLeaf())
                nodes.addAll(Arrays.asList(node.getChildren()));
        }
        return squares;
    }
}
