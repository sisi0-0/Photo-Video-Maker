package EditeurScenario;

import java.awt.*;

import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import java.text.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.NumberFormatter;

import io.FactoryImageIcon;
import io.ResizeImage;


public class ImageViewer extends JPanel {
	private static final int PoliceSize=20;
	private static final Font font=new Font("Arial", Font.PLAIN, PoliceSize);
	private final Dimension sizeMin=new Dimension(800,800);
	
	
	private JTextField width;
	private JTextField height;
	private JTextField time;
	
	private ImageData data;
	
	
	
	
	
	private JPanel sizePane() {
		JPanel panel=new JPanel();
		NumberFormat format=NumberFormat.getInstance();
		format.setGroupingUsed(false);
		NumberFormatter formatter = new NumberFormatter(format);
        formatter.setValueClass(Integer.class);
        formatter.setAllowsInvalid(false); 
        formatter.setMinimum(0); 
        formatter.setMaximum(9999); 
        JLabel size=new JLabel("Taille :");
        size.setFont(font);
		width=new JFormattedTextField(formatter);
		width.setColumns(4);
		width.setFont(font);
		JLabel label=new JLabel("x");
		label.setFont(font);
		height=new JFormattedTextField(formatter);
		height.setColumns(4);
		height.setFont(font);
		
		JButton resize=new JButton("Resize");
		resize.setFont(font);
		
		resize.addActionListener( 
				new ActionListener() {

					@Override
					public void actionPerformed(ActionEvent e) {
						int heightm=Integer.parseInt(height.getText());
						int widthm=Integer.parseInt(width.getText());
						if( data.getImage().getHeight()!= heightm
								|| data.getImage().getWidth()!= widthm) {
							data.setImage(ResizeImage.resizeBufferedImage(data.getImage(), widthm, heightm));
							int newHpanel=(heightm<sizeMin.getHeight())?(int)sizeMin.getHeight():heightm;
							int newWpanel=(widthm<sizeMin.getWidth())?(int)sizeMin.getWidth():widthm;
							setPreferredSize(new Dimension(newWpanel,newHpanel));
							revalidate();
							repaint();
							
							
						}
						
					}
					
				}
				);
		
		

		panel.add(size);
		panel.add(width);
		panel.add(label);
		panel.add(height);
		panel.add(resize);
		
		return panel;
		
	}
	
	private JPanel timePanel(){
		
		JPanel panel=new JPanel();
		NumberFormat format=NumberFormat.getInstance();
		format.setGroupingUsed(false);
		NumberFormatter formatter = new NumberFormatter(format);
        formatter.setValueClass(Integer.class);
        formatter.setAllowsInvalid(false); 
        formatter.setMinimum(0); 
        formatter.setMaximum(9999); 
        JLabel timelabel=new JLabel("Temps :");
        timelabel.setFont(font);
		time=new JFormattedTextField(formatter);
		time.setColumns(4);
		time.setFont(font);
		
		time.getDocument().addDocumentListener(new DocumentListener() {

			@Override
			public void insertUpdate(DocumentEvent e) {
				data.setTime(Integer.parseInt(time.getText()));

			}

			@Override
			public void removeUpdate(DocumentEvent e) {}

			@Override
			public void changedUpdate(DocumentEvent e) {			
			}
        });
		

		panel.add(timelabel);
		
		panel.add(time);
		this.setPreferredSize(EditeurScenario.imageDimension);
		return panel;
		
	}
	
	public ImageViewer(EditeurScenario frame) {
		this.setPreferredSize(sizeMin);
		SpringLayout sp=new SpringLayout();
		this.setLayout(sp);
		JPanel sizepane=sizePane();
		sizepane.setVisible(false);
		JPanel timepane=timePanel();
		sp.putConstraint(SpringLayout.WEST, sizepane, 10, SpringLayout.WEST, this);
		sp.putConstraint(SpringLayout.WEST, timepane,10 , SpringLayout.WEST, this);
		sp.putConstraint(SpringLayout.NORTH, timepane, 10, SpringLayout.SOUTH, sizepane);
		this.add(sizepane);
		this.add(timepane);
		
		
		
		
		
	}
	
	@Override

    public void paintComponent(Graphics g) {
		 super.paintComponent(g); 

		 if (data != null) {
			 int panelWidth = getWidth();
			 int panelHeight = getHeight();
		     int imageWidth = data.getImage().getWidth();
		     int imageHeight = data.getImage().getHeight();

		     int x = (panelWidth - imageWidth) / 2;
		     int y = (panelHeight - imageHeight) / 2;

		     g.drawImage(data.getImage(), x, y, this);
		}
	}

	
	

	
	
	
	public void setImageData(ImageData data) {
		this.data=data;
		width.setText(data.getImage().getWidth()+"");
		height.setText(data.getImage().getHeight()+"");
		time.setText(data.getTime()+"");
		this.setPreferredSize(new Dimension(data.getImage().getWidth(),data.getImage().getHeight()));
		revalidate();
		repaint();
	}

	
	
}