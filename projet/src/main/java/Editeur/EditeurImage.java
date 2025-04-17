package Editeur;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.ScrollPane;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.security.Key;
import java.util.ResourceBundle;

import javax.swing.*;

import Editeur.Painting.DrawPane;
import Editeur.io.ChargerFile;
import Editeur.io.SauvegarderFile;




public class EditeurImage extends JFrame{

    private JTabbedPane centrePane=new JTabbedPane();


    public void addTab(JComponent component,String title){
        
        JPanel tabhead=new JPanel();
        tabhead.setLayout(new BoxLayout(tabhead, BoxLayout.X_AXIS));
        JLabel label=new JLabel(title);
        JButton close=new JButton("x");
        close.setBorderPainted(false);
        close.setOpaque(false);
        
        

        tabhead.add(label);
        tabhead.add(close);
        centrePane.addTab(title, component);

        int index=centrePane.indexOfComponent(component);
        
        ActionListener listener=e->{
            int i=centrePane.indexOfComponent(component);
            if(i>=0) centrePane.remove(i);
        };
        close.addActionListener(listener);

        
        centrePane.setTabComponentAt(index,tabhead);

    }

    public EditeurImage(){

        
        
        ResourceBundle menu = ResourceBundle.getBundle("Internationalisation.Menu"); //,versionLocale);

        JMenu menu1 =new JMenu(menu.getString("Fichier"));
        menu1.setMnemonic(KeyEvent.VK_F);
        JMenuItem i1=new JMenuItem(menu.getString("Ouvrir_image(s)"),KeyEvent.VK_O);
        i1.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        i1.addActionListener(new ChargerFile(this));

        menu1.add(i1);
        JMenuItem i2=new JMenuItem(menu.getString("Sauvegarder"),KeyEvent.VK_S);
        i2.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        SauvegarderFile s=new SauvegarderFile(centrePane,this);
        i2.addActionListener(s);
        menu1.add(i2);
        menu1.addSeparator();
        JMenuItem i3=new JMenuItem(menu.getString("Refaire"),KeyEvent.VK_R);
        i3.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));

        JMenuItem i4=new JMenuItem(menu.getString("Défaire"),KeyEvent.VK_D);
        i4.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK));
        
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

        

        
        addTab(new JScrollPane(new DrawPane(this,400,500)), "New Page");
        this.getContentPane().add(centrePane,BorderLayout.CENTER);


        this.setVisible(true);
        this.pack();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        

    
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