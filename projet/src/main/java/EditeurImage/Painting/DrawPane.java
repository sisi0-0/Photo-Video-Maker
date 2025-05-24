package EditeurImage.Painting;


import java.awt.*;



import java.awt.event.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.undo.UndoManager;

import EditeurScenario.ResizeImage;

import java.awt.image.*;
import java.io.File;
import java.io.IOException;



public class DrawPane extends JPanel implements MouseMotionListener, MouseListener{

    private static boolean fillshape=false;
    private static JMenuItem undo,redo;

    
	private static int LineWidth;
    private static int gommeDim=10;
    private static boolean []ToolEn= {true,false,false,false};
    private static Color foregroundColor=Color.BLACK;


	private Point starPoint, currentPoint;
    private Dimension dim;
    private Shape shape;
    
    
    private BufferedImage bi;
    private Graphics gi;
    
    private UndoManager undoManager;

    
    
    public DrawPane( int width, int height,UndoManager undoManager,JMenuItem redo ,JMenuItem undo) {
        super();
        
        setBackground(Color.white);
        dim = new Dimension(width, height);
        addMouseListener(this);
        this.setPreferredSize(dim);
        this.undoManager=undoManager;
        DrawPane.redo=redo;
        DrawPane.undo=undo;
       
    }
    

    public DrawPane( int width, int height,UndoManager undoManager) {
        super();
        
        setBackground(Color.white);
        dim = new Dimension(width, height);
        addMouseListener(this);
        this.setPreferredSize(dim);
        this.undoManager=undoManager;
       

    }

    public DrawPane(File f,UndoManager undoManager)  {
    	this(400,500,undoManager);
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

        /* pour avoir des dessins de figures temporaires */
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
    	// crayon
        if (ToolEn[0]) {
            ((Graphics2D)gi).setStroke(new BasicStroke(LineWidth));
            gi.drawLine(starPoint.x, starPoint.y, currentPoint.x, currentPoint.y);
            starPoint = e.getPoint();
        //GOMME
        }else if (ToolEn[1]) {
            gi.setColor(Color.white);
            gi.fillRect(currentPoint.x, currentPoint.y, gommeDim ,gommeDim );
        //Cercle 
        } else if (ToolEn[2]) {
            this.shape = CreerForme.creerCercle(starPoint, currentPoint);
       // Rectangle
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
    	BufferedImage oldimg=copieImage(bi);
        if (shape != null) {
            Graphics2D g2d = (Graphics2D) gi;
            
            g2d.draw(shape);
            if(fillshape){
                g2d.fill(shape);
            }
            repaint();
        }
        BufferedImage newimg=copieImage(bi);
        undoManager.addEdit(new ImageEdit(this,oldimg,newimg));
        updateItems();
        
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
    
    
   
    public static void setToolEn(boolean []tab) {
    	for(int i=0;i<tab.length;i++) {
    		ToolEn[i]=tab[i];
    	}
    }
    public static void setFillshape(boolean fillshape) {
		DrawPane.fillshape = fillshape;
	}

	public static void setLineWidth(int lineWidth) {
		LineWidth = lineWidth;
	}

	public static void setGommeDim(int gommeDim) {
		DrawPane.gommeDim = gommeDim;
	}

	public static void setForegroundColor(Color foregroundColor) {
		DrawPane.foregroundColor = foregroundColor;
	}

	public void setStarPoint(Point starPoint) {
		this.starPoint = starPoint;
	}

	public void setCurrentPoint(Point currentPoint) {
		this.currentPoint = currentPoint;
	}

	public void setDim(Dimension dim) {
		this.dim = dim;
	}

	public void setShape(Shape shape) {
		this.shape = shape;
	}

	public void setBi(BufferedImage bi) {
		this.bi = bi;
		this.gi=bi.getGraphics();
		this.repaint();
		
	}
	

    public static Color getForegroundColor() {
		return foregroundColor;
	}
    
	
	
	public static BufferedImage copieImage(BufferedImage source) {
    	BufferedImage img=new BufferedImage(source.getWidth(),source.getHeight(),source.getType());
    	Graphics2D g2d=img.createGraphics();
    	g2d.drawImage(source,0,0,null);
    	g2d.dispose();
    	return img;
    }
	public UndoManager getUndoManager() {
		return undoManager;
	}
	public  void updateItems() {
		redo.setEnabled(undoManager.canRedo());
    	undo.setEnabled(undoManager.canUndo());
		
	}
	
	

	

    

}