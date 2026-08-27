package graphics;
// clasa creata in sapt 9
import java.awt.image.BufferedImage;

public class Animation {
    private BufferedImage[] frames;
    private int currentFrame;
    private long lastTime;
    private long delay; // milisecunde între cadre

    public Animation(long delay) {
        this.delay = delay;
        this.currentFrame = 0;
        this.lastTime = System.currentTimeMillis();
    }

    public void setFrames(BufferedImage[] frames) {
        this.frames = frames;
        this.currentFrame = 0;
        this.lastTime = System.currentTimeMillis();
    }

    public void update() {
        if (frames == null) return;
        long now = System.currentTimeMillis();
        if (now - lastTime >= delay) {
            currentFrame = (currentFrame + 1) % frames.length;
            lastTime = now;
        }
    }

    public BufferedImage getCurrentFrame() {
        if (frames == null) return null;
        return frames[currentFrame];
    }

    /**
     * Returnează indexul frame-ului curent.
     * Folosit de Finn pentru a detecta fereastra de hit (HIT_FRAME_START..HIT_FRAME_END).
     */
    public int getCurrentFrameIndex() {
        return currentFrame;
    }

    public boolean isDone() {
        return currentFrame == frames.length - 1;
    }
}