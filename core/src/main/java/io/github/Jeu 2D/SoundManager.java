package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

/**
 * Manages all sounds and music for the SpaceShoot game.
 * <p>
 * Provides methods to load, play, and stop music and sound effects,
 * with basic cooldown handling to prevent overlapping sounds.
 */
public class SoundManager {

    /** Background music */
    private static Music backgroundMusic;

    /** Sound effect for shooting */
    private static Sound shootSound;

    /** Sound effect for explosions */
    private static Sound explosionSound;

    /** Sound effect for hits */
    private static Sound hitSound;

    /** Flag indicating if sounds are successfully loaded */
    private static boolean soundsLoaded = false;

    /** Cooldowns for each sound in seconds */
    private static float shootCooldown = 0.01f;
    private static float explosionCooldown = 0.02f;
    private static float hitCooldown = 0.01f;

    /** Last playback time for each sound (in seconds) */
    private static float lastShootTime = 0;
    private static float lastExplosionTime = 0;
    private static float lastHitTime = 0;

    /**
     * Loads all sound assets and background music.
     * Should be called once at game initialization.
     */
    public static void load() {
        try {
            backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("Sounds/lofi-sample-if-i-cant-have-you-330746.mp3"));
            shootSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/sfx-1.wav"));
            explosionSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/retro-explode-1-236678.wav"));
            hitSound = Gdx.audio.newSound(Gdx.files.internal("Sounds/impact.shoot.wav"));

            soundsLoaded = true;
            System.out.println("Sons loaded successfully");
        } catch (Exception e) {
            System.out.println("Erreur chargement sons (le jeu continue sans son)");
            e.printStackTrace();
            soundsLoaded = false;
        }
    }

    /**
     * Plays the background music if not already playing.
     * Music loops indefinitely.
     */
    public static void playMusic() {
        if (soundsLoaded && backgroundMusic != null && !backgroundMusic.isPlaying()) {
            backgroundMusic.setLooping(true);
            backgroundMusic.play();
        }
    }

    /**
     * Stops the background music.
     */
    public static void stopMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
    }

    /**
     * Plays the shooting sound, respecting the cooldown to avoid overlapping.
     */
    public static void playShoot() {
        float now = getTime();
        if (soundsLoaded && shootSound != null && now - lastShootTime >= shootCooldown) {
            shootSound.play(0.6f);
            lastShootTime = now;
        }
    }

    /**
     * Plays the explosion sound, respecting the cooldown.
     */
    public static void playExplosion() {
        float now = getTime();
        if (soundsLoaded && explosionSound != null && now - lastExplosionTime >= explosionCooldown) {
            explosionSound.play(0.7f);
            lastExplosionTime = now;
        }
    }

    /**
     * Plays the hit sound, respecting the cooldown.
     */
    public static void playHit() {
        float now = getTime();
        if (soundsLoaded && hitSound != null && now - lastHitTime >= hitCooldown) {
            hitSound.play(0.7f);
            lastHitTime = now;
        }
    }

    /**
     * Returns the current time in seconds.
     *
     * @return Current time in seconds.
     */
    private static float getTime() {
        return System.nanoTime() / 1_000_000_000f;
    }

    /**
     * Disposes all loaded sounds and music.
     * Should be called when the game exits to free resources.
     */
    public static void dispose() {
        if (backgroundMusic != null) backgroundMusic.dispose();
        if (shootSound != null) shootSound.dispose();
        if (explosionSound != null) explosionSound.dispose();
        if (hitSound != null) hitSound.dispose();
    }
}
