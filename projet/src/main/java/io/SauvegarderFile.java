package io;

import java.awt.*;


import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.*;
import java.awt.print.*;

import java.io.*;

import javax.imageio.ImageIO;
import javax.swing.*;

import EditeurImage.Painting.*;

public class SauvegarderFile implements Printable, ActionListener {

    private AffineTransform scaling;
    private BufferedImage bi;
    private JTabbedPane pane;
    private JFrame frame;

    public SauvegarderFile(JTabbedPane pane,JFrame frame ) {
        scaling = new AffineTransform();
        this.pane = pane;
        this.frame=frame;
    }

    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {

       /* double pageWidth = pageFormat.getWidth();
        double pageHeight = pageFormat.getHeight();
        double scaleX = 0;
        double scaleY = 0;
        if (bi.getWidth() > pageWidth || bi.getHeight() > pageHeight) {
            scaleX = pageWidth / bi.getWidth();
            scaleY = pageHeight / bi.getHeight();
        }
        
*/
    	((Graphics2D)graphics).translate(pageFormat.getImageableX(), pageFormat.getImageableY()); // offset jump
    	((Graphics2D)graphics).drawImage(bi,scaling,null); // do the trick at 300 DPI
        double scale = 72.0f/300.0f;
        scaling.scale(scale, scale);

        ((Graphics2D) graphics).drawImage(bi, scaling, null);

        return Printable.PAGE_EXISTS;
    }

    public void Sauvegarder(BufferedImage bi) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showSaveDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File fichier = chooser.getSelectedFile();
            try {
                int res = 0;
                if (fichier.exists()) {
                    res = JOptionPane.showConfirmDialog(frame,
                            "Le fichier \"" + fichier.getName() + "\" existe déjà.\nVoulez-vous le remplacer ?",
                            "Confirmer la sauvegarde",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE);
                }
                if (res == JOptionPane.YES_OPTION || !fichier.exists()) {
                    if (bi != null)
                        ImageIO.write(bi, "png", fichier);
                }

            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }

    public void setImageToSave(BufferedImage image) {
        bi = image;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (pane.getComponentCount() == 0) return;
        if (e.getActionCommand().equals("Sauvegarder") || e.getActionCommand().equals("Save")) {
            if (pane.getSelectedComponent() instanceof JScrollPane) {
                JScrollPane sc = (JScrollPane) pane.getSelectedComponent() ;
                BufferedImage bi =((DrawPane)(sc.getViewport().getView())).getImage();
                Sauvegarder(bi);
            }

        } else {

            PrinterJob pj = PrinterJob.getPrinterJob();
            pj.setJobName("IMAGE");
            pj.setPrintable(this);
            if (pj.printDialog()) { 
                try {
                    pj.print(); 
                } catch (PrinterException ex) {
                    ex.printStackTrace();
                }
            }

        }

    }

}
