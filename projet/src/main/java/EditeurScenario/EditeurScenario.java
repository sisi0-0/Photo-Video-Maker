package EditeurScenario;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;


import javax.imageio.ImageIO;
import javax.swing.*;

import EditeurImage.EditeurImage;
import io.*;
import io.ChargerFile.MonFiltre;



public class EditeurScenario extends JFrame implements MouseListener,ActionListener{
	
	private String projectname;
	private JListPane listpane;
	private ImageViewer viewer;
	private HashMap<ImageIcon,ImageData>listeImage=new HashMap<>();
	public EditeurScenario(String name) {
		projectname=name;
		viewer=new ImageViewer(this);
		listpane=new JListPane(this);
		
		
		JSplitPane sp=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
		
		/*Menu */
		ResourceBundle menu = ResourceBundle.getBundle("Internationalisation.Menu"); //,versionLocale);

		JMenu menu1 =new JMenu(menu.getString("Fichier"));
        menu1.setMnemonic(KeyEvent.VK_F);
        JMenuItem i1=new JMenuItem(menu.getString("Ouvrir_image(s)"),KeyEvent.VK_O);
        i1.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        menu1.add(i1);
        JMenuItem i2=new JMenuItem(menu.getString("Sauvegarder"),KeyEvent.VK_S);
        i2.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        i2.addActionListener(e->{
        	CreateFilm.createFilm(getDatas(), name);
        });
        
        menu1.add(i2);
        menu1.addSeparator();
        
        JMenuBar jmenubar=new JMenuBar();
        jmenubar.add(menu1);
        this.setJMenuBar(jmenubar);
        
        
		sp.add(new JScrollPane(viewer),JSplitPane.RIGHT);
        
        i1.addActionListener(this);

        
        this.setContentPane(sp);
        
        this.add(listpane,JSplitPane.LEFT);

        
        this.setVisible(true);
        this.pack();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
	}
		
	
	public static void main(String []args) {
		SwingUtilities.invokeLater(
				new Runnable() {
	                @Override
	                public void run() {
	                	File file;
	                	String projectName;
	                	do {
	                		projectName = JOptionPane.showInputDialog(null, "ProjectName :", JOptionPane.PLAIN_MESSAGE);
		                    if(projectName==null || projectName.length()==0) System.exit(0);
		                    file=new File(projectName);
		                    if(!file.mkdir()) {
		                    	JOptionPane.showMessageDialog(null, "Projet existe déja");
		                    }else {
		                    	break;
		                    }
	                		
	                	}while(true);
	                    
	                    new EditeurScenario(projectName);
	                }
	            } );
	}


	@Override
	public void mouseClicked(MouseEvent e) {
		if(e.getSource() instanceof JList) {
			ImageIcon image= ((JList<ImageIcon>)e.getSource()).getSelectedValue();
			ImageData imagedata =listeImage.get(image);
			
			if(imagedata==null) return;
			viewer.setImageData(imagedata);
		}
		
	}


	@Override
	public void mousePressed(MouseEvent e) {}
	@Override
	public void mouseReleased(MouseEvent e) {}
	@Override
	public void mouseEntered(MouseEvent e) {}
	@Override
	public void mouseExited(MouseEvent e) {}
	
	
	@Override
	public void actionPerformed(ActionEvent e) {
		JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        fc.setFileFilter(new MonFiltre());
        int res;
        
        res = fc.showOpenDialog(this);

        if (res == JFileChooser.APPROVE_OPTION) {
        	for(File i:fc.getSelectedFiles()) {
        		if(i.exists()) {
        			
        			ImageIcon imageicon=new ImageIcon(ResizeImage.resizeImageToBufferedImageOnWhiteBG(FactoryImageIcon.createImageIcon(i),200,100));
        			BufferedImage imageviewer=null;
        			try {
						imageviewer=ImageIO.read(i);
					} catch (IOException e1) {
						e1.printStackTrace();
					}
        			ImageData data=new ImageData(imageviewer,i.getName());
        			
        			
        			listeImage.put(imageicon,data);
        			viewer.setImageData(data);
        			listpane.addImageIcon(imageicon);
        			
        			
        		}
        		
        	}
        	

        }
		
	}
	
	private ArrayList<ImageData> getDatas(){
		DefaultListModel<ImageIcon> listemodel=listpane.getModel();
		ArrayList<ImageData> list=new ArrayList<>();
		for(int i=0;i<listemodel.size();i++) {
			list.add(i,listeImage.get(listemodel.get(i)));
		}
		return list;
	}
	
	
	






	
	
}