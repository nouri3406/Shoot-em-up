package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * Handles rendering of the SpaceShoot game.
 * <p>
 * GameRenderer is responsible for:
 * <ul>
 *     <li>Drawing sprites (player, enemies, bullets, background)</li>
 *     <li>Drawing shapes (health bars, bullet shapes)</li>
 *     <li>Displaying UI elements (score, life, instructions)</li>
 *     <li>Rendering the loading screen if assets are not ready</li>
 * </ul>
 */
public class GameRenderer {

    /** Reference to the game logic world. */
    private final GameWorld gameWorld;

    /** Camera for rendering. */
    private final OrthographicCamera camera;

    /** Batch for drawing textures. */
    private final SpriteBatch batch;

    /** ShapeRenderer for basic shapes (health bars, bullets). */
    private final ShapeRenderer shapeRenderer;

    /** Font used for UI rendering. */
    private final BitmapFont font;

    /**
     * Creates a renderer for the game using a provided GameWorld.
     *
     * @param gameWorld the logic world containing entities and game state.
     */
    public GameRenderer(GameWorld gameWorld) {
        this.gameWorld = gameWorld;
        this.batch = new SpriteBatch();
        this.shapeRenderer = new ShapeRenderer();
        this.font = new BitmapFont();
        this.font.getData().setScale(2);
        this.camera = new OrthographicCamera();
        setupCamera();
    }

    /** Initializes camera size based on screen dimensions. */
    private void setupCamera() {
        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    /**
     * Main render method called every frame.
     * Manages:
     * <ul>
     *     <li>Clearing the screen</li>
     *     <li>Rendering loading screen if assets aren't ready</li>
     *     <li>Rendering sprites, shapes, and UI elements</li>
     * </ul>
     */
    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);
        camera.update();

        if (!AssetManager.isLoaded()) {
            renderLoadingScreen();
            return;
        }

        renderSprites();
        renderShapes();
        renderUI();
    }

    /** Displays a loading screen while waiting for AssetManager to finish. */
    private void renderLoadingScreen() {
        batch.begin();
        font.draw(batch, "Loading...",
            Gdx.graphics.getWidth() / 2f - 50,
            Gdx.graphics.getHeight() / 2f);
        batch.end();
    }

    /**
     * Renders all textured game elements:
     * <ul>
     *     <li>Background</li>
     *     <li>Player</li>
     *     <li>Enemies</li>
     *     <li>Bullets</li>
     * </ul>
     */
    private void renderSprites() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        try {
            if (AssetManager.getBackgroundTexture() != null) {
                batch.draw(AssetManager.getBackgroundTexture(), 0, 0,
                    Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            }

            if (gameWorld.getPlayer() != null) {
                gameWorld.getPlayer().render(batch);
            }

            for (Enemy enemy : gameWorld.getEnemies()) {
                enemy.render(batch);
            }

            for (Bullet bullet : gameWorld.getBullets()) {
                bullet.render(batch);
            }

        } catch (Exception e) {
            System.err.println("Error in renderSprites: " + e.getMessage());
        }

        batch.end();
    }

    /**
     * Renders shapes such as:
     * <ul>
     *     <li>Health bars</li>
     *     <li>Bullet shapes</li>
     * </ul>
     */
    private void renderShapes() {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        try {
            if (gameWorld.getPlayer() != null) {
                gameWorld.getPlayer().renderHealthBar(shapeRenderer);
            }

            for (Enemy enemy : gameWorld.getEnemies()) {
                enemy.renderHealthBar(shapeRenderer);
            }

            for (Bullet bullet : gameWorld.getBullets()) {
                bullet.renderBullet(shapeRenderer);
            }

        } catch (Exception e) {
            System.err.println("Error in renderShapes: " + e.getMessage());
        }

        shapeRenderer.end();
    }

    /**
     * Renders the user interface:
     * <ul>
     *     <li>Score</li>
     *     <li>Player life</li>
     *     <li>Instructions</li>
     *     <li>Game Over screen</li>
     * </ul>
     */
    private void renderUI() {
        batch.begin();

        try {
            font.draw(batch, "SCORE: " + gameWorld.getScore(),
                10, Gdx.graphics.getHeight() - 10);

            if (gameWorld.getPlayer() != null) {
                font.draw(batch,
                    "Life: " + gameWorld.getPlayer().getCurrentHealth()
                        + "/" + gameWorld.getPlayer().getMaxHealth(),
                    10, Gdx.graphics.getHeight() - 50);
            }

            if (!gameWorld.isGameOver()) {
                font.getData().setScale(1);
                font.draw(batch, "Press ESC to return to Hub", 10, 30);
                font.getData().setScale(2);
            }

            if (gameWorld.isGameOver()) {
                font.getData().setScale(3);
                font.draw(batch, "GAME OVER",
                    Gdx.graphics.getWidth() / 2f - 150,
                    Gdx.graphics.getHeight() / 2f + 50);

                font.getData().setScale(2);
                font.draw(batch, "Score final: " + gameWorld.getScore(),
                    Gdx.graphics.getWidth() / 2f - 100,
                    Gdx.graphics.getHeight() / 2f);

                font.draw(batch, "Appuyez sur R pour rejouer",
                    Gdx.graphics.getWidth() / 2f - 180,
                    Gdx.graphics.getHeight() / 2f - 50);

                font.draw(batch, "Appuyez sur ESC pour retourner au Hub",
                    Gdx.graphics.getWidth() / 2f - 200,
                    Gdx.graphics.getHeight() / 2f - 100);
            }

        } catch (Exception e) {
            System.err.println("Error in renderUI: " + e.getMessage());
        }

        batch.end();
    }

    /**
     * Called when the window is resized.
     *
     * @param width  new window width
     * @param height new window height
     */
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
    }

    /**
     * Disposes all allocated rendering resources.
     * Must be called when leaving the game.
     */
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
        font.dispose();
    }
}
