package src;

import java.awt.event.*;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileFilter;


public class Auditeur implements ActionListener {

    private JFrame frame;

    public Auditeur(JFrame frame) {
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
        if (e.getActionCommand().equals("Ouvrir image(s)")) {
            res = fc.showOpenDialog(frame);

        } else {
            res = 0;
        }

        if (res == JFileChooser.APPROVE_OPTION) {
            System.out.println("File selected :");
            for (File i : fc.getSelectedFiles()) {
                System.out.println(i);
            }

        }
    }
}
