package pixeltracer;

/**
 * Calque de dessin (équivalent de layers.h / layers.c).
 * Implémentation complète à venir — stub minimal pour compiler.
 */
public class Layer {

    public static final int LAYER_VISIBLE   = 1;
    public static final int LAYER_INVISIBLE = 0;

    public long   id;
    public String name;
    public int    visible;
    public LinkedList<Shape> shapes;

    public Layer(long id, String name) {
        this.id      = id;
        this.name    = name;
        this.visible = LAYER_VISIBLE;
        this.shapes  = new LinkedList<>();
    }

    public void addShape(Shape shape) {
        shapes.insertTail(shape);
    }

    public void setVisible()   { this.visible = LAYER_VISIBLE; }
    public void setInvisible() { this.visible = LAYER_INVISIBLE; }

    // -------------------------------------------------------
    // Gestion de la liste de layers
    // -------------------------------------------------------
    public static LinkedList<Layer> createLayerList() {
        return new LinkedList<>();
    }

    public static void addLayerToList(LinkedList<Layer> list, Layer layer) {
        list.insertTail(layer);
    }

    public static Layer createLayer(long id, String name) {
        return new Layer(id, name);
    }
}
