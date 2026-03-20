package com.mygame.hub.games.SpaceShoot;

/**
 * Classe contenant toutes les constantes du jeu SpaceShoot.
 * <p>
 * Cette classe regroupe les paramètres de physique, de joueur, d'ennemis, de projectiles,
 * ainsi que les réglages d'écran et de score. Toutes les constantes sont publiques et statiques.
 * La classe est finale et son constructeur est privé pour empêcher toute instanciation.
 */
public final class Constants {

    /** --- Physics --- */

    /** Pixels par mètre pour la conversion Box2D */
    private static final float PPM = 100f;

    /** Pas de temps pour la simulation Box2D (60 FPS) */
    public static final float TIME_STEP = 1/60f;

    /** Nombre d'itérations pour la résolution des vitesses */
    public static final int VELOCITY_ITERATIONS = 8;

    /** Nombre d'itérations pour la résolution des positions */
    public static final int POSITION_ITERATIONS = 3;

    /** --- Game settings --- */

    /** Largeur de l'écran du jeu */
    public static final int SCREEN_WIDTH = 1366;

    /** Hauteur de l'écran du jeu */
    public static final int SCREEN_HEIGHT = 768;

    /** --- Player --- */

    /** Vitesse de déplacement du joueur (pixels par seconde) */
    public static final float PLAYER_SPEED = 300f;

    /** Largeur du sprite du joueur */
    public static final float PLAYER_WIDTH = 60f;

    /** Hauteur du sprite du joueur */
    public static final float PLAYER_HEIGHT = 60f;

    /** Points de vie maximum du joueur */
    public static final int PLAYER_MAX_HEALTH = 100;

    /** Délai entre chaque tir du joueur (en secondes) */
    public static final float PLAYER_SHOOT_COOLDOWN = 0.15f;

    /** --- Enemy --- */

    /** Vitesse de déplacement des ennemis */
    public static final float ENEMY_SPEED = 130f;

    /** Largeur du sprite d'un ennemi */
    public static final float ENEMY_WIDTH = 50f;

    /** Hauteur du sprite d'un ennemi */
    public static final float ENEMY_HEIGHT = 50f;

    /** Points de vie maximum d'un ennemi */
    public static final int ENEMY_MAX_HEALTH = 60;

    /** Intervalle entre les spawns d'ennemis (en secondes) */
    public static final float ENEMY_SPAWN_INTERVAL = 1f;

    /** --- Bullet --- */

    /** Vitesse d'un projectile */
    public static final float BULLET_SPEED = 1000f;

    /** Largeur d'un projectile */
    public static final float BULLET_WIDTH = 10f;

    /** Hauteur d'un projectile */
    public static final float BULLET_HEIGHT = 10f;

    /** Durée de vie d'un projectile (en secondes) */
    public static final float BULLET_LIFETIME = 2.5f;

    /** Dégâts infligés par un projectile */
    public static final int BULLET_DAMAGE = 25;

    /** --- Collision damage --- */

    /** Dégâts infligés au joueur lors d'une collision avec un ennemi */
    public static final int ENEMY_COLLISION_DAMAGE = 25;

    /** --- Score --- */

    /** Points gagnés par le joueur lors de la destruction d'un ennemi */
    public static final int ENEMY_KILL_SCORE = 100;

    /** --- Méthodes utilitaires --- */

    /**
     * Retourne la valeur PPM (Pixels Per Meter) utilisée pour la physique Box2D.
     * @return Pixels par mètre
     */
    public static float getPPM() {
        return PPM;
    }

    /** Constructeur privé pour empêcher l'instanciation */
    private Constants() { }
}
