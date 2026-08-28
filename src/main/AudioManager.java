package main;

import javax.sound.sampled.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class AudioManager {

    private static AudioManager instance;

    public static synchronized AudioManager getInstance() {
        if (instance == null) instance = new AudioManager();
        return instance;
    }

    private float musicVolume = 0.6f;
    private float sfxVolume   = 0.8f;
    private boolean muted     = false;

    private Clip   currentMusic     = null;
    private String currentMusicKey  = "";

    private final Map<String, byte[]> sfxCache = new HashMap<>();

    private static final Map<String, String> MUSIC_FILES = new HashMap<>();
    private static final Map<String, String> SFX_FILES   = new HashMap<>();

    static {
        MUSIC_FILES.put("menu",              "/sounds/music_menu.wav");
        MUSIC_FILES.put("level1",     "/sounds/music_birdsChirping.wav");
        MUSIC_FILES.put("dark_forest",       "/sounds/music_dark_forest.wav");
        MUSIC_FILES.put("boss",              "/sounds/music_boss.wav");
        MUSIC_FILES.put("miniboss",          "/sounds/music_miniBoss.wav");
        MUSIC_FILES.put("dark_room_horror",  "/sounds/music_darkRoomHorror.wav");

        SFX_FILES.put("footstep", "/sounds/sfx_footstep.wav");
        SFX_FILES.put("hit",      "/sounds/sfx_hit.wav");
        SFX_FILES.put("attack",   "/sounds/sfx_attack.wav");
        SFX_FILES.put("sword",    "/sounds/sfx_sword.wav");
        SFX_FILES.put("fireball", "/sounds/sfx_fireball.wav");
        SFX_FILES.put("coin",     "/sounds/sfx_coin.wav");
        SFX_FILES.put("death",    "/sounds/sfx_death.wav");
        SFX_FILES.put("buy",      "/sounds/sfx_buy.wav");
        SFX_FILES.put("door",     "/sounds/sfx_door.wav");

        SFX_FILES.put("wave123",  "/sounds/sfx_wave123.wav");
        SFX_FILES.put("victory", "/sounds/music_victory.wav");

        MUSIC_FILES.put("level1_2_theme",    "/sounds/music_boss.wav");
    }

    private AudioManager() {
        preloadSFX();
    }

    private void preloadSFX() {
        for (Map.Entry<String, String> entry : SFX_FILES.entrySet()) {
            try {
                InputStream is = AudioManager.class.getResourceAsStream(entry.getValue());
                if (is != null) {
                    sfxCache.put(entry.getKey(), is.readAllBytes());
                    is.close();
                } else {
                    System.out.println("[AudioManager] SFX lipsă: " + entry.getValue());
                }
            } catch (IOException e) {
                System.out.println("[AudioManager] Eroare la încărcare SFX '" + entry.getKey() + "': " + e.getMessage());
            }
        }
    }

    public void playMusic(String key) {
        if (muted) return;
        if (key.equals(currentMusicKey) && currentMusic != null && currentMusic.isRunning()) return;

        stopMusic();

        String path = MUSIC_FILES.get(key);
        if (path == null) {
            System.out.println("[AudioManager] Muzică necunoscută: " + key);
            return;
        }

        try {
            InputStream is = AudioManager.class.getResourceAsStream(path);
            if (is == null) {
                System.out.println("[AudioManager] Fișier muzică lipsă: " + path);
                return;
            }

            AudioInputStream ais = AudioSystem.getAudioInputStream(
                    new java.io.BufferedInputStream(is));
            currentMusic = AudioSystem.getClip();
            currentMusic.open(ais);
            setClipVolume(currentMusic, musicVolume);
            currentMusic.setLoopPoints(0, -1); // loop exact de la primul la ultimul sample
            currentMusic.loop(Clip.LOOP_CONTINUOUSLY);
            currentMusicKey = key;

        } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
            System.out.println("[AudioManager] Eroare muzică '" + key + "': " + e.getMessage());
        }
    }

    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.close();
            currentMusic    = null;
            currentMusicKey = "";
        }
    }

    public void pauseMusic() {
        if (currentMusic != null && currentMusic.isRunning())
            currentMusic.stop();
    }

    public void resumeMusic() {
        if (currentMusic != null && !currentMusic.isRunning() && !muted)
            currentMusic.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void playSFX(String key) {
        if (muted) return;

        byte[] data = sfxCache.get(key);
        if (data == null) {
            System.out.println("[AudioManager] SFX necunoscut sau nelncărcat: " + key);
            return;
        }

        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(
                    new java.io.ByteArrayInputStream(data));
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            setClipVolume(clip, sfxVolume);

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

            clip.start();

        } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
            System.out.println("[AudioManager] Eroare SFX '" + key + "': " + e.getMessage());
        }
    }

    public void playFootstep()  { playSFX("footstep"); }
    public void playHit()       { playSFX("hit"); }
    public void playAttack()    { playSFX("attack"); }
    public void playSword()     { playSFX("sword"); }
    public void playFireball() {
        if (muted) return;
        byte[] data = sfxCache.get("fireball");
        if (data == null) return;
        try {
            AudioInputStream ais = AudioSystem.getAudioInputStream(
                    new java.io.ByteArrayInputStream(data));
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            setClipVolume(clip, sfxVolume * 0.35f); // 35% din volumul normal
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) clip.close();
            });
            clip.start();
        } catch (UnsupportedAudioFileException | LineUnavailableException | IOException e) {
            System.out.println("[AudioManager] Eroare fireball: " + e.getMessage());
        }
    }
    public void playWave(int n) { playSFX("wave123"); }

    public void setMusicVolume(float volume) {
        this.musicVolume = clamp(volume);
        if (currentMusic != null && currentMusic.isOpen())
            setClipVolume(currentMusic, musicVolume);
    }

    public void setSFXVolume(float volume) {
        this.sfxVolume = clamp(volume);
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (muted) pauseMusic();
        else       resumeMusic();
    }

    private void setClipVolume(Clip clip, float volume) {
        if (clip == null || !clip.isOpen()) return;
        try {
            FloatControl ctrl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = volume <= 0f ? -80f : (float)(20.0 * Math.log10(volume));
            dB = Math.max(ctrl.getMinimum(), Math.min(ctrl.getMaximum(), dB));
            ctrl.setValue(dB);
        } catch (IllegalArgumentException e) {
        }
    }

    private float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    public void playCoin()  { playSFX("coin"); }
    public void playDoor()  { playSFX("door"); }
}