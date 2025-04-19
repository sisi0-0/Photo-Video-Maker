package EditeurImage.Painting;


import java.awt.*;



import java.awt.event.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.colorchooser.ColorSelectionModel;
import javax.swing.event.*;

import io.*;

import java.awt.geom.*;
import java.awt.image.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;

public class DrawPane extends JPanel implements MouseMotionListener, MouseListener{

    private Point starPoint, currentPoint;

    private Dimension dim;

    
    private JFrame frame;
    private Shape shape;
    private static boolean fillshape=false;
    private static int LineWidth;
    private static int gommeDim=10;
    private static boolean []ToolEn= {true,false,false,false};
    private static Color foregroundColor=Color.BLACK;

    private BufferedImage bi;
    private Graphics gi;
    
    
   

   

    public DrawPane( int width, int height) {
        super();
        
        setBackground(Color.white);
        dim = new Dimension(width, height);
        addMouseListener(this);
        
        
        this.setPreferredSize(dim);

        

    }

    public DrawPane(File f)  {
    	this(400,500);
    	
    	try {
 			bi=ImageIO.read(f);
 		} catch (IOException e) {
 			e.printStackTrace();
 			
 		}
    	int height=bi.getHeight();
    	int width=bi.getWidth();
    	 
    	this.setPreferredSize(new Dimension(width,height));
        
       
        gi=bi.getGraphics();
        gi.setColor(Color.BLACK);

        gi.drawImage(bi, 0, 0, null);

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
            gd2.setColor(foregroundColor);
            gd2.draw(shape);
            if(fillshape){
                gd2.fill(shape);
            }
            
            gd2.setStroke(new BasicStroke(1));
        }

    }

   

    @Override
    public void mouseDragged(MouseEvent e) {
        currentPoint = e.getPoint();
    	gi.setColor(foregroundColor);

        if (ToolEn[0]) {
            ((Graphics2D)gi).setStroke(new BasicStroke(LineWidth));
            gi.drawLine(starPoint.x, starPoint.y, currentPoint.x, currentPoint.y);
            starPoint = e.getPoint();
        }else if (ToolEn[1]) {
            gi.setColor(Color.white);
            gi.fillRect(currentPoint.x, currentPoint.y, gommeDim ,gommeDim );
        } else if (ToolEn[2]) {
            this.shape = CreerForme.creerCercle(starPoint, currentPoint);
        } else {
            this.shape = CreerForme.creerRectangle(starPoint, currentPoint);
        }

        repaint(); 
    }

    @Override
    public void mouseMoved(MouseEvent e) {}

    @Override
    public void mouseClicked(MouseEvent e) {}

    @Override
    public void mousePressed(MouseEvent e) {
        addMouseMotionListener(this);
        starPoint = e.getPoint();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (shape != null) {
            Graphics2D g2d = (Graphics2D) gi;
            g2d.draw(shape);
            if(fillshape){
                g2d.fill(shape);
            }
            repaint();
        }
        starPoint = null;
        currentPoint = null;
        shape = null;
        removeMouseMotionListener(this);

    }

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}


    

    public BufferedImage getImage(){
        return bi;
    }
    
    public static  ChangeListener getGommeSizeListener(){
    	return( e->{
	            gommeDim=((JSlider)e.getSource()).getValue();
	        });
	        
	    
    }
    
    public static void setFill() {
    	fillshape=true;
    }
    public static void setnotFill() {
    	fillshape=false;
    }
    
   
    
    public static void toolSet(int ind) {
    	for(int i=0;i<4;i++ ){
            if(ind==i){
                ToolEn[i]=true;
            }else{
                ToolEn[i]=false;
                
            }
        }
    	
    }
    
    public static void setLineWith(int width){
    	LineWidth=width;
    	
    }
    
    public static void setFColor(Color c){
    	foregroundColor =c;
    	
    }
    public static Color getFClor(){
    	return foregroundColor;
    	
   
    }

}