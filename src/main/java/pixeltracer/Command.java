package pixeltracer;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Lecture et exécution des commandes (équivalent de command.c)
 *
 * Codes de retour :
 *   0 = OK (redessiner)
 *   1 = commande inconnue
 *   2 = commande manquante
 *   3 = erreur paramètres
 *   4 = exit
 *   5 = clear screen
 *   6 = plot (redessiner)
 *   7 = help
 *   8 = done (affichage info)
 *   9 = id inconnu
 */
public class Command {

    private static final int MAX_PARAM = 30;

    private static final String[] ERROR_MESSAGES = {
        "",
        "commande inconnue",
        "commande manquante",
        "erreur paramètres, consulter la commande help",
        "exit",
        "clear",
        "plot",
        "~~~ Help ~~~",
        "done",
        "id inconnu dans la liste"
    };

    // -------------------------------------------------------
    // Structure de commande
    // -------------------------------------------------------
    private static class Cmd {
        List<String> strParams  = new ArrayList<>();
        List<Integer> intParams = new ArrayList<>();
        List<Float>   fltParams = new ArrayList<>();
    }

    // -------------------------------------------------------
    // Lecture depuis stdin (remplace readline)
    // -------------------------------------------------------
    private static final Scanner SCANNER = new Scanner(System.in);

    private static Cmd readFromStdin() {
        System.out.print("~> ");
        System.out.flush();
        String line = SCANNER.hasNextLine() ? SCANNER.nextLine() : null;
        Cmd cmd = new Cmd();
        if (line == null || line.isBlank()) return cmd;

        // Commentaires et mise en minuscules
        int hash = line.indexOf('#');
        if (hash >= 0) line = line.substring(0, hash);
        line = line.trim().toLowerCase();
        if (line.isEmpty()) return cmd;

        for (String token : line.split("\\s+")) {
            if (token.isEmpty()) continue;
            if (isInt(token)) {
                cmd.intParams.add(Integer.parseInt(token));
            } else if (isWord(token)) {
                cmd.strParams.add(token);
            } else {
                // token inattendu — on signale l'erreur via deux mots spéciaux
                cmd.strParams.add("error");
                cmd.strParams.add("line");
            }
        }
        return cmd;
    }

    private static boolean isInt(String s) {
        return s.matches("\\d+");
    }

    private static boolean isWord(String s) {
        return s.matches("[a-z]+");
    }

    // -------------------------------------------------------
    // Vérification du nombre de paramètres
    // -------------------------------------------------------
    private static boolean checkParams(Cmd cmd, int nStr, int nInt, int nFlt) {
        return cmd.strParams.size() == nStr
            && cmd.intParams.size() == nInt
            && cmd.fltParams.size() == nFlt;
    }

    private static boolean checkPolygonParams(Cmd cmd) {
        int n = cmd.intParams.size();
        return cmd.strParams.size() == 1
            && n > 0 && n < MAX_PARAM && n % 2 == 0
            && cmd.fltParams.isEmpty();
    }

    // -------------------------------------------------------
    // Aide
    // -------------------------------------------------------
    private static void printHelp() {
        System.out.println("\t**************************************************");
        System.out.println("\t****         VECTOR TEXT-BASED EDITOR         ****");
        System.out.println("\t**************************************************");

        System.out.println("\t==== Control ====");
        System.out.println("\tclear  : clear screen");
        System.out.println("\texit   : exit the program");
        System.out.println("\thelp   : print this help");
        System.out.println("\tplot   : draw screen");

        System.out.println("\t==== Draw shapes ====");
        System.out.println("\tpoint x y          : create point at (x, y)");
        System.out.println("\tline x1 y1 x2 y2   : draw line from (x1,y1) to (x2,y2)");
        System.out.println("\tsquare x y l       : draw square at (x,y) length l");
        System.out.println("\trectangle x y w h  : draw rectangle at (x,y) width w height h");
        System.out.println("\tcircle x y r       : circle center (x,y) radius r");
        System.out.println("\tpolygon x1 y1 ...  : draw polygon");
        System.out.println("\tcurve x1 y1 x2 y2 x3 y3 x4 y4 : draw Bezier curve");

        System.out.println("\t==== Manager ====");
        System.out.println("\tlist {layers, areas, shapes}");
        System.out.println("\tselect {area, layer, shape} {id}");
        System.out.println("\tdelete {area, layer, shape} {id}");
        System.out.println("\tnew {area, layer}");

        System.out.println("\t==== Set ====");
        System.out.println("\tset char {border, background} ascii_code");
        System.out.println("\tset layer {visible, unvisible} {id}");
    }

