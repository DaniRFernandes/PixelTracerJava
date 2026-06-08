package pixeltracer;

/**
 * Zone de dessin (équivalent de area.c)
 */
public class Area {

    public long   id;
    public String name;
    public int    width;
    public int    height;
    public char[][] grid;           // grille de rendu (rows = height, cols = width)
    public LinkedList<Layer> layers;
    public char   emptyChar = '.';
    public char   fullChar  = '@';

    // -------------------------------------------------------
    // Constructeur / destruction
    // -------------------------------------------------------
    public Area(int width, int height, long id, String name) {
        this.width  = width;
        this.height = height;
        this.id     = id;
        this.name   = name;
        this.layers = Layer.createLayerList();
        this.grid   = new char[height][width];
    }

    // -------------------------------------------------------
    // Gestion de la liste d'areas
    // -------------------------------------------------------
    public static LinkedList<Area> createAreaList() {
        return new LinkedList<>();
    }

    public static void addAreaToList(LinkedList<Area> list, Area area) {
        list.insertTail(area);
    }

    public static void removeAreaFromList(LinkedList<Area> list, Area area) {
        LinkedList.Node<Area> node = list.getFirst();
        while (node != null) {
            if (node.data == area) { list.deleteNode(node); return; }
            node = list.getNext(node);
        }
    }
}
