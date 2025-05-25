package EditeurScenario;

import java.awt.Dimension;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.Map.Entry;

import javax.imageio.ImageIO;
import javax.swing.*;

import io.ChargerFile.FiltreImage;



public class EditeurScenario extends JFrame implements MouseListener,ActionListener{
	
	private JListPane listpane;
	private ImageViewer viewer;
	private Film projet;
	
	public EditeurScenario(File f) {
		projet=new Film(f.getName());
		init();
		if(!projet.readAFilmProject(f, listpane, viewer)) {
			this.dispose();
			JOptionPane.showMessageDialog(null, "Ce n'est pas un film");
		}
		
		
	}
	public EditeurScenario(String name) {
		projet=new Film(name);
		init();
		
		
		
	}
	
	private void init() {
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
        	projet.createFilm(listpane, projet.projectname);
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
	                	
	                	projectName = JOptionPane.showInputDialog(null, "ProjectName :", JOptionPane.PLAIN_MESSAGE);
		                if(projectName==null || projectName.length()==0) System.exit(0);
		                file=new File(projectName);
		                if(!file.mkdir()) {
		                  new EditeurScenario(file);
		                }else {
		                    new EditeurScenario(projectName);
		                }

	                }
	            } );
	}


	@Override
	public void mouseClicked(MouseEvent e) {
		if(e.getSource() instanceof JList) {
			ImageIcon image= ((JList<ImageIcon>)e.getSource()).getSelectedValue();
			ImageData imagedata =projet.getImage(image);
			
			if(imagedata==null) {
				System.out.println("imageData null");
				return;
			}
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
        fc.setFileFilter(new FiltreImage());
        int res;
        
        res = fc.showOpenDialog(this);

        if (res == JFileChooser.APPROVE_OPTION) {
        	for(File i:fc.getSelectedFiles()) {
        		if(i.exists()) {
        			Entry<ImageIcon,ImageData> info=projet.getImageDataOrCreate(i);
        			viewer.setImageData(info.getValue());
        			listpane.addImageIcon(info.getKey());
        		}
        		
        	}
        	

        }
		
	}
	
	
	
	
}