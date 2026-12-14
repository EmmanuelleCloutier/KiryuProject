package KiryuEngine.KiryuRendering.ThreeDimentional;

import KiryuEngine.KiryuMath.Vector3;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.Octree;
import KiryuEngine.KiryuPhysics.Collision.BroadPhase.OctreeNode;
import KiryuEngine.KiryuRendering.utils.ColoredSquare;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OctreeSquaresGenerator {
    private final List<Color> colors = new ArrayList<>();
    private final Color startColor;
    private final Color endColor;

    /**
     * Crée un OctreeSquaresGenerator pour générer les carrés de l'octree à dessiner.
     * @param startColor Première couleur du dégradé.
     * @param endColor Dernière couleur du dégradé.
     */
    public OctreeSquaresGenerator(Color startColor, Color endColor) {
        this.startColor = startColor;
        this.endColor = endColor;
    }

    /**
     * Initialise le dégradé de couleurs selon la quantité de nuances souhaitée.
     * @param leafNode Numéro du nœud à colorer.
     * @param nbLeafNodes Total de nœuds à colorer.
     */
    private Color getNodeColor(int leafNode, int nbLeafNodes) {
        if (leafNode == 0)
            return startColor;
        else if (leafNode + 1 == nbLeafNodes)
            return endColor;

        double ratio = ((double) leafNode) / (nbLeafNodes - 1);
        int red = (int) (startColor.getRed() + (endColor.getRed() - startColor.getRed()) * ratio);
        int green = (int) (startColor.getGreen() + (endColor.getGreen() - startColor.getGreen()) * ratio);
        int blue = (int) (startColor.getBlue() + (endColor.getBlue() - startColor.getBlue()) * ratio);
        int alpha = (int) (startColor.getAlpha() + (endColor.getAlpha() - startColor.getAlpha()) * ratio);

        return new Color(red, green, blue, alpha);
    }

    /**
     * Renvoie la liste des nœuds feuilles de l'octree.
     * @param octree Octree.
     * @return Liste de nœuds.
     */
    private List<OctreeNode> getLeafNodes(Octree octree) {
        List<OctreeNode> nodes = new ArrayList<>();
        List<OctreeNode> leafNodes = new ArrayList<>();
        nodes.add(octree.getRoot());

        while (!nodes.isEmpty()) {
            OctreeNode node = nodes.removeFirst();

            // Si le nœud a des enfants, on regarde ses enfants
            // Sinon, on l'ajoute à la liste des carrés à dessiner
            if (node.isLeaf())
                leafNodes.add(node);
            else {
                nodes.addAll(Arrays.asList(node.getChildren()));
            }
        }
        return leafNodes;
    }

    /**
     * Renvoie tous les carrés de l'octree. Ne prend que les carrés représentant les feuilles.
     * @param octree Octree.
     * @return Liste des carrés à dessiner, avec position, taille et couleur.
     */
    public List<ColoredSquare> getOctreeColoredSquares(Octree octree) {
        List<ColoredSquare> squares = new ArrayList<>();

        List<OctreeNode> leafNodes = getLeafNodes(octree);
        if (leafNodes.isEmpty())
            return squares;

        // Crée un dégradé et assigne chaque couleur à un nœud de l'octree
        int nbLeafNodes = leafNodes.size();
        for (int i = 0; i < nbLeafNodes; i++) {
            Color color = getNodeColor(i, nbLeafNodes);

            OctreeNode node = leafNodes.get(i);
            ColoredSquare square = new ColoredSquare(
                    node.getCenter(),
                    node.getHalfSize() * 2,
                    color
            );
            squares.add(square);
        }

        return squares;
    }

    /**
     * Renvoie les carrés de l'octree, sans prendre en compte ceux qui diffèrent seulement par leur coordonnée Z.
     * @param octree Octree.
     * @param z Coordonnée Z à appliquer à tous les carrés.
     * @return Liste des carrés à dessiner, avec position, taille et couleur.
     */
    public List<ColoredSquare> getOctreeColoredSquaresOnXY(Octree octree, double z) {
        List<ColoredSquare> sortedSquares = new ArrayList<>();
        List<ColoredSquare> squares = getOctreeColoredSquares(octree);
        List<Vector3> coords = new ArrayList<>();

        while (!squares.isEmpty()) {
            ColoredSquare square = squares.removeFirst();
            Vector3 squareCoords = new Vector3(
                    square.getPosition().x,
                    square.getPosition().y,
                    z
            );

            if (!coords.contains(squareCoords)) {
                coords.add(squareCoords);
                sortedSquares.add(new ColoredSquare(
                        squareCoords,
                        square.getSize(),
                        square.getColor()
                ));
            }
        }

        return sortedSquares;
    }
}
