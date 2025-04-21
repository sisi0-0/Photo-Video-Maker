package Visionneuse;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingWorker;

import EditeurScenario.EditeurScenario;




public class ImagePanel extends JPanel{
	
	private JLabel label=new JLabel();
	private BlockingQueue<Optional<Image>> images;
	
	
	
	public ImagePanel(BlockingQueue<Optional<Image>> queue) {
		this.images=queue;
		this.add(label,BorderLayout.CENTER);
		this.setPreferredSize(EditeurScenario.imageDimension);
		
	}
	
	
    
    
	
    public SwingWorker<Void, Image> playFilm() {
        SwingWorker<Void, Image> worker = new SwingWorker<Void, Image>() {
            @Override
            protected Void doInBackground() throws Exception {
            	
            	while(true) {
            		Optional<Image> image=images.take();
            		if(image.isEmpty()) {
            			break;
            		}
            		
            		publish(image.get());
            		
            	}
            	
                
                return null;
            }

            @Override
            protected void process(List<Image> chunks) {
                    Image image =chunks.getLast();
                    label.setIcon(new ImageIcon(image));
                    repaint();  
                
            }
        };
        return worker;
    }
    
    public void setImage(Image i) {
    	label.setIcon(new ImageIcon(i));
        repaint(); 
    	
    }
	
}