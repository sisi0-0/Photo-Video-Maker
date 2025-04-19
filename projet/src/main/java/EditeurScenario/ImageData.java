package EditeurScenario;

import java.awt.image.BufferedImage;

import javax.swing.ImageIcon;

public class ImageData{
	
	private BufferedImage image;
	private String name;
	private int time; // en secondes

	
	
	public ImageData(BufferedImage image,String name) {
		this.image=image;
		this.name=name;
		this.time=0;
		
	}
	
	public void setImage(BufferedImage image) {
		this.image=image;
	}
	
	
	public void setName(String name) {
		this.name=name;
		
		
	}
	
	public void setTime(int time) {
		this.time=time;
		
	}
	public BufferedImage getImage() {
		return this.image;
	}
	public String getName() {
		return this.name;
	}
	
	public int getTime() {
		return this.time;
	}
	
}