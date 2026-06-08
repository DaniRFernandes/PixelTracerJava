package pixeltracer;

/**
 * Point d'entrée (équivalent de main.c)
 */
public class Main {

    public static void main(String[] args) {
        PixelTracerApp app = new PixelTracerApp();
        app.init();

        Render.clearScreen();
        Render.drawAllLayers(app.currentArea);
        Render.drawArea(app.currentArea);

        while (true) {
            int err = Command.readExecCommand(app);

            if (err == 0 || err == 6) {
                Render.clearScreen();
                Render.drawAllLayers(app.currentArea);
                Render.drawArea(app.currentArea);
            }
            if (err == 4) {
                break;
            }
            if (err == 5) {
                Render.clearScreen();
            }
            // err 7 ou 8 : on continue sans redessiner
        }

        app.destroy();
    }
}
