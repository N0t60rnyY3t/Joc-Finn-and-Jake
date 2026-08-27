package main;

import game.GamePanel;
import game.GameWindow;
import graphics.Assets;
import graphics.Camera;
import input.KeyInput;
import player.FinnFactory;
import player.JakeFactory;
import player.Player;
import states.MenuState;
import states.State;

import javax.swing.*;
import java.awt.event.KeyEvent;

public class Game implements Runnable {

    private GameWindow gameWindow;
    private GamePanel  gamePanel;
    private Thread     gameThread;
    private State      currentState;
    private KeyInput   keyInput;

    private boolean running = false;

    private Player finn;
    private Player jake;
    private input.MouseInput mouseInput;
    private Camera camera = new Camera();

    // pentru SettingsState
    public static int volume = 50;
    public static boolean musicOn = true;
    public static boolean hardcoreMode = false;

    // pentru LevelSelectState
    public static int unlockedLevel = 1;

    public static final int WIDTH  = 1280;
    public static final int HEIGHT = 720;
    public static final int FPS    = 60; //jocul incearca sa execute 60 de actualizari + randari pe secunda

    public Game() {
        init();
    }

    private void init() {
        Assets.init();

        // ADAUGĂ ACEASTĂ LINIE AICI:
        Game.unlockedLevel = new database.SaveManager().loadProgress();

        gamePanel  = new GamePanel(this);
        gameWindow = new GameWindow("Finn și Jake", gamePanel);

        reset();

        mouseInput = new input.MouseInput(this);
        gamePanel.addMouseListener(mouseInput);
        gamePanel.addMouseMotionListener(mouseInput);

        this.keyInput = new KeyInput(this);
        gamePanel.addKeyListener(this.keyInput);

        gamePanel.setFocusable(true);
        gamePanel.requestFocus();

        currentState = new MenuState(this);
    }

    public synchronized void startGame() {
        // OpenGL acceleration + thread priority pentru FPS smooth
        System.setProperty("sun.java2d.opengl", "true");
        if (running) return;
        running = true;
        gameThread = new Thread(this);
        gameThread.setPriority(Thread.MAX_PRIORITY);
        gameThread.start();
    }

    public void reset() {
        finn = new FinnFactory().createPlayer(80, 2020);
        jake = new JakeFactory().createPlayer(40, 2020);

        if (gamePanel != null) {
            SwingUtilities.invokeLater(() -> gamePanel.requestFocusInWindow());
        }
    }

    private void update() {
        if (currentState != null) currentState.update();
    }

    private void render() {
        gamePanel.repaint(); //transmite Swing ca panoul trebuie redesenat
        java.awt.Toolkit.getDefaultToolkit().sync();
    }

    public void setCurrentState(State state) {
        if (finn != null) {
            finn.handleKeyRelease(KeyEvent.VK_A);
            finn.handleKeyRelease(KeyEvent.VK_D);
            finn.handleKeyRelease(KeyEvent.VK_W);
            finn.handleKeyRelease(KeyEvent.VK_S);
            finn.handleKeyRelease(KeyEvent.VK_SPACE);
        }
        if (jake != null) {
            jake.handleKeyRelease(KeyEvent.VK_LEFT);
            jake.handleKeyRelease(KeyEvent.VK_RIGHT);
            jake.handleKeyRelease(KeyEvent.VK_UP);
            jake.handleKeyRelease(KeyEvent.VK_DOWN);
            jake.handleKeyRelease(KeyEvent.VK_ENTER);
        }

        this.currentState = state;
        SwingUtilities.invokeLater(() -> gamePanel.requestFocusInWindow());
    }

    public State getCurrentState() { return currentState; }


    public void setFinn(Player finn) { this.finn = finn; }
    public void setJake(Player jake) { this.jake = jake; }

    @Override
    public void run() { //acesta este gameloop-ul
        double timePerFrame = 1_000_000_000.0 / FPS;
        long lastTime = System.nanoTime(); //Afla cat timp a trecut de la ultima verificare.
        double delta = 0;

        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / timePerFrame; //calc cate frame-uri ar trebui sa treaca in timpul resp.
            lastTime = now;

            if (delta >= 1) { //if true atunci jocul executa un frame
                update();
                render();
                delta--;
            } else {
                // sleep mic pentru a nu consuma CPU inutil
                try { Thread.sleep(1); } catch (InterruptedException ignored) {} //atunci cand nu este suficient timp pentru urmatorul frame -> sleep 1s.
            }
        }
    }

    public GamePanel        getCanvas()     { return gamePanel;   }
    public Camera           getCamera()     { return camera;      }
    public Player           getFinn()       { return finn;        }
    public Player           getJake()       { return jake;        }
    public input.MouseInput getMouseInput() { return mouseInput;  }
    public KeyInput         getKeyInput()   { return keyInput;    }
    public GameWindow       getGameWindow() { return gameWindow;  }
}


///Game loop-ul este implementat în metoda run(), unde folosesc System.nanoTime() pentru
/// a măsura timpul dintre cadre. Variabila delta determină când trebuie executat următorul
/// frame. La fiecare frame se apelează update(), care actualizează logica jocului, și
/// render(), care redesenează GamePanel. Rata țintă este controlată prin constanta FPS,
/// setată la 60. Din aceasta
///se calculează timePerFrame, adică aproximativ 16,67 milisecunde pentru fiecare frame