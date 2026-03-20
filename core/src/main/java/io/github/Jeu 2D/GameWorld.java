package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.TimeUtils;

/**
 * Represents the game world and logic of SpaceShoot (simplified v2).
 *
 * <p><b>Simplified behavior:</b></p>
 * <ul>
 *     <li>Enemies spawn exclusively from the TOP of the screen</li>
 *     <li>Player shoots with LEFT CLICK or SPACE</li>
 *     <li>Difficulty scales over time (speed + spawn rate)</li>
 * </ul>
 */
public class GameWorld {

    private World world;
    private Player player;
    private Array<Enemy> enemies;
    private Array<Bullet> bullets;

    private long lastEnemySpawnTime;
    private float enemySpawnInterval;
    private float baseSpawnInterval = 1.5f;

    private int score = 0;
    private boolean gameOver = false;
    private float gameTime = 0f;
    private int difficultyLevel = 0;
    private int scorePerKill = 100;

    public GameWorld() {
        world = new World(new Vector2(0, 0), true);
        enemies = new Array<>();
        bullets = new Array<>();

        float playerX = Constants.SCREEN_WIDTH / 2f;
        float playerY = 100;
        player = new Player(world, playerX, playerY, AssetManager.getPlayerTexture());

        lastEnemySpawnTime = TimeUtils.nanoTime();
        enemySpawnInterval = Constants.ENEMY_SPAWN_INTERVAL;

        setupCollisionListener();
    }

    private void setupCollisionListener() {
        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {
                handleCollision(contact.getFixtureA(), contact.getFixtureB());
                handleCollision(contact.getFixtureB(), contact.getFixtureA());
            }

            private void handleCollision(Fixture a, Fixture b) {
                Object userDataA = a.getUserData();
                Object userDataB = b.getUserData();

                if (userDataA instanceof Bullet && userDataB instanceof Enemy) {
                    Bullet bullet = (Bullet) userDataA;
                    Enemy enemy = (Enemy) userDataB;
                    if (!bullet.shouldDestroy() && !enemy.shouldDestroy()) {
                        bullet.setToDestroy(true);
                        enemy.takeDamage(Constants.BULLET_DAMAGE);
                        SoundManager.playHit();
                        if (enemy.isDead()) {
                            score += scorePerKill;
                            SoundManager.playExplosion();
                        }
                    }
                }

                if (userDataA instanceof Enemy && userDataB instanceof Player) {
                    Enemy enemy = (Enemy) userDataA;
                    Player p = (Player) userDataB;
                    if (!enemy.shouldDestroy() && !p.isDead()) {
                        p.takeDamage(Constants.ENEMY_COLLISION_DAMAGE);
                        enemy.setToDestroy(true);
                        SoundManager.playHit();
                        if (p.isDead()) {
                            gameOver = true;
                            SoundManager.playExplosion();
                            SoundManager.stopMusic();
                        }
                    }
                }
            }

            @Override public void endContact(Contact contact) {}
            @Override public void preSolve(Contact contact, Manifold oldManifold) {}
            @Override public void postSolve(Contact contact, ContactImpulse impulse) {}
        });
    }

    public void update(float delta) {
        if (gameOver) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) restart();
            return;
        }

        gameTime += delta;
        int newLevel = (int)(gameTime / 60f);
        if (newLevel > difficultyLevel) increaseDifficulty();

        world.step(Constants.TIME_STEP, Constants.VELOCITY_ITERATIONS, Constants.POSITION_ITERATIONS);

        player.update(delta);
        handleInput();
        spawnEnemies();
        updateEntities(delta);
        cleanupEntities();
    }

    private void increaseDifficulty() {
        difficultyLevel++;
        enemySpawnInterval = Math.max(baseSpawnInterval - (difficultyLevel * 0.2f), 0.3f);
        scorePerKill = 100 + (difficultyLevel * 25);
    }

    private void handleInput() {
        boolean shoot = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)
                     || Gdx.input.isKeyJustPressed(Input.Keys.SPACE);
        if (shoot) {
            Bullet bullet = player.shoot(world);
            if (bullet != null) {
                bullets.add(bullet);
                SoundManager.playShoot();
            }
        }
    }

    private void spawnEnemies() {
        long currentTime = TimeUtils.nanoTime();
        if ((currentTime - lastEnemySpawnTime) / 1_000_000_000f > enemySpawnInterval) {
            spawnEnemy();
            lastEnemySpawnTime = currentTime;
        }
    }

    /**
     * Spawns a single enemy at a random X position at the TOP of the screen.
     */
    private void spawnEnemy() {
        float x = (float)(Math.random() * Constants.SCREEN_WIDTH);
        float y = Constants.SCREEN_HEIGHT + Constants.ENEMY_HEIGHT;
        enemies.add(new Enemy(world, x, y, AssetManager.getEnemyTexture()));
    }

    private void updateEntities(float delta) {
        for (Enemy enemy : enemies) enemy.update(delta, player.getPosition());
        for (Bullet bullet : bullets) bullet.update(delta);
    }

    private void cleanupEntities() {
        Array<Bullet> toRemoveBullets = new Array<>();
        for (Bullet bullet : bullets) {
            if (bullet.shouldDestroy()) { bullet.dispose(world); toRemoveBullets.add(bullet); }
        }
        bullets.removeAll(toRemoveBullets, true);

        Array<Enemy> toRemoveEnemies = new Array<>();
        for (Enemy enemy : enemies) {
            if (enemy.shouldDestroy()) { enemy.dispose(world); toRemoveEnemies.add(enemy); }
        }
        enemies.removeAll(toRemoveEnemies, true);
    }

    public void restart() {
        for (Enemy e : enemies) e.dispose(world);
        for (Bullet b : bullets) b.dispose(world);
        player.dispose(world);
        enemies.clear();
        bullets.clear();

        player = new Player(world, Constants.SCREEN_WIDTH / 2f, 100, AssetManager.getPlayerTexture());
        score = 0;
        gameOver = false;
        gameTime = 0f;
        difficultyLevel = 0;
        scorePerKill = 100;
        enemySpawnInterval = baseSpawnInterval;
        lastEnemySpawnTime = TimeUtils.nanoTime();
        SoundManager.playMusic();
    }

    public void render(SpriteBatch batch) {
        batch.begin();
        player.render(batch);
        for (Enemy e : enemies) e.render(batch);
        for (Bullet b : bullets) b.render(batch);
        batch.end();
    }

    public Player getPlayer() { return player; }
    public Array<Enemy> getEnemies() { return enemies; }
    public Array<Bullet> getBullets() { return bullets; }
    public int getScore() { return score; }
    public boolean isGameOver() { return gameOver; }
    public World getWorld() { return world; }
    public int getDifficultyLevel() { return difficultyLevel; }
    public float getGameTime() { return gameTime; }
    public float getEnemySpawnInterval() { return enemySpawnInterval; }
    public int getScorePerKill() { return scorePerKill; }
    
    void setGameOver(boolean gameOver) { this.gameOver = gameOver; }
    void setScore(int score) { this.score = score; }
    void setGameTime(float gameTime) { this.gameTime = gameTime; }
    void setDifficultyLevel(int level) { this.difficultyLevel = level; }
    void addEnemy(Enemy e) { enemies.add(e); }
    void addBullet(Bullet b) { bullets.add(b); }

    public void dispose() {
        for (Enemy e : enemies) e.dispose(world);
        for (Bullet b : bullets) b.dispose(world);
        player.dispose(world);
        world.dispose();
    }
}