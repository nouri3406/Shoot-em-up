package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.TimeUtils;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

/**
 * Represents the player controlled by the user in SpaceShoot.
 *
 * <p><b>Simplified behavior (v2):</b></p>
 * <ul>
 *     <li>Moves only horizontally (LEFT/RIGHT or A/D) and vertically (UP/DOWN or W/S)</li>
 *     <li>No mouse aiming — always faces and shoots upward</li>
 *     <li>Shoot with SPACE or left mouse click</li>
 *     <li>Stays within screen bounds</li>
 * </ul>
 */
public class Player extends GameObject {

    /** Movement speed in pixels per second */
    private float speed = Constants.PLAYER_SPEED;

    /** Last time the player shot a bullet (nanoseconds) */
    private long lastShotTime = 0;

    /** Time between consecutive shots (seconds) */
    private float shootCooldown = Constants.PLAYER_SHOOT_COOLDOWN;

    /**
     * Creates a new Player instance.
     *
     * @param world   Box2D physics world
     * @param x       Initial X position in pixels
     * @param y       Initial Y position in pixels
     * @param texture Texture used to render the player
     */
    public Player(World world, float x, float y, Texture texture) {
        super(world, x, y, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT, texture);
        this.maxHealth = Constants.PLAYER_MAX_HEALTH;
        this.currentHealth = maxHealth;
        
        body.setFixedRotation(true);
    }

    /**
     * Updates the player state each frame.
     * Handles movement and screen bounds only. No mouse aiming.
     *
     * @param delta Time since last frame (seconds)
     */
    @Override
    public void update(float delta) {
        if (destroyed) return;
        handleMovement();
        keepInBounds();
    }

    /**
     * Handles keyboard movement: WASD and arrow keys.
     * Only horizontal and vertical movement — no diagonal normalization needed
     * but both axes are supported simultaneously.
     */
    private void handleMovement() {
        float vx = 0;
        float vy = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A))
            vx = -speed / Constants.getPPM();
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D))
            vx = speed / Constants.getPPM();
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W))
            vy = speed / Constants.getPPM();
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S))
            vy = -speed / Constants.getPPM();

        body.setLinearVelocity(vx, vy);
    }

    /** Ensures the player stays within screen bounds with a margin. */
    private void keepInBounds() {
        Vector2 pos = getPosition();
        float margin = 30;
        float newX = body.getPosition().x;
        float newY = body.getPosition().y;
        boolean outOfBounds = false;

        if (pos.x < margin) {
            newX = margin / Constants.getPPM();
            outOfBounds = true;
        }
        if (pos.x > Gdx.graphics.getWidth() - margin) {
            newX = (Gdx.graphics.getWidth() - margin) / Constants.getPPM();
            outOfBounds = true;
        }
        if (pos.y < margin) {
            newY = margin / Constants.getPPM();
            outOfBounds = true;
        }
        if (pos.y > Gdx.graphics.getHeight() - margin) {
            newY = (Gdx.graphics.getHeight() - margin) / Constants.getPPM();
            outOfBounds = true;
        }

        if (outOfBounds) {
            body.setTransform(newX, newY, body.getAngle());
        }
    }

    /**
     * Shoots a bullet straight upward from the player's position.
     * Respects the shoot cooldown.
     *
     * @param world Box2D world to spawn the bullet in
     * @return The new Bullet object, or null if cooldown hasn't elapsed
     */
    public Bullet shoot(World world) {
        long currentTime = TimeUtils.nanoTime();
        if ((currentTime - lastShotTime) / 1e9 < shootCooldown) return null;

        lastShotTime = currentTime;

        Vector2 pos = getPosition();
        
        float angle = MathUtils.PI / 2f;
        float offset = height / 2f + 20f;

        float startX = pos.x; 
        float startY = pos.y + offset;

        return new Bullet(world, startX, startY, angle);
    }

    /**
     * Renders the player sprite. Always displayed facing upward (no rotation).
     *
     * @param batch SpriteBatch used to draw the texture
     */
    @Override
    public void render(SpriteBatch batch) {
        if (texture != null && !destroyed) {
            Vector2 pos = getPosition();

            batch.draw(texture,
                pos.x - width / 2f,
                pos.y - height / 2f,
                width / 2f, height / 2f,
                width, height,
                1, 1,
                0f,     
                0, 0,
                texture.getWidth(), texture.getHeight(),
                false, false
            );
        }
    }

    /** @return Current shoot cooldown in seconds */
    public float getShootCooldown() { return shootCooldown; }

    /** @return Player movement speed */
    public float getSpeed() { return speed; }
}