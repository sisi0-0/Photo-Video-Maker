package io;
import java.awt.event.*;
import EditeurScenario.*;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.filechooser.FileFilter;

import EditeurImage.EditeurImage;
import EditeurImage.Painting.*;


public class ChargerFile  {

    
    private static ActionListener editeurImage;
    
    

    private  ChargerFile() {
     
    }

    public static class FiltreImage extends FileFilter {

        @Override
        public boolean accept(File f) {
            return f.isDirectory() || f.getName().endsWith(".peg")
                    || f.getName().endsWith(".png") || f.getName().endsWith(".gif") ||
                    f.getName().endsWith(".bmp") || f.getName().endsWith(".wbmp");
        }

        @Override
        public String getDescription() {
            return "files extension :peg, png, gif,bmp, wbmp";
        }
    }
    
    public static class FiltreText extends FileFilter {

        @Override
        public boolean accept(File f) {
            return f.isDirectory() || f.getName().endsWith(".peg")
                    || f.getName().endsWith(".png") || f.getName().endsWith(".gif") ||
                    f.getName().endsWith(".bmp") || f.getName().endsWith(".wbmp");
        }

        @Override
        public String getDescription() {
            return "files extension :peg, png, gif,bmp, wbmp";
        }
    }
    
    public static class FiltreDirectory extends FileFilter{
    	@Override
        public boolean accept(File f) {
            return f.isDirectory();
        }

        @Override
        public String getDescription() {
            return "directory";
        }
    	
    }
    
    
    
    
    
    
    
    public static ActionListener getChargerFileEditeurImage(JFrame frame,JTabbedPane pane) {
    	if(editeurImage==null) {
    		editeurImage=e->{
    			
    		        JFileChooser fc = new JFileChooser();
    		        fc.setMultiSelectionEnabled(true);
    		        fc.setFileFilter(new FiltreImage());
    		        int res;
    		        
    		        res = fc.showOpenDialog(frame);

    		        if (res == JFileChooser.APPROVE_OPTION) {
    		            
    		            for (File i : fc.getSelectedFiles()) {
    		                if(i.exists()) {
    		                	pane.addTab(i.getName(), new JScrollPane(new DrawPane(i)));
    		                }
    		                
    		            }

    		        }
    		    
    			
    		};
    		
    	}
    	return editeurImage;
    	
    }
    
    
    
    
    
    

    
}