    // -------------------------------------------------------
    // Boucle principale de lecture / exécution
    // -------------------------------------------------------
    public static int readExecCommand(PixelTracerApp app) {
        int errorNum = 1;
        Cmd cmd = readFromStdin();

        if (cmd.strParams.isEmpty()) {
            errorNum = 2;
            System.out.println(ERROR_MESSAGES[errorNum]);
            return errorNum;
        }

        String name = cmd.strParams.get(0);

        switch (name) {

            // ---- Control ----
            case "exit":
                if (!checkParams(cmd, 1, 0, 0)) { errorNum = 3; break; }
                errorNum = 4;
                break;

            case "clear":
                if (!checkParams(cmd, 1, 0, 0)) { errorNum = 3; break; }
                errorNum = 5;
                break;

            case "plot":
                if (!checkParams(cmd, 1, 0, 0)) { errorNum = 3; break; }
                errorNum = 6;
                break;

            case "help":
                if (!checkParams(cmd, 1, 0, 0)) { errorNum = 3; break; }
                printHelp();
                errorNum = 7;
                break;

            // ---- Formes ----
            case "point":
                if (!checkParams(cmd, 1, 2, 0)) { errorNum = 3; break; }
                app.currentLayer.addShape(
                    Shape.createPoint(cmd.intParams.get(0), cmd.intParams.get(1)));
                errorNum = 0;
                break;

            case "line":
                if (!checkParams(cmd, 1, 4, 0)) { errorNum = 3; break; }
                app.currentLayer.addShape(Shape.createLine(
                    cmd.intParams.get(0), cmd.intParams.get(1),
                    cmd.intParams.get(2), cmd.intParams.get(3)));
                errorNum = 0;
                break;

            case "circle":
                if (!checkParams(cmd, 1, 3, 0)) { errorNum = 3; break; }
                app.currentLayer.addShape(Shape.createCircle(
                    cmd.intParams.get(0), cmd.intParams.get(1), cmd.intParams.get(2)));
                errorNum = 0;
                break;

            case "square":
                if (!checkParams(cmd, 1, 3, 0)) { errorNum = 3; break; }
                app.currentLayer.addShape(Shape.createSquare(
                    cmd.intParams.get(0), cmd.intParams.get(1), cmd.intParams.get(2)));
                errorNum = 0;
                break;

            case "rectangle":
                if (!checkParams(cmd, 1, 4, 0)) { errorNum = 3; break; }
                app.currentLayer.addShape(Shape.createRectangle(
                    cmd.intParams.get(0), cmd.intParams.get(1),
                    cmd.intParams.get(2), cmd.intParams.get(3)));
                errorNum = 0;
                break;

            case "polygon":
                if (!checkPolygonParams(cmd)) { errorNum = 3; break; }
                int[] coords = cmd.intParams.stream().mapToInt(Integer::intValue).toArray();
                Shape poly = Shape.createPolygon(coords);
                if (poly == null) { errorNum = 3; break; }
                app.currentLayer.addShape(poly);
                errorNum = 0;
                break;

            case "curve":
                if (!checkParams(cmd, 1, 8, 0)) { errorNum = 3; break; }
                app.currentLayer.addShape(Shape.createCurve(
                    cmd.intParams.get(0), cmd.intParams.get(1),
                    cmd.intParams.get(2), cmd.intParams.get(3),
                    cmd.intParams.get(4), cmd.intParams.get(5),
                    cmd.intParams.get(6), cmd.intParams.get(7)));
                errorNum = 0;
                break;

            // ---- LIST ----
            case "list":
                if (!checkParams(cmd, 2, 0, 0)) { errorNum = 3; break; }
                errorNum = execList(cmd, app);
                break;

            // ---- NEW ----
            case "new":
                if (!checkParams(cmd, 2, 0, 0)) { errorNum = 3; break; }
                errorNum = execNew(cmd, app);
                break;

            // ---- SELECT ----
            case "select":
                if (!checkParams(cmd, 2, 1, 0)) { errorNum = 3; break; }
                errorNum = execSelect(cmd, app);
                break;

            // ---- DELETE ----
            case "delete":
                if (!checkParams(cmd, 2, 1, 0)) { errorNum = 3; break; }
                errorNum = execDelete(cmd, app);
                break;

            // ---- SET ----
            case "set":
                if (!checkParams(cmd, 3, 1, 0)) { errorNum = 3; break; }
                errorNum = execSet(cmd, app);
                break;

            default:
                errorNum = 1;
        }

        System.out.println(ERROR_MESSAGES[errorNum]);
        return errorNum;
    }

