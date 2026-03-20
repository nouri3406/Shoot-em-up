package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

/**
 * Represents an enemy ship in the SpaceShoot game.
 *
 * <p><b>Simplified behavior (v2):</b></p>
 * <ul>
 *     <li>Enemies always spawn at the top of the screen</li>
 *     <li>Enemies move straight downward toward the player's Y level</li>
 *     <li>No rotation or homing — purely vertical movement</li>
 *     <li>Destroyed when leaving the bottom of the screen</li>
 * </ul>
 */
public class Enemy extends GameObject {

    /** Movement speed of the enemy (pixels per second). */
    private float speed = Constants.ENEMY_SPEED;

    /**
     * Creates an enemy instance.
     *
     * @param world   The Box2D world where the body will be created.
     * @param x       Initial X spawn position (in pixels).
     * @param y       Initial Y spawn position (in pixels) — should be above screen.
     * @param texture Texture used to draw the enemy.
     */
    public Enemy(World world, float x, float y, Texture texture) {
        super(world, x, y, Constants.ENEMY_WIDTH, Constants.ENEMY_HEIGHT, texture);
        this.maxHealth = Constants.ENEMY_MAX_HEALTH;
        this.currentHealth = maxHealth;
        body.setFixedRotation(true);
    }

    /**
     * Updates the enemy: moves straight down.
     * Flags itself for destruction if it goes below the screen.
     *
     * @param delta     Time elapsed since last update.
     * @param playerPos Player position (used only for X alignment if needed — ignored here).
     */
    public void update(float delta, Vector2 playerPos) {
        if (destroyed || toDestroy) return;

        body.setLinearVelocity(0, -speed / Constants.getPPM());

        Vector2 pos = getPosition();
        
        if (pos.y < -Constants.ENEMY_HEIGHT) {
            toDestroy = true;
        }
    }

    /**
     * Not used. Enemy update requires the player's position signature for API compatibility.
     *
     * @param delta Time elapsed since last update.
     */
    @Override
    public void update(float delta) {
    }

    /**
     * Renders the enemy using a SpriteBatch.
     *
     * @param batch The SpriteBatch used to draw the enemy.
     */
    @Override
    public void render(SpriteBatch batch) {
        if (texture != null && !destroyed) {
            Vector2 pos = getPosition();
            
            batch.draw(
                texture,
                pos.x - width / 2f,
                pos.y - height / 2f,
                width / 2f, height / 2f,
                width, height,
                1, 1,
                180f,           
                0, 0,
                texture.getWidth(), texture.getHeight(),
                false, false
            );
        }
    }
}