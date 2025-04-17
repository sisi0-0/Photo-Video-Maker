package Editeur.io;
import java.awt.event.*;


import javax.swing.*;

import Editeur.Painting.*;

public class ColorChooser implements ActionListener {

        private DrawPane pane;
        private JFrame frame;

        public ColorChooser(DrawPane panel ,JFrame frame) {
            this.pane = panel;
            this.frame=frame;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            JColorChooser jc = new JColorChooser(pane.getForeground());
            JDialog d = new JDialog(frame);
            d.getContentPane().add(jc);
            d.pack();
            d.setVisible(true);
            jc.getSelectionModel().addChangeListener(pane);
        }

}