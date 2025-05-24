package io;
import java.awt.event.*;


import javax.swing.*;
import javax.swing.event.ChangeListener;

import EditeurImage.Painting.*;

public class ColorChooser implements ActionListener {

        private ChangeListener li;
        private JFrame frame;

        public ColorChooser(ChangeListener l ,JFrame frame) {
            this.li = l;
            this.frame=frame;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            JColorChooser jc = new JColorChooser(DrawPane.getForegroundColor());
           
            JDialog d = new JDialog(frame);
            d.getContentPane().add(jc);
            d.pack();
            d.setVisible(true);
            jc.getSelectionModel().addChangeListener(li);
        }

}