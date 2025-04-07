package src;


import java.awt.BorderLayout;

import javax.swing.*;




public class EditeurImage extends JFrame{

    private JTabbedPane centrePane=new JTabbedPane();

    public EditeurImage(){

        
        
        
        JMenu menu1 =new JMenu("Fichier");
        JMenuItem i1=new JMenuItem("Ouvrir image(s)");
        i1.addActionListener(new Auditeur(this));
        menu1.add(i1);
        JMenuBar jmenubar=new JMenuBar();
        jmenubar.add(menu1);
        this.setJMenuBar(jmenubar);
        
        centrePane.addTab("tab",new DrawPane(this,400,500) );
        this.add(centrePane,BorderLayout.CENTER);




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
