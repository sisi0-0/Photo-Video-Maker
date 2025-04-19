package EditeurImage.Painting;
import java.awt.Point;
import java.awt.Shape;
import java.awt.geom.*;

public class CreerForme {
	

    public static int[] getnecessairyData(Point p1, Point p2) {

        int x = Math.min(p1.x, p2.x);
        int y = Math.min(p1.y, p2.y);

        int largeur = Math.abs(p1.x - p2.x);
        int hauteur = Math.abs(p1.y - p2.y);
        return new int[] { x, y, largeur, hauteur };

    }

    public static Ellipse2D creerCercle(Point p1, Point p2) {
        int[] data = getnecessairyData(p1, p2);

        return new Ellipse2D.Float(data[0], data[1], data[2], data[3]);

    }

    public static Rectangle2D creerRectangle(Point p1, Point p2) {
        int[] data = getnecessairyData(p1, p2);

        return new Rectangle2D.Float(data[0], data[1], data[2], data[3]);

    }
    
}