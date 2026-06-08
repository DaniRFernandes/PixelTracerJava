package pixeltracer;

/**
 * Pixel et conversion forme → pixels (équivalent de pixel.c)
 */
public class PixelRenderer {

    // -------------------------------------------------------
    // Pixel
    // -------------------------------------------------------
    public static class Pixel {
        public int px, py, color;
        public Pixel(int px, int py, int color) {
            this.px = px; this.py = py; this.color = color;
        }
    }

    // -------------------------------------------------------
    // Point d'entrée : forme → liste de pixels
    // -------------------------------------------------------
    public static LinkedList<Pixel> createShapeToPixels(Shape shape) {
        if (shape.geometry == null) return null;
        LinkedList<Pixel> lst = new LinkedList<>();

        switch (shape.shapeType) {
            case POINT:     pixelPoint(shape, lst);     break;
            case LINE:      pixelLine(shape, lst);      break;
            case SQUARE:    pixelSquare(shape, lst);    break;
            case RECTANGLE: pixelRectangle(shape, lst); break;
            case CIRCLE:    pixelCircle(shape, lst);    break;
            case POLYGON:   pixelPolygon(shape, lst);   break;
            case CURVE:     pixelCurve(shape, lst);     break;
        }
        return lst;
    }

    // -------------------------------------------------------
    // Algorithme de Bresenham (draw_segment)
    // -------------------------------------------------------
    private static void drawSegment(int x, int y, int dx, int dy,
                                    Shape.Color color, LinkedList<Pixel> lst) {
        int c = colorToInt(color);
        int xinc = (dx > 0) ? 1 : -1;
        int yinc = (dy > 0) ? 1 : -1;
        dx = Math.abs(dx);
        dy = Math.abs(dy);

        lst.insertTail(new Pixel(x, y, c));

        if (dx > dy) {
            int cumul = dx / 2;
            for (int i = 1; i <= dx; i++) {
                x += xinc;
                cumul += dy;
                if (cumul >= dx) { cumul -= dx; y += yinc; }
                lst.insertTail(new Pixel(x, y, c));
            }
        } else {
            int cumul = dy / 2;
            for (int i = 1; i <= dy; i++) {
                y += yinc;
                cumul += dx;
                if (cumul >= dy) { cumul -= dy; x += xinc; }
                lst.insertTail(new Pixel(x, y, c));
            }
        }
    }

    // -------------------------------------------------------
    // Formes
    // -------------------------------------------------------
    private static void pixelPoint(Shape shape, LinkedList<Pixel> lst) {
        Shape.Point p = (Shape.Point) shape.geometry;
        lst.insertTail(new Pixel(p.x, p.y, colorToInt(shape.color)));
    }

    private static void pixelLine(Shape shape, LinkedList<Pixel> lst) {
        Shape.Line l = (Shape.Line) shape.geometry;
        drawSegment(l.p1.x, l.p1.y,
                    l.p2.x - l.p1.x, l.p2.y - l.p1.y,
                    shape.color, lst);
    }

    private static void pixelSquare(Shape shape, LinkedList<Pixel> lst) {
        Shape.Square sq = (Shape.Square) shape.geometry;
        int x = sq.p1.x, y = sq.p1.y, l = sq.length;
        drawSegment(x,     y,     l - 1, 0,     shape.color, lst);
        drawSegment(x,     y,     0,     l - 1, shape.color, lst);
        drawSegment(x,     y + l - 1, l - 1, 0, shape.color, lst);
        drawSegment(x + l - 1, y, 0, l - 1,     shape.color, lst);
    }

    private static void pixelRectangle(Shape shape, LinkedList<Pixel> lst) {
        Shape.Rectangle r = (Shape.Rectangle) shape.geometry;
        int x = r.p1.x, y = r.p1.y, w = r.width, h = r.height;
        drawSegment(x,     y,     0,     w - 1, shape.color, lst);
        drawSegment(x,     y,     h - 1, 0,     shape.color, lst);
        drawSegment(x,     y + w - 1, h - 1, 0, shape.color, lst);
        drawSegment(x + h - 1, y, 0, w - 1,     shape.color, lst);
    }

    private static void pixelCircle(Shape shape, LinkedList<Pixel> lst) {
        Shape.Circle c = (Shape.Circle) shape.geometry;
        int cx = c.center.x, cy = c.center.y, r = c.radius;
        int x = 0, y = r, d = r - 1;
        int col = colorToInt(shape.color);

        while (y >= x) {
            lst.insertTail(new Pixel(cx + x, cy + y, col));
            lst.insertTail(new Pixel(cx + y, cy + x, col));
            lst.insertTail(new Pixel(cx - x, cy + y, col));
            lst.insertTail(new Pixel(cx - y, cy + x, col));
            lst.insertTail(new Pixel(cx + x, cy - y, col));
            lst.insertTail(new Pixel(cx + y, cy - x, col));
            lst.insertTail(new Pixel(cx - x, cy - y, col));
            lst.insertTail(new Pixel(cx - y, cy - x, col));

            if (d >= 2 * x) {
                d -= 2 * x + 1; x++;
            } else if (d < 2 * (r - y)) {
                d += 2 * y - 1; y--;
            } else {
                d += 2 * (y - x - 1); y--; x++;
            }
        }
    }

    private static void pixelPolygon(Shape shape, LinkedList<Pixel> lst) {
        Shape.Polygon poly = (Shape.Polygon) shape.geometry;
        for (int i = 1; i < poly.n; i++) {
            Shape.Point p1 = poly.points[i - 1];
            Shape.Point p2 = poly.points[i];
            drawSegment(p1.x, p1.y, p2.x - p1.x, p2.y - p1.y, shape.color, lst);
        }
    }

    // -------------------------------------------------------
    // Courbe de Bézier (algorithme de De Casteljau)
    // -------------------------------------------------------
    private static double[] calcMedian(double[] p1, double[] p2, double t) {
        return new double[]{ p1[0] * (1 - t) + p2[0] * t,
                             p1[1] * (1 - t) + p2[1] * t };
    }

    private static double[] casteljau(double[][] points, double t) {
        double[][] tmp = new double[points.length][2];
        for (int i = 0; i < points.length; i++) {
            tmp[i] = new double[]{ points[i][0], points[i][1] };
        }
        for (int i = tmp.length - 1; i > 0; i--) {
            for (int j = 0; j < i; j++) {
                tmp[j] = calcMedian(tmp[j], tmp[j + 1], t);
            }
        }
        return tmp[0];
    }

    private static void pixelCurve(Shape shape, LinkedList<Pixel> lst) {
        Shape.Curve curve = (Shape.Curve) shape.geometry;
        double[][] pts = {
            { curve.p1.x, curve.p1.y },
            { curve.p2.x, curve.p2.y },
            { curve.p3.x, curve.p3.y },
            { curve.p4.x, curve.p4.y }
        };
        int col = colorToInt(shape.color);
        for (double t = 0; t < 1.0; t += 0.0001) {
            double[] p = casteljau(pts, t);
            lst.insertTail(new Pixel((int) p[0], (int) p[1], col));
        }
    }

    // -------------------------------------------------------
    // Utilitaire
    // -------------------------------------------------------
    private static int colorToInt(Shape.Color c) {
        return c.ordinal();
    }
}
