package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

/**
 * Base abstract class for all physical game objects in the SpaceShoot game.
 * <p>
 * A GameObject represents any entity using:
 * <ul>
 *     <li>a Box2D physics body</li>
 *     <li>a width and height (in pixels)</li>
 *     <li>a texture (optional)</li>
 *     <li>health management</li>
 *     <li>destruction lifecycle (toDestroy / destroyed)</li>
 * </ul>
 *
 * This class provides:
 * <ul>
 *     <li>Position + angle utilities (pixel space)</li>
 *     <li>Rendering helper (texture drawing)</li>
 *     <li>Health + damage system</li>
 *     <li>Physics body creation and disposal</li>
 *     <li>Basic health bar rendering</li>
 * </ul>
 *
 * All objects extending this class must implement {@link #update(float)}.
 */
public abstract class GameObject {

    /** Box2D physics body associated with this object. */
    protected Body body;

    /** Width of the object in pixels. */
    protected float width;

    /** Height of the object in pixels. */
    protected float height;

    /** Optional texture used to render the object. */
    protected Texture texture;

    /** Current hit points. */
    protected int currentHealth;

    /** Maximum hit points. */
    protected int maxHealth;

    /** Flag indicating the object should be destroyed soon. */
    protected boolean toDestroy = false;

    /** Flag indicating the object has been destroyed and removed. */
    protected boolean destroyed = false;

    /**
     * Creates a new physical game object with a Box2D body.
     *
     * @param world   The Box2D world where the object body will be created.
     * @param x       Initial X position in pixels.
     * @param y       Initial Y position in pixels.
     * @param width   Width of the object (pixels).
     * @param height  Height of the object (pixels).
     * @param texture Optional rendering texture (can be null).
     */
    public GameObject(World world, float x, float y, float width, float height, Texture texture) {
        this.width = width;
        this.height = height;
        this.texture = texture;
        this.maxHealth = 100;
        this.currentHealth = maxHealth;

        createBody(world, x, y);
    }

    /**
     * Creates the Box2D body and fixture for this object.
     *
     * <p>Default behavior:</p>
     * <ul>
     *     <li>Dynamic body</li>
     *     <li>Circle shape</li>
     *     <li>No friction or restitution (space-like behavior)</li>
     * </ul>
     *
     * @param world The world instance.
     * @param x     X position in pixels.
     * @param y     Y position in pixels.
     */
    protected void createBody(World world, float x, float y) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x / Constants.getPPM(), y / Constants.getPPM());
        bodyDef.fixedRotation = false;
        bodyDef.linearDamping = 0f; // No drag in space

        body = world.createBody(bodyDef);

        CircleShape shape = new CircleShape();
        shape.setRadius(width / 2 / Constants.getPPM());

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 1.0f;
        fixtureDef.friction = 0f;
        fixtureDef.restitution = 0f;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData(this);

        shape.dispose();
        body.setUserData(this);
    }

    /**
     * @return Copy of the world position in pixel units.
     */
    public Vector2 getPosition() {
        if (body == null) return new Vector2();
        return body.getPosition().cpy().scl(Constants.getPPM());
    }

    /**
     * @return The body's rotation angle in radians.
     */
    public float getAngle() {
        return (body == null) ? 0 : body.getAngle();
    }

    /**
     * Abstract update method to be implemented by all subclasses.
     *
     * @param delta Time elapsed since last frame.
     */
    public abstract void update(float delta);

    /**
     * Renders the texture of this object using a {@link SpriteBatch}.
     * Rendering only occurs if:
     * <ul>
     *     <li>texture is not null</li>
     *     <li>object is not destroyed</li>
     * </ul>
     *
     * @param batch The SpriteBatch used to draw the object.
     */
    public void render(SpriteBatch batch) {
        if (texture != null && !destroyed) {
            Vector2 pos = getPosition();
            batch.draw(texture, pos.x - width / 2f, pos.y - height / 2f, width, height);
        }
    }

    /**
     * Applies damage to the object.
     *
     * @param damage Number of hit points to remove.
     */
    public void takeDamage(int damage) {
        if (destroyed || toDestroy) return;

        currentHealth -= damage;

        if (currentHealth <= 0) {
            currentHealth = 0;
            toDestroy = true;
        }
    }

    /**
     * @return True if the object has zero health or is flagged destroyed.
     */
    public boolean isDead() {
        return currentHealth <= 0 || destroyed;
    }

    /**
     * @return True if the object should be removed from the world.
     */
    public boolean shouldDestroy() {
        return toDestroy;
    }

    /**
     * Sets the destruction flag manually.
     *
     * @param toDestroy True to remove the object soon.
     */
    public void setToDestroy(boolean toDestroy) {
        this.toDestroy = toDestroy;
    }

    /**
     * Safely destroys the Box2D body.
     *
     * @param world The Box2D world used in the game.
     */
    public void dispose(World world) {
        if (body != null && world != null && !destroyed) {
            try {
                world.destroyBody(body);
            } catch (Exception e) {
                System.err.println("Error disposing body: " + e.getMessage());
            }
            body = null;
        }
        destroyed = true;
    }

    /**
     * Renders the object's health bar above its sprite.
     *
     * @param shapeRenderer The ShapeRenderer used to draw the health bar.
     */
    public void renderHealthBar(ShapeRenderer shapeRenderer) {
        if (isDead() || destroyed) return;

        Vector2 pos = getPosition();
        float barWidth = width;
        float barHeight = 5;
        float barX = pos.x - barWidth / 2f;
        float barY = pos.y + height / 2f + 10;

        // Red background
        shapeRenderer.setColor(1, 0, 0, 1);
        shapeRenderer.rect(barX, barY, barWidth, barHeight);

        // Green health
        float healthPercent = (float) currentHealth / maxHealth;
        shapeRenderer.setColor(0, 1, 0, 1);
        shapeRenderer.rect(barX, barY, barWidth * healthPercent, barHeight);
    }

    /**
     * Renders a simple bullet shape using {@link ShapeRenderer}.
     *
     * @param shapeRenderer Renderer used to draw the bullet.
     */
    public void renderBullet(ShapeRenderer shapeRenderer) {
        if (destroyed) return;

        Vector2 pos = getPosition();
        shapeRenderer.setColor(1, 1, 0, 1); // Yellow
        shapeRenderer.circle(pos.x, pos.y, width / 2f);
    }

    // Getters
    public int getCurrentHealth() { return currentHealth; }
    public int getMaxHealth() { return maxHealth; }
    public Body getBody() { return body; }
}
