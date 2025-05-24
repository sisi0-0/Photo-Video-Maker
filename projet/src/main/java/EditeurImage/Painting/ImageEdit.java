package EditeurImage.Painting;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Shape;
import java.awt.image.BufferedImage;

import javax.swing.undo.AbstractUndoableEdit;
import javax.swing.undo.CannotRedoException;
import javax.swing.undo.CannotUndoException;

public class ImageEdit extends AbstractUndoableEdit {
	private DrawPane originator;
    private BufferedImage oldbi;
    private BufferedImage newbi;
    
    

	public  ImageEdit(DrawPane or,BufferedImage oldimg,BufferedImage newimg) {
    	this.originator=or;
    	
    	this.oldbi=oldimg;
    	this.newbi=newimg;
    }
    
    @Override
    public void undo()throws  CannotUndoException{
    	super.undo();
    	originator.setBi(oldbi);
    	
    }
    @Override
    public void redo()throws  CannotRedoException{
    	super.undo();
    	originator.setBi(newbi);
    	
    }
    @Override 
    public String getPresentationName() {
    	return "";
    }
    
    public boolean canRedo() {
    	return true;
    }
    public boolean canUndo() {
    	return true;
    }
    

}
