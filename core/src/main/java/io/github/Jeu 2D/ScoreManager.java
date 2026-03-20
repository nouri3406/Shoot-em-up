package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Gdx;
import java.util.*;

/**
 * Manages high scores for the SpaceShoot game.
 * <p>
 * Keeps track of the top scores, allows checking if a score is a high score,
 * adding new scores, and rendering the score list.
 */
public class ScoreManager {

    /** List of high score entries */
    private static List<ScoreEntry> highScores = new ArrayList<>();

    /** Maximum number of high scores stored */
    private static final int MAX_SCORES = 10;

    /**
     * Initializes the high score list with default entries if empty.
     * This should be called once at game start.
     */
    public static void init() {
        if (highScores.isEmpty()) {
            highScores.add(new ScoreEntry("AAA", 1000));
            highScores.add(new ScoreEntry("BBB", 800));
            highScores.add(new ScoreEntry("CCC", 600));
            highScores.add(new ScoreEntry("DDD", 400));
            highScores.add(new ScoreEntry("EEE", 200));
        }
    }

    /**
     * Checks if a given score qualifies as a high score.
     *
     * @param score The score to check
     * @return true if the score is high enough to enter the top list
     */
    public static boolean isHighScore(int score) {
        if (highScores.size() < MAX_SCORES) return true;

        for (ScoreEntry entry : highScores) {
            if (score > entry.score) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds a new score to the high score list.
     * Automatically sorts the list and trims it to the maximum size.
     *
     * @param name  The player's name
     * @param score The score achieved
     */
    public static void addScore(String name, int score) {
        highScores.add(new ScoreEntry(name, score));
        highScores.sort((a, b) -> Integer.compare(b.score, a.score)); // Sort descending

        if (highScores.size() > MAX_SCORES) {
            highScores = highScores.subList(0, MAX_SCORES);
        }
    }

    /**
     * Returns a list of high scores as strings in the format "NAME:SCORE".
     *
     * @return List of formatted high score strings
     */
    public static List<String> getScores() {
        List<String> scoreStrings = new ArrayList<>();
        for (ScoreEntry entry : highScores) {
            scoreStrings.add(entry.name + ":" + entry.score);
        }
        return scoreStrings;
    }

    /**
     * Renders the high scores on the screen using the provided SpriteBatch and BitmapFont.
     * Includes the title, each high score, and restart instructions.
     *
     * @param batch The SpriteBatch used for drawing
     * @param font  The BitmapFont used for text
     */
    public static void renderScores(com.badlogic.gdx.graphics.g2d.SpriteBatch batch,
                                    com.badlogic.gdx.graphics.g2d.BitmapFont font) {
        int screenWidth = Gdx.graphics.getWidth();
        int screenHeight = Gdx.graphics.getHeight();

        font.draw(batch, "TOP SCORES", screenWidth/2 - 80, screenHeight - 100);

        float y = screenHeight - 150;
        for (String score : getScores()) {
            String[] parts = score.split(":");
            font.draw(batch, parts[0] + " - " + parts[1], screenWidth/2 - 60, y);
            y -= 40;
        }

        // Instructions
        font.draw(batch, "Press R to restart", screenWidth/2 - 100, 100);
    }

    /** Internal class representing a single high score entry. */
    private static class ScoreEntry {
        /** Player's name */
        String name;
        /** Player's score */
        int score;

        /**
         * Creates a new ScoreEntry.
         *
         * @param name  Player name
         * @param score Score achieved
         */
        ScoreEntry(String name, int score) {
            this.name = name;
            this.score = score;
        }
    }
}
