package pixeltracer;

/**
 * Toutes les formes géométriques (équivalent de shape.h / shape.c)
 */
public class Shape {

    // -------------------------------------------------------
    // Énumérations
    // -------------------------------------------------------
    public enum ShapeType { POINT, LINE, SQUARE, RECTANGLE, CIRCLE, POLYGON, CURVE }
    public enum Color     { BLACK, WHITE, RED, GREEN }

    // -------------------------------------------------------
    // Types géométriques internes
    // -------------------------------------------------------
    public static class Point {
        public int x, y;
        public Point(int x, int y) { this.x = x; this.y = y; }

        @Override public String toString() { return x + " " + y; }
    }

    public static class Line {
        public Point p1, p2;
        public Line(Point p1, Point p2) { this.p1 = p1; this.p2 = p2; }

        @Override public String toString() { return p1 + " " + p2; }
    }

    public static class Square {
        public Point p1;
        public int length;
        public Square(Point p1, int length) { this.p1 = p1; this.length = length; }

        @Override public String toString() { return p1 + " " + length + " " + length; }
    }

    public static class Rectangle {
        public Point p1;
        public int width, height;
        public Rectangle(Point p1, int width, int height) {
            this.p1 = p1; this.width = width; this.height = height;
        }

        @Override public String toString() { return p1 + " " + width + " " + height; }
    }

    public static class Circle {
        public Point center;
        public int radius;
        public Circle(Point center, int radius) { this.center = center; this.radius = radius; }

        @Override public String toString() { return center + " " + radius; }
    }

    public static class Polygon {
        public int n;
        public Point[] points;
        public Polygon(int n) {
            this.n = n;
            this.points = new Point[n];
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (Point p : points) {
                if (p != null) sb.append(p).append(" ");
            }
            return sb.toString().trim();
        }
    }

    public static class Curve {
        public Point p1, p2, p3, p4;
        public Curve(Point p1, Point p2, Point p3, Point p4) {
            this.p1 = p1; this.p2 = p2; this.p3 = p3; this.p4 = p4;
        }

        @Override public String toString() { return p1 + " " + p2 + " " + p3 + " " + p4; }
    }

    // -------------------------------------------------------
    // Champs de Shape
    // -------------------------------------------------------
    public long      id;
    public ShapeType shapeType;
    public Object    geometry;   // Point, Line, Square, Rectangle, Circle, Polygon ou Curve
    public boolean   fill;
    public float     thickness;
    public Color     color;
    public double    rotation;

    // -------------------------------------------------------
    // Constructeur interne
    // -------------------------------------------------------
    private Shape(ShapeType type) {
        this.id        = IdGenerator.getNextId();
        this.shapeType = type;
        this.color     = Color.BLACK;
        this.fill      = false;
        this.thickness = 1.0f;
        this.rotation  = 0.0;
        this.geometry  = null;
    }

    // -------------------------------------------------------
    // Fabriques publiques
    // -------------------------------------------------------
    public static Shape createPoint(int px, int py) {
        Shape s = new Shape(ShapeType.POINT);
        s.geometry = new Point(px, py);
        return s;
    }

    public static Shape createLine(int x1, int y1, int x2, int y2) {
        Shape s = new Shape(ShapeType.LINE);
        s.geometry = new Line(new Point(x1, y1), new Point(x2, y2));
        return s;
    }

    public static Shape createSquare(int px, int py, int length) {
        Shape s = new Shape(ShapeType.SQUARE);
        s.geometry = new Square(new Point(px, py), length);
        return s;
    }

    public static Shape createRectangle(int px, int py, int width, int height) {
        Shape s = new Shape(ShapeType.RECTANGLE);
        s.geometry = new Rectangle(new Point(px, py), width, height);
        return s;
    }

    public static Shape createCircle(int px, int py, int radius) {
        Shape s = new Shape(ShapeType.CIRCLE);
        s.geometry = new Circle(new Point(px, py), radius);
        return s;
    }

    /**
     * @param coords tableau plat [x1, y1, x2, y2, ...] — doit avoir une taille paire
     */
    public static Shape createPolygon(int[] coords) {
        if (coords.length % 2 != 0) return null;
        Shape s = new Shape(ShapeType.POLYGON);
        int n = coords.length / 2;
        Polygon poly = new Polygon(n);
        for (int i = 0; i < n; i++) {
            poly.points[i] = new Point(coords[i * 2], coords[i * 2 + 1]);
        }
        s.geometry = poly;
        return s;
    }

    public static Shape createCurve(int x1, int y1, int x2, int y2,
                                    int x3, int y3, int x4, int y4) {
        Shape s = new Shape(ShapeType.CURVE);
        s.geometry = new Curve(new Point(x1, y1), new Point(x2, y2),
                               new Point(x3, y3), new Point(x4, y4));
        return s;
    }

    // -------------------------------------------------------
    // toString
    // -------------------------------------------------------
    @Override
    public String toString() {
        if (geometry == null) return "";
        return geometry.toString();
    }
}
