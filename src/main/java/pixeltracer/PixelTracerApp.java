package pixeltracer;

/**
 * Structure principale de l'application (équivalent de pixel_tracer.c)
 */
public class PixelTracerApp {

    public LinkedList<Area> listArea;
    public Area    currentArea;
    public Layer   currentLayer;
    public Shape   currentShape;

    // -------------------------------------------------------
    // Initialisation
    // -------------------------------------------------------
    public void init() {
        listArea = Area.createAreaList();

        Area area = new Area(80, 40, IdGenerator.getNextId(), "Area1");
        Area.addAreaToList(listArea, area);
        currentArea = area;

        Layer layer = Layer.createLayer(IdGenerator.getNextId(), "Layer 1");
        Layer.addLayerToList(area.layers, layer);
        currentLayer = layer;

        currentShape = null;
    }

    // -------------------------------------------------------
    // Libération
    // -------------------------------------------------------
    public void destroy() {
        listArea     = null;
        currentArea  = null;
        currentLayer = null;
        currentShape = null;
    }
}
