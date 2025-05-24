package Visionneuse;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.*;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import javax.swing.ImageIcon;
import javax.swing.JSlider;
import javax.swing.SwingWorker;

public class Timeline extends JSlider {
	
	private HashMap<Integer,Image> imageMap=new HashMap<>();
	private BlockingQueue<Optional<Image>> queue;
	
	private Integer[] timeline;
	private int totaltimes=0; // en miliseconde
	private ReentrantLock stoplock = new ReentrantLock();
	private Condition stopCond=stoplock.newCondition();
	private Boolean stop=false;
	
	private int vitesse=1;
	private int addvaleur=1;
	
	private int currenttime=0;
	private ReentrantLock timelock = new ReentrantLock();
	
	
	public Timeline(BlockingQueue<Optional<Image>> queue, Image []images,Integer []times) {
		this.timeline=new Integer[times.length];
		this.queue=queue;
		for(int i=0;i<images.length;i++) {
			imageMap.put(totaltimes, images[i]);
			this.timeline[i]=totaltimes;
			totaltimes+=times[i];
			
		}

		this.setMinimum(0);
		this.setValue(0);
		this.setMaximum(totaltimes);
		this.setPaintTicks(true);
		this.setPaintLabels(true);
		this.setMinorTickSpacing(1);
		
		
		
	}
	
	
	
	public SwingWorker<Void,Integer> startPlay() {
		
		return new SwingWorker<Void,Integer>() {

			@Override
			protected Void doInBackground() throws Exception {
				int time=0;
				while(time<totaltimes) {
					waitIfStop();
					
					if(getValueIsAdjusting()) {
						time=setandGetTime(getValue());
						publish(time);
					}else {
						timelock.lock();
						time=currenttime;
						currenttime+=addvaleur;
						timelock.unlock();
						publish(time);
					}
					try {
						Thread.sleep(vitesse);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					
				}
				return null;
			}
			
			@Override
            protected void process(List<Integer> chunks) {
				
				for(Integer i : chunks){
					Image image=null;
                	if(getValueIsAdjusting()) {
                		int z=getValue(timeline,i,0,timeline.length);
                		image=imageMap.get(z);
                	}else {
                		image=imageMap.get(i);
                	}
                	
                	if(image!=null) {
						try {
							queue.put(Optional.of(image));
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
                	}
                	if(i>=totaltimes) {
                		try {
							queue.put(Optional.empty());
						} catch (InterruptedException e) {
							e.printStackTrace();
						}
                	}
                    setValue(i);
                    repaint();
					
				}
                	  
                
            }
			
			@Override 
			protected void done() {
				System.out.println("done");
				vitesse=1;
				addvaleur=1;
				currenttime=0;
				
			}
		};
		
	}
	
	private int getValue(Integer[] tab,int time , int d, int f) {
		if(d>=f) {
			return -1;
		}
		
		
		int m=(d+f)/2;
		
		if(tab[m] <= time && (m + 1 >= f || tab[m + 1] > time)) {
			return tab[m];
			
		}
		if(tab[m]>time) {
			return getValue(tab,time,d,m);
		}else {
			return getValue(tab,time,m+1,f);
		}
		
		
		
		
	}
	

	public void waitIfStop() {
		stoplock.lock();
		
			try {
				if(stop) stopCond.await();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		stoplock.unlock();
	}
	public void signalContinue() {
		stoplock.lock();
		stop=false;
		stopCond.signal();
		stoplock.unlock();
		
	}
	
	public void stop() {
		stoplock.lock();
		stop=true;
		stoplock.unlock();
	}
	
	public void x0_5() {
		this.addvaleur=Math.max(addvaleur/2, 1);
		/* vitesse est le temps de sleep , plus c'est elevé plus ça va etre lent*/
		this.vitesse*=2;
	}
	
	public void x2() {
		this.addvaleur*=2;
		this.vitesse=Math.max(vitesse/2, 1);
		System.out.println(vitesse);
	}
	
	public void accelerer() {
		timelock.lock();
		currenttime=Math.min(currenttime+100, totaltimes);
		timelock.unlock();

	}
	
	public void ralentir() {
		timelock.lock();
		currenttime=Math.max(currenttime-100, 0);
		timelock.unlock();

	}
	
	public int  setandGetTime(int time) {
		timelock.lock();
		currenttime=time;
		timelock.unlock();
		return time;
	}
	
	
	
	
}