package Editeur.io;
import java.awt.event.*;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JScrollPane;
import javax.swing.filechooser.FileFilter;
import Editeur.EditeurImage;
import Editeur.Painting.*;


public class ChargerFile implements ActionListener {

    private EditeurImage frame;

    public ChargerFile(EditeurImage frame) {
        this.frame = frame;

    }

    private class MonFiltre extends FileFilter {

        @Override
        public boolean accept(File f) {
            return f.isDirectory() || f.getName().endsWith(".peg")
                    || f.getName().endsWith(".png") || f.getName().endsWith(".gif") ||
                    f.getName().endsWith(".bmp") || f.getName().endsWith(".wbmp");
        }

        @Override
        public String getDescription() {
            return "files extension :peg, png, gif,bmp, wbmp";
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JFileChooser fc = new JFileChooser();
        fc.setMultiSelectionEnabled(true);
        fc.setFileFilter(new MonFiltre());
        int res;
        
        res = fc.showOpenDialog(frame);

        if (res == JFileChooser.APPROVE_OPTION) {
            
            for (File i : fc.getSelectedFiles()) {
                if(i.exists()) frame.addTab( new JScrollPane(new DrawPane(frame, i)),i.getName());
                
            }

        }
    }
}
