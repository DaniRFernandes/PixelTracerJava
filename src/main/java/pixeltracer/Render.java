package pixeltracer;

/**
 * Moteur de rendu (équivalent de render.c)
 */
public class Render {

    private static final char EMPTY_CELL = 0;
    private static final char FULL_CHAR  = '#';

    // -------------------------------------------------------
    // Efface la grille (met toutes les cellules à EMPTY)
    // -------------------------------------------------------
    public static void clearArea(Area area) {
        for (int i = 0; i < area.height; i++) {
            for (int j = 0; j < area.width; j++) {
                area.grid[i][j] = EMPTY_CELL;
            }
        }
    }

    // -------------------------------------------------------
    // Affiche la grille dans stdout
    // -------------------------------------------------------
    public static void drawArea(Area area) {
        for (int i = 0; i < area.height; i++) {
            for (int j = 0; j < area.width; j++) {
                if (area.grid[i][j] == EMPTY_CELL) {
                    System.out.print(area.emptyChar);
                } else {
                    System.out.print(area.fullChar);
                }
            }
            System.out.println();
        }
    }

    // -------------------------------------------------------
    // Efface le terminal
    // -------------------------------------------------------
    public static void clearScreen() {
        System.out.print("\033[H\033[J");
        System.out.flush();
    }

    // -------------------------------------------------------
    // Dessine toutes les couches visibles d'une area
    // -------------------------------------------------------
    public static void drawAllLayers(Area area) {
        clearArea(area);
        LinkedList.Node<Layer> layerNode = area.layers.getFirst();
        while (layerNode != null) {
            Layer layer = layerNode.data;
            if (layer.visible == Layer.LAYER_VISIBLE) {
                drawLayerShapes(area, layer);
            }
            layerNode = area.layers.getNext(layerNode);
        }
    }

    // -------------------------------------------------------
    // Dessine toutes les formes d'une couche dans la grille
    // -------------------------------------------------------
    public static void drawLayerShapes(Area area, Layer layer) {
        LinkedList.Node<Shape> shapeNode = layer.shapes.getFirst();
        while (shapeNode != null) {
            Shape shape = shapeNode.data;
            LinkedList<PixelRenderer.Pixel> pixels = PixelRenderer.createShapeToPixels(shape);
            if (pixels != null) {
                LinkedList.Node<PixelRenderer.Pixel> pxNode = pixels.getFirst();
                while (pxNode != null) {
                    PixelRenderer.Pixel px = pxNode.data;
                    // ATTENTION : dans le C, px.px = ligne (row), px.py = colonne (col)
                    if (px.px >= 0 && px.px < area.height &&
                        px.py >= 0 && px.py < area.width) {
                        area.grid[px.px][px.py] = FULL_CHAR;
                    }
                    pxNode = pixels.getNext(pxNode);
                }
            }
            shapeNode = layer.shapes.getNext(shapeNode);
        }
    }
}
