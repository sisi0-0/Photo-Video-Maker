package EditeurScenario;

import java.awt.Dimension;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import javax.imageio.ImageIO;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;

public class Film {
	
	public final String projectname;
	
	private HashMap<ImageIcon,ImageData>listeImage=new HashMap<>();
	private HashMap<String, ImageIcon> listicon=new HashMap<>(); 
	public static final Dimension imageDimension=new Dimension(1280,720);
	public static final Dimension iconDimension =new Dimension(200,100);
	
	public Film(String projectname) {
		this.projectname=projectname;
	}
	
	public ImageData getImage(ImageIcon icon) {
		return listeImage.get(icon);
		
	}
	
	private static String getExtension(String name) {
		String []temp=name.split(".");
		if(temp.length<2) {
			return null;
		}else {
			return temp[temp.length-1];
		}
		
	}
	
	private static void createScenario(List<ImageData> l,String projectname)   {
		String pathproject=projectname+"/";
		String filepath=pathproject+"scenario.txt";
		
		
		try {
			BufferedWriter writer=new BufferedWriter(new FileWriter(filepath));
		
			for(ImageData d:l) {
				if(d.getTime()!=0) {
					String ligne=d.getName()+","+d.getTime()+"\n";
					writer.write(ligne);
					
				}
				
			}
			writer.close();
			
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
	}
	
	private static void saveImages(List<ImageData> l,String projectname)  {
		File filetowrite;
		String reppath=projectname+"/";
		for(ImageData d:l) {
			
			if(d.getTime()!=0) {
				String ligne=d.getName()+","+d.getTime()+"\n";
				String extension= getExtension(d.getName());
				extension=(extension==null)?"png":extension;
				filetowrite=new File(reppath+d.getName());
				try {
					ImageIO.write(d.getImage(), extension, filetowrite);
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				
			}
			
		}
		
	}
	
	public void createFilm(JListPane listpane,String projectname) {
		ArrayList<ImageData> l= getDatas(listpane);
		
		saveImages(l,projectname);
		createScenario(l,projectname);
		
	}
	
	private ArrayList<ImageData> getDatas(JListPane listpane){
		DefaultListModel<ImageIcon> listemodel=listpane.getModel();
		ArrayList<ImageData> list=new ArrayList<>();
		for(int i=0;i<listemodel.size();i++) {
			list.add(i,listeImage.get(listemodel.get(i)));
		}
		return list;
	}
	
	public Entry<ImageIcon,ImageData> getImageDataOrCreate(File i) {
		ImageIcon imageicon=new ImageIcon(ResizeImage.resizeImageToBufferedImageOnWhiteBG(FactoryImageIcon.createImageIcon(i),200,100));
		BufferedImage imageviewer=null;
		ImageData data=null;	
		if(listicon.containsKey(i.getName())) {
			ImageIcon icon=listicon.get(i.getName());
			ImageData olddata=listeImage.get(icon);
			data=new ImageData(olddata.getImage(),i.getName());
		}else {
			imageviewer=ResizeImage.resizeImageToBufferedImageOnWhiteBG(FactoryImageIcon.createImageIcon(i),(int)imageDimension.getWidth(),(int)imageDimension.getHeight());
			data=new ImageData(imageviewer,i.getName());
			listicon.put(i.getName(), imageicon);
			
		}
		listeImage.put(imageicon,data);
		
		return new AbstractMap.SimpleEntry<>(imageicon,data);
		
	}
	
	public boolean readAFilmProject(File i,JListPane pane,ImageViewer image) {
		
		ArrayList<String> imagesnames = new ArrayList<>();
		ArrayList<Integer> times = new ArrayList<>();
		
		if(i.isDirectory()) {
			File scenario=getScenario(i.listFiles());
			if(scenario==null) {
				return false;
			}
			try (BufferedReader reader = new BufferedReader(new FileReader(scenario))) {
				String ligne;
				while ((ligne = reader.readLine()) != null) {
					String[] l = ligne.split(",");
					if (l.length != 2) {
						return false;
					}
					imagesnames.add(l[0]);
					int temp=0;
					try {
						temp=Integer.parseInt(l[1]);
					}catch (NumberFormatException e) {
						return false;
					}
					times.add(temp);

				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			if(isFilmCorrupt(i.listFiles(),imagesnames,times,pane,image)) {
				return false;
			}
			return true;
		}else {

			return false;
		}
		
		
	}
	private boolean isFilmCorrupt(File[] files, ArrayList<String> imagesname,ArrayList<Integer> times,JListPane listpane,ImageViewer imagev) {
		HashMap<String, File> filesexist = new HashMap<>();
		for (File f : files) {
			filesexist.put(f.getName(), f);
		}
		int i = 0;
		for (String name : imagesname) {
			File f = filesexist.get(name);

			if (f == null) {
				return true;
			}
			Entry<ImageIcon,ImageData> resul=getImageDataOrCreate(f);
			
			resul.getValue().setTime(times.get(i));
			imagev.setImageData(resul.getValue());
			listpane.addImageIcon(resul.getKey());
			i++;
		}
		return false;
	}
	
	
	private File getScenario(File[] files) {
		for (File f : files) {
			if (f.getName().equals("scenario.txt")) {
				return f;
			}
		}
		return null;
	}
	
	

}
