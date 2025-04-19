package EditeurScenario;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.swing.*;

import io.ChargerFile.MonFiltre;
import io.FactoryImageIcon;
import io.ResizeImage;


public class JListPane extends JScrollPane {
	private DefaultListModel<ImageIcon> listeModel=new DefaultListModel<>();
	
	private class ImageTransfer extends TransferHandler{
		private int draggedIndex = -1;
		private final DataFlavor imageIconFlavor = new DataFlavor(ImageIcon.class, "ImageIcon");


		@Override
		protected Transferable createTransferable(JComponent c) {
		    JList<ImageIcon> list = (JList<ImageIcon>) c;
		    draggedIndex = list.getSelectedIndex();
		    ImageIcon value = list.getSelectedValue();
		    

		    return new Transferable() {
		        @Override
		        public DataFlavor[] getTransferDataFlavors() {
		            return new DataFlavor[] {imageIconFlavor };
		        }

		        @Override
		        public boolean isDataFlavorSupported(DataFlavor flavor) {
		            return flavor.equals(imageIconFlavor);
		        }

		        @Override
		        public Object getTransferData(DataFlavor flavor) {
		            if (flavor.equals(imageIconFlavor)) {
		                return value;
		            }
		            return null;
		        }
		    };
		}


        @Override
        public int getSourceActions(JComponent c) {
            return MOVE;
        }

        @Override
        public boolean canImport(TransferHandler.TransferSupport info) {
            return info.isDataFlavorSupported(imageIconFlavor);
        }

        @Override
        public boolean importData(TransferHandler.TransferSupport info) {
            if (!canImport(info)) return false;

            try {
                JList.DropLocation dropLocation = (JList.DropLocation) info.getDropLocation();
                int dropIndex = dropLocation.getIndex();
                if (dropIndex < 0 || dropIndex > listeModel.getSize()) {
                    dropIndex = listeModel.getSize(); // Ajouter à la fin
                }

                JList<ImageIcon> list = (JList<ImageIcon>) info.getComponent();
                DefaultListModel model = (DefaultListModel) list.getModel();
                ImageIcon draggedValue = (ImageIcon) info.getTransferable().getTransferData(imageIconFlavor);

                // Supprime l'élément de son ancienne position
                if (draggedIndex >= 0 && draggedIndex < model.getSize()) {
                    model.remove(draggedIndex);
                    if (dropIndex > draggedIndex) dropIndex--;
                 
                }
                if(dropIndex>=0) {
                	// Insère à la nouvelle position
                    model.add(dropIndex, draggedValue);
                    list.setSelectedIndex(dropIndex);
                }else {
                	model.addElement(draggedValue);
                    list.setSelectedIndex(dropIndex);
                	
                }

                
                return true;

            } catch (Exception e) {
                e.printStackTrace();
            }

            return false;
        }
	}
	
	
	
	
	public JListPane(EditeurScenario frame) {
		JList<ImageIcon> list=new JList<>(listeModel);
		list.setPreferredSize(new Dimension(100,800));
		list.setTransferHandler(new ImageTransfer());
		list.setDragEnabled(true);
		list.addMouseListener(frame);
		
        JPopupMenu menu = new JPopupMenu();
        JMenuItem supp = new JMenuItem("Supprimer");
        
        supp.addActionListener(e -> {
            int selectedIndex = list.getSelectedIndex();
            if (selectedIndex != -1) {
                listeModel.remove(selectedIndex); // Remove selected item
            }
        });
        menu.add(supp);
        
        list.setComponentPopupMenu(menu);
		
		this.setComponentPopupMenu(menu);
		
		
		this.setViewportView(list);
		this.setPreferredSize(new Dimension(150,800));
	}
	
	
	public void addImageIcon(ImageIcon image) {
		if(image==null) return;
		
		listeModel.addElement(image);
		repaint();
	}
	
	public DefaultListModel<ImageIcon> getModel(){
		return this.listeModel;
	}


	
	
	
	
}