package ch.supsi.minesweeper.view;

import ch.supsi.minesweeper.model.GameState;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;

/** The drawings of the game. They are vectors, so they stay sharp at any size. */
final class Icons {

    private Icons() {
    }

    static Node mine(double size) {
        double radius = size * 0.32;
        Group mine = new Group();
        for (int degrees = 0; degrees < 180; degrees += 45) {
            double x = Math.cos(Math.toRadians(degrees)) * size * 0.45;
            double y = Math.sin(Math.toRadians(degrees)) * size * 0.45;
            mine.getChildren().add(line(-x, -y, x, y, size * 0.08, Color.BLACK));
        }
        Circle shine = new Circle(-radius * 0.35, -radius * 0.35, radius * 0.25, Color.WHITE);
        mine.getChildren().addAll(new Circle(radius, Color.BLACK), shine);
        return mine;
    }

    static Node flag(double size) {
        double poleX = size * 0.08;
        Line pole = line(poleX, -size * 0.38, poleX, size * 0.3, size * 0.07, Color.BLACK);
        Polygon cloth = new Polygon(
                poleX, -size * 0.42,
                -size * 0.36, -size * 0.18,
                poleX, size * 0.06);
        cloth.setFill(Color.RED);
        Rectangle base = new Rectangle(-size * 0.28, size * 0.28, size * 0.64, size * 0.14);
        return new Group(pole, cloth, base);
    }

    /** Shown where a flag was placed on a cell without a mine. */
    static Node crossedMine(double size) {
        double end = size * 0.42;
        return new Group(
                mine(size),
                line(-end, -end, end, end, size * 0.1, Color.RED),
                line(-end, end, end, -end, size * 0.1, Color.RED));
    }

    /** The face on the button for a new game: it shows how the game is going. */
    static Node face(double size, GameState state) {
        double radius = size * 0.46;
        Circle head = new Circle(radius, Color.YELLOW);
        head.setStroke(Color.BLACK);
        head.setStrokeWidth(size * 0.05);
        Group face = new Group(head);

        double eyeX = radius * 0.38;
        double eyeY = -radius * 0.25;
        for (double x : new double[]{-eyeX, eyeX}) {
            if (state == GameState.LOST) {
                double arm = radius * 0.17;
                face.getChildren().addAll(
                        line(x - arm, eyeY - arm, x + arm, eyeY + arm, size * 0.06, Color.BLACK),
                        line(x - arm, eyeY + arm, x + arm, eyeY - arm, size * 0.06, Color.BLACK));
            } else {
                face.getChildren().add(new Circle(x, eyeY, radius * (state == GameState.WON ? 0.3 : 0.13)));
            }
        }
        if (state == GameState.WON) {
            // Joined by a bar, the larger eyes become sunglasses.
            face.getChildren().add(line(-radius * 0.85, eyeY, radius * 0.85, eyeY, size * 0.06, Color.BLACK));
        }

        Arc mouth = state == GameState.LOST
                ? new Arc(0, radius * 0.68, radius * 0.45, radius * 0.35, 20, 140)
                : new Arc(0, radius * 0.12, radius * 0.52, radius * 0.45, 200, 140);
        mouth.setType(ArcType.OPEN);
        mouth.setFill(null);
        mouth.setStroke(Color.BLACK);
        mouth.setStrokeWidth(size * 0.06);
        mouth.setStrokeLineCap(StrokeLineCap.ROUND);
        face.getChildren().add(mouth);
        return face;
    }

    static Image application() {
        double size = 128;
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return new StackPane(new Rectangle(size, size, Color.SILVER), mine(size * 0.9)).snapshot(parameters, null);
    }

    private static Line line(double startX, double startY, double endX, double endY, double width, Color color) {
        Line line = new Line(startX, startY, endX, endY);
        line.setStroke(color);
        line.setStrokeWidth(width);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        return line;
    }
}
