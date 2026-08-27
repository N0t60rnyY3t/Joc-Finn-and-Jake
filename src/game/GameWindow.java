package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class GameWindow {
    private JFrame frame;

    public GameWindow(String title, GamePanel panel) {
        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_F11) toggleFullscreen();
            }
        });
    }

    public void toggleFullscreen() {
        GraphicsDevice gd = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice();

        if (!frame.isUndecorated()) {
            frame.dispose();
            frame.setUndecorated(true);
            gd.setFullScreenWindow(frame);
            frame.setVisible(true);
            frame.getContentPane().setPreferredSize(
                    java.awt.Toolkit.getDefaultToolkit().getScreenSize()
            );
        } else {
            gd.setFullScreenWindow(null);
            frame.dispose();
            frame.setUndecorated(false);
            frame.setVisible(true);
            frame.getContentPane().setPreferredSize(
                    java.awt.Toolkit.getDefaultToolkit().getScreenSize()
            );
        }
        frame.getContentPane().getComponent(0).requestFocusInWindow();
    }
}