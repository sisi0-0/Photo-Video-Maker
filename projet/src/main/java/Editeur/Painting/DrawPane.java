package Editeur.Painting;


import java.awt.*;
import java.awt.event.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.colorchooser.ColorSelectionModel;
import javax.swing.event.*;

import Editeur.io.*;

import java.awt.geom.*;
import java.awt.image.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;

public class DrawPane extends JPanel implements MouseMotionListener, MouseListener, ChangeListener, ActionListener{

    private Point starPoint, currentPoint;

    private Dimension dim;

    private AffineTransform scaling;
    private JToolBar bar = new JToolBar();
    private String[] pathincons = { "crayon-de-couleur.png", "la-gomme.png", "cercle.png",
            "carre.png", "couleur.png" };

    private boolean []ToolEn={false,false,false,false};
    private int LineWidth=1;
    private int gommeWidth=10;
    private JComponent []comps={null, null, null,null};
    

    private JFrame frame;
    private Shape shape;
    private boolean fillshape=false;

    private BufferedImage bi;
    private Graphics gi;

    


    private JPanel createPleinChoose(){
        JPanel panel=new JPanel();
        ButtonGroup bg=new ButtonGroup();
        JRadioButton plein=new JRadioButton("plein");
        JRadioButton nonplein=new JRadioButton("non plein");
        nonplein.setSelected(true);
        bg.add(nonplein);
        panel.add(nonplein);
        bg.add(plein);
        panel.add(plein);
        ActionListener listener=e->{
            if(plein.isSelected()){
                fillshape=true;
            }else{
                fillshape=false;
            }

        };
        plein.addActionListener(listener);
        nonplein.addActionListener(listener);

        
        return panel;
    }


    private ImageIcon creatImageIcon(String pathname){
        URL url = getClass().getClassLoader().getResource(pathname);
        return new ImageIcon(url);
    }

    private JPanel createToolbar(){

        JPanel mainpanel=new JPanel();
        mainpanel.setLayout(new BoxLayout(mainpanel,BoxLayout.Y_AXIS));
        
        
        JButton crayon = new JButton(creatImageIcon(pathincons[0]));
        crayon.addActionListener(this);
        crayon.setActionCommand(("crayon"));
        bar.add(crayon);


        JButton gomme=new JButton(creatImageIcon(pathincons[1]));
        gomme.addActionListener(this);
        gomme.setActionCommand(("gomme"));
        JSlider slider=new JSlider(10,50,10);
        slider.setMajorTickSpacing(20);
        slider.setPaintLabels(true);
        slider.setPaintTicks(true);
        slider.setSnapToTicks(true);
        slider.setVisible(false);

        slider.addChangeListener(new ChangeListener() {

            @Override
            public void stateChanged(ChangeEvent e) {
                gommeWidth=((JSlider)e.getSource()).getValue();
            }
            
        });

        comps[1]=slider;
        bar.add(gomme);

        
        JButton cercle=new JButton(creatImageIcon(pathincons[2]));
        cercle.addActionListener(this);
        cercle.setActionCommand(("cercle"));
        comps[2]=createPleinChoose();
        bar.add(cercle);



        JButton rect=new JButton(creatImageIcon(pathincons[3]));
        rect.addActionListener(this);
        rect.setActionCommand(("rect"));
        comps[3]=comps[2];
        bar.add(rect);

        
        JButton colorcho=new JButton(creatImageIcon(pathincons[4]));
        colorcho.addActionListener(new ColorChooser(this,frame));
        bar.add(colorcho);
        JSlider sliderLineWidth=new JSlider(1,20,1);
        
        
        sliderLineWidth.setToolTipText("Epaisseur de ligne");
        sliderLineWidth.addChangeListener(new ChangeListener() {

            @Override
            public void stateChanged(ChangeEvent e) {
                Graphics2D g2d=(Graphics2D)gi;
                LineWidth=((JSlider) e.getSource()).getValue();
                g2d.setStroke(new BasicStroke(LineWidth));

            }
            
        });

        bar.add((sliderLineWidth));

        mainpanel.add(bar);

        mainpanel.add(slider);

        for(int i=0;i<4;i++){
            if(comps[i]==null) continue;
            mainpanel.add(comps[i]);
            comps[i].setVisible(false);
        }
        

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

        this.frame.add(panel,BorderLayout.NORTH);
        

    }

    public DrawPane(JFrame frame,File f) {
        super();
        setBackground(Color.white);

        dim=new Dimension(500, 500);

        try {
            bi=ImageIO.read(f);
            dim = new Dimension(bi.getWidth(), bi.getHeight());
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        addMouseListener(this);

        
        
        this.frame = frame;
        JPanel panel=createToolbar();
        this.setPreferredSize(dim);

        frame.getContentPane().add(panel,BorderLayout.NORTH);
        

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
            if(fillshape){
                gd2.fill(shape);
            }
            
            gd2.setStroke(new BasicStroke(1));
        }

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
            gi.fillRect(currentPoint.x, currentPoint.y, gommeWidth ,gommeWidth );

        } else if (ToolEn[2]) {
            this.shape = CreerForme.creerCercle(starPoint, currentPoint);
        } else {
            this.shape = CreerForme.creerRectangle(starPoint, currentPoint);
        }

        repaint(); // do the trick on screen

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
            gi.setColor(getForeground());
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


    private void enableComp(int ind){
        for(int i=0;i<4;i++ ){
            if(ind==i){
                ToolEn[i]=true;
                if(comps[i]!=null) comps[i].setVisible(true); 
            }else{
                ToolEn[i]=false;
                if(comps[i]!=null && ind!=2) comps[i].setVisible(false);
                
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getActionCommand().equals("cercle")){
            enableComp(2);
        }else if(e.getActionCommand().equals("gomme")){
            enableComp(1);
            
        }else if(e.getActionCommand().equals("rect")){
            enableComp(3);
            
        }else if(e.getActionCommand().equals("crayon")){
            enableComp(0);
            
        }
    }

    public BufferedImage getImage(){
        return bi;
    }

}