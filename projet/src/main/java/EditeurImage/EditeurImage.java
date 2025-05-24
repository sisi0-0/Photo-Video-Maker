package EditeurImage;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.ScrollPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.ResourceBundle;
import javax.swing.*;
import javax.swing.undo.UndoManager;

import EditeurImage.Painting.DrawPane;
import io.ChargerFile;
import io.SauvegarderFile;




public class EditeurImage extends JFrame {

	private JTabbedPane centrePane=new JTabbedPane();
    private static final Dimension dimenCanvaInit=new Dimension(400,500);

    public EditeurImage(){

        ResourceBundle menu = ResourceBundle.getBundle("Internationalisation.Menu"); //,versionLocale);

        JMenu menu1 =new JMenu(menu.getString("Fichier"));
        menu1.setMnemonic(KeyEvent.VK_F);
        JMenuItem i1=new JMenuItem(menu.getString("Ouvrir_image(s)"),KeyEvent.VK_O);
        i1.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        i1.addActionListener(ChargerFile.getChargerFileEditeurImage(this,centrePane));
        menu1.add(i1);
        
        JMenuItem i1_1=new JMenuItem(menu.getString("Nouveau_Canevas"),KeyEvent.VK_N);
        i1_1.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        
        i1_1.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				centrePane.addTab("New Page",new JScrollPane(new DrawPane(400,500,new UndoManager())));
				
			}
        	
        });
        menu1.add(i1_1);
        
        
        
        JMenuItem i2=new JMenuItem(menu.getString("Sauvegarder"),KeyEvent.VK_S);
        i2.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        SauvegarderFile s=new SauvegarderFile(centrePane,this);
        i2.addActionListener(s);
        menu1.add(i2);
        menu1.addSeparator();
        
        
        JMenuItem i3=new JMenuItem(menu.getString("Refaire"),KeyEvent.VK_R);
        i3.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
        i3.setEnabled(false);
        
        JMenuItem i4=new JMenuItem(menu.getString("Défaire"),KeyEvent.VK_D);
        i4.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
        i4.setEnabled(false);
        
        i3.addActionListener(e->{
        	JScrollPane pane=(JScrollPane) centrePane.getSelectedComponent();
        	DrawPane drawp=(DrawPane)pane.getViewport().getView();
        	UndoManager m=drawp.getUndoManager();
        	if(m.canRedo()) m.redo();
        	drawp.updateItems();
        	
        });

        i4.addActionListener(e->{
        	JScrollPane pane=(JScrollPane) centrePane.getSelectedComponent();
        	DrawPane drawp=(DrawPane)pane.getViewport().getView();
        	UndoManager m=drawp.getUndoManager();
        	if(m.canUndo()) m.undo();
        	drawp.updateItems();
        	
        });



        
        
        menu1.add(i3);
        menu1.add(i4);
        menu1.addSeparator();
        JMenuItem i5=new JMenuItem(menu.getString("Imprimer"),KeyEvent.VK_I);
        i5.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK));
        i5.addActionListener(s);
        menu1.add(i5);
        
        JMenuBar jmenubar=new JMenuBar();
        jmenubar.add(menu1);
        this.setJMenuBar(jmenubar);

        
        
        DrawPane pane=new DrawPane((int)dimenCanvaInit.getWidth(),(int)dimenCanvaInit.getHeight(),new UndoManager(),i3,i4);
        centrePane.addTab("New Page",new JScrollPane(pane));
        this.getContentPane().add(centrePane,BorderLayout.CENTER);
        
        Toolbar bar=new Toolbar(this);
        this.add(bar,BorderLayout.NORTH);


        this.setVisible(true);
        this.pack();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        /* gestion de Defaire et Refaire */
        centrePane.addChangeListener(e->{
        	JScrollPane p=(JScrollPane) centrePane.getSelectedComponent();
        	DrawPane drawp=(DrawPane)p.getViewport().getView();
        	drawp.updateItems();
        });
        
        
    
    }
    
    


    

    public static void main(String []args){
        SwingUtilities.invokeLater(
            new Runnable() {
                @Override
                public void run() {
                    new EditeurImage();
                }
            }
        );
    }


    
}