package src;

import java.awt.*;

import java.awt.event.*;
import javax.swing.*;
import javax.swing.colorchooser.ColorSelectionModel;
import javax.swing.event.*;
import java.awt.geom.*;
import java.awt.image.*;

public class DrawPane extends JPanel implements MouseMotionListener, MouseListener , ChangeListener ,ActionListener {

    private Point starPoint,currentPoint;
     
    private Dimension dim;

    private AffineTransform scaling;
    private JToolBar bar=new JToolBar();
    private String []pathincons={"resources/crayon-de-couleur.png","resources/la-gomme.png","resources/cercle.png","resources/carre.png","resources/couleur.png"};
    
    

    private JFrame frame;
    
    
    private boolean erase;
    private Dimension gommeDim=new Dimension(10,10);

    private boolean crayon,cercle,rect;

    private Shape shape;

    private BufferedImage bi;
    private Graphics gi;

    private  class ColorChooser implements ActionListener{

        private DrawPane pane;


        public ColorChooser(DrawPane panel){
            this.pane=panel;
        }


        @Override
        public void actionPerformed(ActionEvent e) {
            JColorChooser jc=new JColorChooser(pane.getForeground());
            JDialog d=new JDialog(frame);
            d.getContentPane().add(jc);
            d.pack();
            d.setVisible(true);
            jc.getSelectionModel().addChangeListener(pane);
        }

    }

    public DrawPane(JFrame frame, int width , int height) {
        super();
        setBackground(Color.white);
        dim = new Dimension(width, height);
        addMouseListener(this);
        scaling = new AffineTransform();
        scaling.scale(72.0f/300.0f,72.0f/300.0f);

        for(int i=0;i<pathincons.length;i++){
            ImageIcon icon=new ImageIcon(pathincons[i]);
            JButton button=new JButton(icon);
            if(i==pathincons.length-1){
                button.addActionListener(new ColorChooser(this));
            }
            bar.add(button);
        }



        ((JButton) bar.getComponent(1)).setActionCommand("erase");

        ((JButton) bar.getComponent(1)).addActionListener(this);


        ((JButton) bar.getComponent(0)).setActionCommand("crayon");
        ((JButton) bar.getComponent(0)).addActionListener(this);

        ((JButton) bar.getComponent(2)).setActionCommand("cercle");
        ((JButton) bar.getComponent(2)).addActionListener(this);

        ((JButton) bar.getComponent(3)).setActionCommand("rectangle");
        ((JButton) bar.getComponent(3)).addActionListener(this);


        
        
        this.frame=frame;
        this.setPreferredSize(dim);
        

        this.add(bar,BorderLayout.NORTH);

    }



    @Override
    public void stateChanged(ChangeEvent e) {
        setForeground(((ColorSelectionModel) e.getSource()).getSelectedColor());
        
    }

    @Override

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if(bi==null ){
            bi = ((Graphics2D)g).getDeviceConfiguration().createCompatibleImage((int)dim.getWidth(),(int)dim.getHeight());
            gi=bi.getGraphics();
            gi.setColor(getBackground());
            gi.fillRect(0, 0, (int)dim.getWidth(), (int)dim.getHeight());
            gi.setColor(Color.BLACK);

        }
        if( this.getWidth()!= dim.getWidth() || this.getHeight()!=dim.height ){
            BufferedImage olImage=bi;
            bi=((Graphics2D)g).getDeviceConfiguration().createCompatibleImage((int)this.getWidth(),(int)this.getHeight());
            gi=bi.getGraphics();
            gi.fillRect(0, 0, (int)this.getWidth(), (int)this.getHeight());
            gi.setColor(Color.BLACK);

            gi.drawImage(olImage, 0, 0, null);
            dim=new Dimension(this.getWidth(), this.getHeight());

        }

        g.drawImage(bi, 0, 0, null);

        if (shape!=null){
            Graphics2D gd2=(Graphics2D)g;
            gd2.setColor(getForeground());
            gd2.draw(shape);
        }


        
    }

    private int[] getnecessairyData(Point p1,Point p2){
        
        int x=Math.min(p1.x,p2.x );
        int y=Math.min(p1.y,p2.y);

        int largeur=Math.abs(p1.x-p2.x);
        int hauteur=Math.abs(p1.y-p2.y);
        return new int[]{x,y,largeur,hauteur};

    }



    private Ellipse2D creerCercle(Point p1,Point p2){
        int [] data=getnecessairyData(p1, p2);
        
        return new Ellipse2D.Float(data[0],data[1],data[2],data[3]);

    }

    private Rectangle2D creerRectangle(Point p1,Point p2){
        int [] data=getnecessairyData(p1, p2);
        
        return new Rectangle2D.Float(data[0],data[1],data[2],data[3]);

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        currentPoint=e.getPoint();


        if(erase) {
            gi.setColor(Color.white);
            gi.fillRect(currentPoint.x,currentPoint.y,(int) gommeDim.getWidth(), (int)gommeDim.getHeight());
       
        }else if( crayon){
            
            gi.setColor(getForeground());
            gi.drawLine(starPoint.x, starPoint.y, currentPoint.x,currentPoint.y);
            starPoint=e.getPoint();
            
        }else if( rect){
            this.shape=creerRectangle(starPoint, currentPoint);

        }else{
            this.shape=creerCercle(starPoint, currentPoint);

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
        starPoint=e.getPoint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if(shape!=null){
            gi.setColor(getForeground());
            Graphics2D g2d=(Graphics2D)gi;
            g2d.draw(shape);
            repaint();
        }
        
        starPoint=null;
        currentPoint=null;
        shape=null;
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
        if(e.getActionCommand()=="erase"){
            crayon=false;
            this.rect=false;
            this.cercle=false;
            erase=true;
        }else if (e.getActionCommand()=="crayon"){
            crayon=true;
            this.rect=false;
            this.cercle=false;
            erase=false;

        }else if ( e.getActionCommand()=="cercle"){
            crayon=false;
            this.rect=false;
            this.cercle=true;
            erase=false;
            
        }else{
            crayon=false;
            this.rect=true;
            this.cercle=false;
            erase=false;
        }
    }

}
