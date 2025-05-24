package Visionneuse;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import javax.swing.*;

import EditeurScenario.FactoryImageIcon;
import io.ChargerFile.*;

public class Visionneuse extends JFrame {

	private final int MAXIMAGE = 100;

	private JToolBar bar;

	private String[] iconspaths = { "play.png",
			"pause.png",
			"ralentir.png",
			"accelerer.png",
			"accex2.png",
			"acce05.png",
			"loop.png"
	};

	private Boolean enableloop = false;

	private BlockingQueue<Optional<Image>> queue = new ArrayBlockingQueue<>(MAXIMAGE);
	private ImagePanel imagepanel;
	private Timeline timeline;
	private SwingWorker timelineworker;
	private SwingWorker imagepanelworker;

	private JButton createButton(String iconpath) {
		ImageIcon icon = FactoryImageIcon.createImageIconFromRessource(iconpath);
		JButton b = new JButton(icon);
		return b;
	}

	private void createToolBar(JFrame frame) {
		bar = new JToolBar();

		JButton play = createButton(iconspaths[0]);
		JButton pause = createButton(iconspaths[1]);

		play.addActionListener(e -> {
			play.setEnabled(false);
			pause.setEnabled(true);
			if ((timelineworker != null && imagepanelworker != null)
					&& (!timelineworker.isDone() || !imagepanelworker.isDone())) {
				timeline.signalContinue();
			} else {
				play(e);

			}

		});

		bar.add(play);

		pause.addActionListener(e -> {
			timeline.stop();
			pause.setEnabled(false);
			play.setEnabled(true);
		});
		bar.add(pause);

		JButton ralentir = createButton(iconspaths[2]);
		ralentir.addActionListener(e -> {
			timeline.ralentir();
		});
		bar.add(ralentir);
		JButton acce = createButton(iconspaths[3]);
		acce.addActionListener(e -> {
			timeline.accelerer();
		});
		bar.add(acce);

		JButton x2 = createButton(iconspaths[4]);
		x2.addActionListener(e -> {
			timeline.x2();
		});
		bar.add(x2);

		JButton x0_5 = createButton(iconspaths[5]);
		x0_5.addActionListener(e -> {
			timeline.x0_5();
		});
		bar.add(x0_5);

		JButton loop = createButton(iconspaths[6]);
		loop.addActionListener(e -> {
			enableloop = true;
		});

		bar.add(loop);
		frame.add(bar, BorderLayout.NORTH);

	}

	private File getScenario(File[] files) {
		for (File f : files) {
			if (f.getName().equals("scenario.txt")) {
				return f;
			}
		}
		return null;
	}

	private boolean isFilmCorrupt(File[] files, String[] imagesname, Image[] images) {
		HashMap<String, File> filesexist = new HashMap<>();
		for (File f : files) {
			filesexist.put(f.getName(), f);
		}
		int i = 0;
		for (String name : imagesname) {
			File f = filesexist.get(name);

			if (f == null) {
				return true;
			}
			images[i] = new ImageIcon(f.getAbsolutePath()).getImage();
			i++;
		}
		return false;
	}
	

	public void showMessageAndOut(String message) {
		JOptionPane.showMessageDialog(this, message);
		System.exit(0);

	}

	public void play(ActionEvent e) {
		new Thread(()->{
			do{
				Thread t=Replay(e);
				t.start();
				try {
					t.join();
				} catch (InterruptedException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
				

			}while(enableloop);

		}).start();

	}

	public Thread Replay(ActionEvent e) {
		imagepanelworker = imagepanel.playFilm();
		imagepanelworker.execute();
		timelineworker = timeline.startPlay();
		timelineworker.execute();
		JButton play = (JButton) e.getSource();
		Thread d = new Thread(() -> {
			while (!timelineworker.isDone() || !imagepanelworker.isDone()) {
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e1) {
					e1.printStackTrace();
				}
			}
			play.setEnabled(true);
		});

		return d;

	}

	public Visionneuse() {
		JFileChooser fc = new JFileChooser();
		fc.setFileFilter(new FiltreDirectory());
		fc.setMultiSelectionEnabled(false);
		fc.setFileFilter(new FiltreDirectory());
		fc.setFileSelectionMode(fc.DIRECTORIES_ONLY);
		int res;

		res = fc.showOpenDialog(this);
		Image[] images = null;
		ArrayList<String> imagesnames = new ArrayList<>();
		ArrayList<Integer> times = new ArrayList<>();

		if (res == JFileChooser.APPROVE_OPTION) {

			File i = fc.getSelectedFile();
			File[] files = i.listFiles();
			File scenario = getScenario(files);
			if (scenario == null) {
				showMessageAndOut("Ce n'est pas un film");

			}

			try (BufferedReader reader = new BufferedReader(new FileReader(scenario))) {
				String ligne;
				while ((ligne = reader.readLine()) != null) {
					String[] l = ligne.split(",");
					if (l.length != 2) {
						showMessageAndOut("Film corrompue");
					}
					imagesnames.add(l[0]);
					int temp=0;
					try {
						temp=Integer.parseInt(l[1]);
					}catch (NumberFormatException e) {
						showMessageAndOut("Film corrompue");
					}
					times.add(temp);

				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			images = new Image[imagesnames.size()];

			if (isFilmCorrupt(files, imagesnames.toArray(new String[0]), images)) {
				showMessageAndOut("Film corrompue");
			}

		} else {
			System.exit(0);
		}

		timeline = new Timeline(queue, images, times.toArray(new Integer[0]));
		imagepanel = new ImagePanel(queue);
		imagepanel.setImage(images[0]);

		createToolBar(this);

		this.add(imagepanel, BorderLayout.CENTER);
		this.add(timeline, BorderLayout.SOUTH);
		this.pack();
		this.setVisible(true);
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);

	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(
				new Runnable() {
					@Override
					public void run() {
						new Visionneuse();
					}

				});
	}

}