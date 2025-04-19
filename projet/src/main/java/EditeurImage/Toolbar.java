package EditeurImage;


import java.util.HashMap;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSlider;
import javax.swing.JToolBar;
import javax.swing.colorchooser.ColorSelectionModel;

import EditeurImage.Painting.DrawPane;
import io.ColorChooser;
import io.FactoryImageIcon;

public class Toolbar extends JPanel{
	private JToolBar bar=new JToolBar();
	
	private JSlider gommeSlider=createGommeSlider();
	private JPanel fillpanel=createPleinChoose();
	
	private JFrame frame;
        
    HashMap<String,JComponent> composantTool=new HashMap<>();
	private List<ToolConfig> path = List.of(
			new ToolConfig("crayon","crayon-de-couleur.png",null,()->{DrawPane.toolSet(0);gommeSlider.setVisible(false);fillpanel.setVisible(false);}),
			new ToolConfig("gomme","la-gomme.png",gommeSlider,()->{DrawPane.toolSet(1);gommeSlider.setVisible(true);fillpanel.setVisible(false);}),
			new ToolConfig("cercle","cercle.png",fillpanel,()->{DrawPane.toolSet(2);gommeSlider.setVisible(false);fillpanel.setVisible(true);}),
			new ToolConfig("rectangle","carre.png",null,()->{DrawPane.toolSet(3);gommeSlider.setVisible(false);fillpanel.setVisible(true);}),
			new ToolConfig("couleurChooser","couleur.png",null,()->{ gommeSlider.setVisible(false);fillpanel.setVisible(false);})
			
			
	);
	private JComponent[] comps= new JComponent[4];
	
	
	
	
	
	private static class ToolConfig {
	    String name;
	    String iconPath;
	    JComponent extraComponent;
	    Runnable action;

	    public ToolConfig(String name, String iconPath, JComponent extraComponent,Runnable action) {
	        this.name = name;
	        this.iconPath = iconPath;
	        this.extraComponent = extraComponent;
	        this.action=action;
	    }
	}

	
	
	
	private JPanel createPleinChoose(){
	    JPanel panel=new JPanel();
	    ButtonGroup bg=new ButtonGroup();
	    JRadioButton plein=new JRadioButton("plein");
	    JRadioButton nonplein=new JRadioButton("non plein");
	    nonplein.setSelected(true);
	    bg.add(nonplein);
	    panel.add(nonplein);
	    bg.add(plein);
	    panel.add(plein);
	    
	    plein.addActionListener(e->{DrawPane.setFill();});
	    nonplein.addActionListener(e->{DrawPane.setnotFill();});
	    
	    
	    panel.setVisible(false);
	    
	    return panel;
	}
	
	private JSlider createGommeSlider() {
		JSlider slider=new JSlider(10,50,10);
	    slider.setMajorTickSpacing(20);
	    slider.setPaintLabels(true);
	    slider.setPaintTicks(true);
	    slider.setSnapToTicks(true);
	    slider.addChangeListener(DrawPane.getGommeSizeListener());
	    slider.setVisible(false);
	    return slider;
	}
	
	
	private void initToobar() {
		
		for(ToolConfig t:path) {
			JButton button=new JButton(FactoryImageIcon.createImageIcon(t.iconPath));
			
            if(t.name.equals("couleurChooser")) {
            	button.addActionListener((new ColorChooser(e ->
        	    DrawPane.setFColor(((ColorSelectionModel) e.getSource()).getSelectedColor()), frame)));
            }else {
            	button.addActionListener(e->{t.action.run();});
            }
			

			
			
			bar.add(button);
			if(t.extraComponent!=null) this.add(t.extraComponent);
			
		}

	}
	
	
	
	public Toolbar(JFrame frame) {
		this.setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));
	    this.add(bar);
	    
	    
	   
	    
	    initToobar();
	    JSlider sliderLineWidth=new JSlider(1,20,1);
	    sliderLineWidth.setToolTipText("Epaisseur de ligne");
	    sliderLineWidth.addChangeListener(e->{DrawPane.setLineWith((((JSlider) e.getSource()).getValue()));});

 
	    bar.add((sliderLineWidth));

		
	}
	
	
	
	
	
	
	
	

	
}




















