package EditeurScenario;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import javax.imageio.ImageIO;

public class CreateFilm{
	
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
	
	public static void createFilm(List<ImageData> l,String projectname) {
		
		saveImages(l,projectname);
		createScenario(l,projectname);
		
	}
	
}