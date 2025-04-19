package io;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;

public interface ResizeImage{
	
	/**
	 * Calcule les dimensions redimensionnées proportionnellement pour qu'une image s'adapte
	 * dans un espace donné sans être déformée.
	 *
	 * @param originalWidth  la largeur originale de l'image
	 * @param originalHeight la hauteur originale de l'image
	 * @param width          la largeur maximale de destination
	 * @param height         la hauteur maximale de destination
	 * @return les dimensions redimensionnées sous forme d'un objet {@link Dimension}
	 */
	public static Dimension getScaledDimensions(int originalWidth,int originalHeight,int width,int height) {
		

	    double widthRatio = (double) width / originalWidth;
	    double heightRatio = (double) height / originalHeight;
	    double scale = Math.min(widthRatio, heightRatio); // On garde le plus petit

	    int newWidth = (int) (originalWidth * scale);
	    int newHeight = (int) (originalHeight * scale);
	    return new Dimension(newWidth,newHeight);
		
	}
	

	/**
	 * Redimensionne une {@link ImageIcon} proportionnellement pour qu'elle tienne dans
	 * une zone donnée, puis la dessine centrée sur un fond blanc dans un {@link BufferedImage}.
	 *
	 * @param image  l'image à redimensionner
	 * @param width  la largeur totale du fond blanc
	 * @param height la hauteur totale du fond blanc
	 * @return un {@link BufferedImage} avec l'image centrée sur fond blanc
	 */
	public static BufferedImage resizeImageToBufferedImageOnWhiteBG(ImageIcon image, int width, int height) {
		int originalWidth = image.getIconWidth();
	    int originalHeight = image.getIconHeight();
		
		Dimension newdim=getScaledDimensions(originalWidth,originalHeight,width,height);
       

        BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.fillRect(0, 0, width, height);

        // Redimensionner l'image en l'appliquant sur le Graphics2D de la nouvelle image
        Image oldImage = image.getImage();
        g2d.drawImage(oldImage, (width-newdim.width)/2, (height-newdim.height)/2, newdim.width, newdim.height, null);  // Redimensionner et dessiner l'image

        g2d.dispose();  // Libérer les ressources de graphics

        return resizedImage;
    }
	
	
	/**
	 * Redimensionne une {@link BufferedImage} à une taille donnée en utilisant un rendu lisse.
	 *
	 * @param image  l'image source à redimensionner
	 * @param width  la nouvelle largeur
	 * @param height la nouvelle hauteur
	 * @return une nouvelle {@link BufferedImage} redimensionnée
	 */
	public static BufferedImage resizeBufferedImage(BufferedImage image, int width, int height) {
	    Image scaled = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        
	    BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.drawImage(scaled,0,0,width,height,null);
        g2d.dispose();
        

        return resizedImage;
    }
	
	
	
	
	
	
}