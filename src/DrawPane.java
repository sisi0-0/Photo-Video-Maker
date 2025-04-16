package src;

import java.awt.*;

import java.awt.event.*;

import javax.sound.sampled.Line;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.colorchooser.ColorSelectionModel;
import javax.swing.event.*;
import java.awt.geom.*;
import java.awt.image.*;

public class DrawPane extends JPanel implements MouseMotionListener, MouseListener, ChangeListener, ActionListener{

    private Point starPoint, currentPoint;

    private Dimension dim;

    private AffineTransform scaling;
    private JToolBar bar = new JToolBar();
    private String[] pathincons = { "resources/crayon-de-couleur.png", "resources/la-gomme.png", "resources/cercle.png",
            "resources/carre.png", "resources/couleur.png" };

    private boolean []ToolEn={false,false,false,false};
    private int LineWidth=1;

    private JFrame frame;
    private Shape shape;
    private boolean fillshape=false;

    private BufferedImage bi;
    private Graphics gi;

    private class ColorChooser implements ActionListener {

        private DrawPane pane;

        public ColorChooser(DrawPane panel) {
            this.pane = panel;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            JColorChooser jc = new JColorChooser(pane.getForeground());
            JDialog d = new JDialog(frame);
            d.getContentPane().add(jc);
            d.pack();
            d.setVisible(true);
            jc.getSelectionModel().addChangeListener(pane);
        }

    }


    


    private JPanel createToolbar(){

        JPanel mainpanel=new JPanel();
        mainpanel.setLayout(new BoxLayout(mainpanel,BoxLayout.Y_AXIS));
        
        ImageIcon icon= new ImageIcon(pathincons[0]);
        JButton crayon = new JButton(icon);
        crayon.addActionListener(this);
        crayon.setActionCommand(("crayon"));

    
        bar.add(crayon);



        icon=new ImageIcon(pathincons[1]);
        JButton gomme=new JButton(icon);
        gomme.addActionListener(this);
        gomme.setActionCommand(("gomme"));
        


        
        bar.add(gomme);


        icon=new ImageIcon(pathincons[2]);
        JButton cercle=new JButton(icon);
        cercle.addActionListener(this);
        cercle.setActionCommand(("cercle"));
        
        bar.add(cercle);


        icon=new ImageIcon(pathincons[3]);
        JButton rect=new JButton(icon);
        rect.addActionListener(this);
        rect.setActionCommand(("rect"));
        

        bar.add(rect);


        icon=new ImageIcon(pathincons[4]);
        JButton colorcho=new JButton(icon);
        colorcho.addActionListener(new ColorChooser(this));
        bar.add(colorcho);
        JSlider slider=new JSlider(1,20,1);
        
        
        slider.setToolTipText("Epaisseur de ligne");
        slider.addChangeListener(new ChangeListener() {

            @Override
            public void stateChanged(ChangeEvent e) {
                Graphics2D g2d=(Graphics2D)gi;
                LineWidth=((JSlider) e.getSource()).getValue();
                g2d.setStroke(new BasicStroke( LineWidth));

            }
            
        });

        bar.add((slider));

        mainpanel.add(bar);

        return mainpanel;
        

    }

    public DrawPane(JFrame frame, int width, int height) {
        super();
        setBackground(Color.white);
        dim = new Dimension(width, height);
        addMouseListener(this);
        
        this.frame = frame;
        JPanel panel=createToolbar();
        this.setPreferredSize(dim);

        this.add(panel,BorderLayout.NORTH);
        

    }

    @Override
    public void stateChanged(ChangeEvent e) {
        setForeground(((ColorSelectionModel) e.getSource()).getSelectedColor());

    }

