package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;

/**
 * Représente une balle (projectile) tirée par le joueur ou par un ennemi.
 * <p>
 * La balle possède :
 *  <ul>
 *      <li>une durée de vie limitée (lifetime)</li>
 *      <li>une vitesse et une direction (angle)</li>
 *      <li>un corps physique Box2D configuré comme sensor</li>
 *      <li>une destruction automatique lorsqu’elle sort de l’écran
 *          ou lorsque sa durée de vie expire</li>
 *  </ul>
 * Les collisions sont gérées par Box2D via les sensor fixtures.
 * </p>
 */
public class Bullet extends GameObject {
    private float speed = Constants.BULLET_SPEED;
    private float angle;

    private float lifetime = Constants.BULLET_LIFETIME;
    private float currentLifetime = 0f;

    /**
     * Crée une nouvelle balle à une position et un angle donnés.
     *
     * @param world le monde Box2D dans lequel créer la balle
     * @param x position initiale en pixels
     * @param y position initiale en pixels
     * @param angle angle en radians indiquant la direction du tir
     */
    public Bullet(World world, float x, float y, float angle) {
        super(world, x, y, Constants.BULLET_WIDTH, Constants.BULLET_HEIGHT, null);
        this.angle = angle;
        this.maxHealth = 1;
        this.currentHealth = maxHealth;

        setupBulletPhysics();
    }

    /**
     * Configure le comportement physique de la balle :
     * <ul>
     *     <li>fixture en mode sensor (pas de blocage)</li>
     *     <li>velocity initiale basée sur l’angle</li>
     *     <li>rotation figée</li>
     *     <li>activation du flag "bullet" pour une détection précise</li>
     * </ul>
     */
    private void setupBulletPhysics() {
        // Reconfigurer le fixture pour être un sensor (pas de collision physique)
        for (Fixture fixture : body.getFixtureList()) {
            fixture.setSensor(true);
        }

        // Définir la vélocité
        float vx = MathUtils.cos(angle) * speed / Constants.getPPM();
        float vy = MathUtils.sin(angle) * speed / Constants.getPPM();

        body.setLinearVelocity(vx, vy);
        body.setTransform(body.getPosition(), angle);
        body.setBullet(true); // Important pour la détection rapide
        body.setFixedRotation(true);
    }

    /**
     * Crée le corps Box2D de la balle.
     * <p>
     * Le corps est un DynamicBody contenant un cercle très léger
     * configuré en sensor afin de détecter uniquement les contacts.
     * </p>
     */
    @Override
    protected void createBody(World world, float x, float y) {
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.DynamicBody;
        bodyDef.position.set(x / Constants.getPPM(), y / Constants.getPPM());
        bodyDef.bullet = true;

        body = world.createBody(bodyDef);

        com.badlogic.gdx.physics.box2d.CircleShape shape = new com.badlogic.gdx.physics.box2d.CircleShape();
        shape.setRadius(width / 2 / Constants.getPPM());

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = shape;
        fixtureDef.density = 0.1f;
        fixtureDef.isSensor = true; // Pas de collision physique

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData(this);

        shape.dispose();
        body.setUserData(this);
    }

    /**
     * Met à jour l’état de la balle :
     * <ul>
     *     <li>gère la durée de vie</li>
     *     <li>supprime la balle lorsqu’elle sort de l’écran</li>
     *     <li>déclenche la destruction si sa vie tombe à zéro</li>
     * </ul>
     *
     * @param delta temps écoulé depuis la dernière frame
     */
    @Override
    public void update(float delta) {
        if (destroyed) return;

        // Gestion du lifetime
        currentLifetime += delta;
        if (currentLifetime >= lifetime) {
            toDestroy = true;
            return;
        }

        // Suppression si hors écran (avec marge)
        Vector2 pos = getPosition();
        if (pos.x < -100 || pos.x > Gdx.graphics.getWidth() + 100 ||
            pos.y < -100 || pos.y > Gdx.graphics.getHeight() + 100) {
            toDestroy = true;
        }

        // Suppression si points de vie épuisés
        if (currentHealth <= 0) {
            toDestroy = true;
        }
    }

    /**
     * Le rendu des balles est effectué ailleurs (ShapeRenderer),
     * donc cette méthode est volontairement vide.
     *
     * @param batch batch graphique (non utilisé ici)
     */
    @Override
    public void render(SpriteBatch batch) {
        // Les bullets sont rendus avec ShapeRenderer dans renderBullet()
    }
}
