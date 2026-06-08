package pixeltracer;

/**
 * Générateur d'identifiants uniques (équivalent de id.c)
 */
public class IdGenerator {

    private static long globalId = 0;

    public static long getNextId() {
        return ++globalId;
    }

    public static void setId(long id) {
        globalId = id;
    }

    // TODO: saveId() / loadId() depuis un fichier id.txt
    public static void saveId() { }
    public static void loadId() { }
}