    private void resizeCanevas(Dimension newdim,Graphics g) {
        BufferedImage olImage = bi;
        bi = ((Graphics2D) g).getDeviceConfiguration().createCompatibleImage((int) newdim.getWidth(),
                (int) newdim.getHeight());
        gi = bi.getGraphics();
        gi.fillRect(0, 0, (int) newdim.getWidth(), (int) newdim.getHeight());
        gi.setColor(Color.BLACK);

        gi.drawImage(olImage, 0, 0, null);
        dim = newdim;
    }

    @Override

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bi == null) {
            bi = ((Graphics2D) g).getDeviceConfiguration().createCompatibleImage((int) dim.getWidth(),
                    (int) dim.getHeight());
            gi = bi.getGraphics();
            gi.setColor(getBackground());
            gi.fillRect(0, 0, (int) dim.getWidth(), (int) dim.getHeight());
            gi.setColor(Color.BLACK);
            

        }
        if (this.getWidth() != dim.getWidth() || this.getHeight() != dim.height) {
            resizeCanevas(new Dimension(this.getWidth(), this.getHeight()), g);
        }

        
        

        g.drawImage(bi, 0, 0, null);

        if (shape != null) {
            Graphics2D gd2 = (Graphics2D) g;
            gd2.setStroke(new BasicStroke(LineWidth));
            gd2.setColor(getForeground());
            gd2.draw(shape);
            gd2.setStroke(new BasicStroke(1));
        }

    }

    private int[] getnecessairyData(Point p1, Point p2) {

        int x = Math.min(p1.x, p2.x);
        int y = Math.min(p1.y, p2.y);

        int largeur = Math.abs(p1.x - p2.x);
        int hauteur = Math.abs(p1.y - p2.y);
        return new int[] { x, y, largeur, hauteur };

    }

    private Ellipse2D creerCercle(Point p1, Point p2) {
        int[] data = getnecessairyData(p1, p2);

        return new Ellipse2D.Float(data[0], data[1], data[2], data[3]);

    }

    private Rectangle2D creerRectangle(Point p1, Point p2) {
        int[] data = getnecessairyData(p1, p2);

        return new Rectangle2D.Float(data[0], data[1], data[2], data[3]);

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        currentPoint = e.getPoint();

        
        if (ToolEn[0]) {

            gi.setColor(getForeground());
            gi.drawLine(starPoint.x, starPoint.y, currentPoint.x, currentPoint.y);
            
            starPoint = e.getPoint();

        }else if (ToolEn[1]) {
            gi.setColor(Color.white);
            gi.fillRect(currentPoint.x, currentPoint.y, 20 ,20 );


        } else if (ToolEn[2]) {
            this.shape = creerCercle(starPoint, currentPoint);
        } else {
            this.shape = creerRectangle(starPoint, currentPoint);

            
        }

        repaint(); // do the trick on screen

    }

    @Override
    public void mouseMoved(MouseEvent e) {

    }

    @Override
    public void mouseClicked(MouseEvent e) {
        
    }

    @Override
    public void mousePressed(MouseEvent e) {
        addMouseMotionListener(this);
        starPoint = e.getPoint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (shape != null) {
            gi.setColor(getForeground());
            Graphics2D g2d = (Graphics2D) gi;
            g2d.draw(shape);
            repaint();
        }

        starPoint = null;
        currentPoint = null;
        shape = null;
        removeMouseMotionListener(this);

    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getActionCommand()=="cercle"){
            ToolEn[0]=false;
            ToolEn[1]=false;
            ToolEn[2]=true;
            ToolEn[3]=false;

        }else if(e.getActionCommand()=="gomme"){
            ToolEn[0]=false;
            ToolEn[1]=true;
            ToolEn[2]=false;
            ToolEn[3]=false;
            
        }else if(e.getActionCommand()=="rect"){
            ToolEn[0]=false;
            ToolEn[1]=false;
            ToolEn[2]=false;
            ToolEn[3]=true;
            
        }else if(e.getActionCommand()=="crayon"){
            ToolEn[0]=true;
            ToolEn[1]=false;
            ToolEn[2]=false;
            ToolEn[3]=false;

            
        }
    }

    

}