    // -------------------------------------------------------
    // Sous-commandes
    // -------------------------------------------------------
    private static int execList(Cmd cmd, PixelTracerApp app) {
        String what = cmd.strParams.get(1);
        switch (what) {
            case "areas": {
                LinkedList.Node<Area> node = app.listArea.getFirst();
                while (node != null) {
                    Area a = node.data;
                    System.out.printf(" %s %3d %s%n",
                        (a == app.currentArea ? "*" : "-"), a.id, a.name);
                    node = app.listArea.getNext(node);
                }
                return 8;
            }
            case "layers": {
                LinkedList.Node<Layer> node = app.currentArea.layers.getFirst();
                while (node != null) {
                    Layer l = node.data;
                    char vis = (l.visible == Layer.LAYER_VISIBLE) ? 'V' : 'H';
                    System.out.printf(" %s %3d (%c) %s%n",
                        (l == app.currentLayer ? "*" : "-"), l.id, vis, l.name);
                    node = app.currentArea.layers.getNext(node);
                }
                return 8;
            }
            case "shapes": {
                String[] typeNames = {"POINT","LINE","SQUARE","RECTANGLE","CIRCLE","POLYGON","CURVE"};
                LinkedList.Node<Shape> node = app.currentLayer.shapes.getFirst();
                while (node != null) {
                    Shape s = node.data;
                    System.out.printf(" %s %3d : %s %s%n",
                        (s == app.currentShape ? "*" : "-"),
                        s.id, typeNames[s.shapeType.ordinal()], s.toString());
                    node = app.currentLayer.shapes.getNext(node);
                }
                return 8;
            }
            default:
                return 3;
        }
    }

    private static int execNew(Cmd cmd, PixelTracerApp app) {
        String what = cmd.strParams.get(1);
        if ("area".equals(what)) {
            Area area = new Area(80, 40, IdGenerator.getNextId(), "area_name");
            Area.addAreaToList(app.listArea, area);
            app.currentArea = area;
            Layer layer = Layer.createLayer(IdGenerator.getNextId(), "Layer 1");
            Layer.addLayerToList(area.layers, layer);
            app.currentLayer = layer;
            app.currentShape = null;
            return 8;
        }
        if ("layer".equals(what)) {
            Layer layer = Layer.createLayer(IdGenerator.getNextId(), "layer_name");
            Layer.addLayerToList(app.currentArea.layers, layer);
            app.currentLayer = layer;
            app.currentShape = null;
            return 8;
        }
        return 3;
    }

    private static int execSelect(Cmd cmd, PixelTracerApp app) {
        String what = cmd.strParams.get(1);
        long id = cmd.intParams.get(0);

        if ("area".equals(what)) {
            LinkedList.Node<Area> node = app.listArea.getFirst();
            while (node != null) {
                if (node.data.id == id) {
                    app.currentArea = node.data;
                    LinkedList.Node<Layer> last = app.currentArea.layers.getLast();
                    if (last != null) app.currentLayer = last.data;
                    app.currentShape = null;
                    System.out.printf(" %3d %s : selected%n", node.data.id, node.data.name);
                    return 8;
                }
                node = app.listArea.getNext(node);
            }
            return 9;
        }

        if ("layer".equals(what)) {
            LinkedList.Node<Layer> node = app.currentArea.layers.getFirst();
            while (node != null) {
                if (node.data.id == id) {
                    app.currentLayer = node.data;
                    app.currentShape = null;
                    return 8;
                }
                node = app.currentArea.layers.getNext(node);
            }
            return 9;
        }

        if ("shape".equals(what)) {
            LinkedList.Node<Shape> node = app.currentLayer.shapes.getFirst();
            while (node != null) {
                if (node.data.id == id) {
                    app.currentShape = node.data;
                    return 8;
                }
                node = app.currentLayer.shapes.getNext(node);
            }
            return 9;
        }

        return 3;
    }

    private static int execDelete(Cmd cmd, PixelTracerApp app) {
        String what = cmd.strParams.get(1);
        long id = cmd.intParams.get(0);

        if ("shape".equals(what)) {
            LinkedList.Node<Shape> node = app.currentLayer.shapes.getFirst();
            while (node != null) {
                if (node.data.id == id) {
                    app.currentLayer.shapes.deleteNode(node);
                    app.currentShape = null;
                    return 8;
                }
                node = app.currentLayer.shapes.getNext(node);
            }
            return 9;
        }
        return 3;
    }

    private static int execSet(Cmd cmd, PixelTracerApp app) {
        String sub1 = cmd.strParams.get(1);
        String sub2 = cmd.strParams.get(2);
        int val = cmd.intParams.get(0);

        if ("char".equals(sub1)) {
            if ("border".equals(sub2)) {
                app.currentArea.fullChar = (char) val;
                return 0;
            }
            if ("background".equals(sub2)) {
                app.currentArea.emptyChar = (char) val;
                return 0;
            }
            return 3;
        }

        if ("layer".equals(sub1)) {
            if ("visible".equals(sub2) || "unvisible".equals(sub2)) {
                LinkedList.Node<Layer> node = app.currentArea.layers.getFirst();
                while (node != null) {
                    if (node.data.id == val) {
                        if ("visible".equals(sub2)) node.data.setVisible();
                        else                        node.data.setInvisible();
                        return 0;
                    }
                    node = app.currentArea.layers.getNext(node);
                }
                return 9;
            }
        }

        return 3;
    }
}
