package src;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;

public class DessinCercleInteractif extends JPanel {
    private Point startPoint = null;
    private Point currentPoint = null;
    private List<Ellipse2D> cerclesFinalises = new ArrayList<>();

    public DessinCercleInteractif() {
        setBackground(Color.WHITE);

        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                startPoint = e.getPoint();
                currentPoint = startPoint;
                repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                currentPoint = e.getPoint();
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (startPoint != null && currentPoint != null) {
                    Ellipse2D cercle = creerCercle(startPoint, currentPoint);
                    cerclesFinalises.add(cercle);
                }
                startPoint = null;
                currentPoint = null;
                repaint();
            }
        };

        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }

    private Ellipse2D creerCercle(Point p1, Point p2) {
        int x = Math.min(p1.x, p2.x);
        int y = Math.min(p1.y, p2.y);
        int largeur = Math.abs(p1.x - p2.x);
        int hauteur = Math.abs(p1.y - p2.y);
        return new Ellipse2D.Float(x, y, largeur, hauteur);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Cercles définitifs
        g2.setColor(Color.BLUE);
        for (Ellipse2D cercle : cerclesFinalises) {
            g2.draw(cercle);
        }

        // Cercle en cours de dessin
        if (startPoint != null && currentPoint != null) {
            System.out.println("start"+startPoint);
            System.out.println("end"+currentPoint);
            g2.setColor(Color.RED);
            g2.draw(creerCercle(startPoint, currentPoint));
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Dessin Cercle Dynamique");
        DessinCercleInteractif panel = new DessinCercleInteractif();
        frame.add(panel);
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}

