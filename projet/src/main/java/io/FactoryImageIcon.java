package io;

import java.awt.Dimension;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.*;

import java.util.concurrent.ConcurrentHashMap;

import javax.swing.ImageIcon;


public class FactoryImageIcon{
	
	private static Map<String,ImageIcon> listimage=new ConcurrentHashMap<>();

	private  FactoryImageIcon() {}
	
	
	/**
     * Creates or retrieves an ImageIcon from a file.
     * Caches the ImageIcon using the file's absolute path as the key.
     * 
     * @param f The file to load the image from.
     * @return The corresponding ImageIcon.
     */
	
	public static ImageIcon createImageIcon(File f) {
		if(!listimage.containsKey(f.getAbsolutePath())) {
			ImageIcon icon=new ImageIcon(f.getAbsolutePath());
			
			listimage.put(f.getAbsolutePath(), icon);
		}
		return listimage.get(f.getAbsolutePath());
		
	}
	
	/**
     * Creates or retrieves an ImageIcon from a resource file in the classpath.
     * Caches the ImageIcon using the pathname as the key.
     * 
     * @param pathname The resource's pathname.
     * @return The corresponding ImageIcon, or null if the resource is not found.
     */
	public static ImageIcon createImageIcon(String pathname) {
		if(listimage.containsKey(pathname)) return listimage.get(pathname);
	    URL url = FactoryImageIcon.class.getClassLoader().getResource(pathname);
	    if (url != null) {
	    	ImageIcon image=new ImageIcon(url);
	    	listimage.put(pathname, image);
	        return image;
	    } else {
	        System.err.println("Ressource non trouvée : " + pathname);
	        return null;
	    }
	}
	
	

	
	
}