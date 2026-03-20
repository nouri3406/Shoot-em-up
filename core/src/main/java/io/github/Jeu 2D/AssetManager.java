package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

/**
 * Gestionnaire de ressources pour le jeu SpaceShoot.
 * <p>
 * Cette classe charge et stocke les textures du jeu
 * (joueur, ennemi, arrière-plan) afin d'éviter des chargements répétés.
 * Elle utilise un système de chargement paresseux (lazy loading) :
 * les textures ne sont chargées qu'une seule fois.
 * </p>
 */
public class AssetManager {
    private static Texture playerTexture;
    private static Texture enemyTexture;
    private static Texture backgroundTexture;

    private static boolean loaded = false;

    /**
     * Charge toutes les textures du jeu.
     * <p>
     * Si elles ont déjà été chargées, la méthode retourne immédiatement.
     * </p>
     * Les fichiers doivent être présents dans le dossier <code>assets/</code>.
     */
    public static void load() {
        if (loaded) return;

        try {
            playerTexture = new Texture(Gdx.files.internal("player_1.png"));
            enemyTexture = new Texture(Gdx.files.internal("enemy_2_3.png"));
            backgroundTexture = new Texture(Gdx.files.internal("space_galaxy.png"));
            loaded = true;
            System.out.println("Textures loaded successfully");
        } catch (Exception e) {
            System.err.println("Error loading textures: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Retourne la texture du joueur.
     * <p>
     * Si les textures n'ont pas encore été chargées, elles le sont automatiquement.
     * </p>
     *
     * @return texture du joueur
     */
    public static Texture getPlayerTexture() {
        if (!loaded) load();
        return playerTexture;
    }

    /**
     * Retourne la texture de l'ennemi.
     * <p>
     * Si les textures n'ont pas encore été chargées, elles le sont automatiquement.
     * </p>
     *
     * @return texture de l'ennemi
     */
    public static Texture getEnemyTexture() {
        if (!loaded) load();
        return enemyTexture;
    }

    /**
     * Retourne la texture d'arrière-plan.
     * <p>
     * Si les textures n'ont pas encore été chargées, elles le sont automatiquement.
     * </p>
     *
     * @return texture de l'arrière-plan
     */
    public static Texture getBackgroundTexture() {
        if (!loaded) load();
        return backgroundTexture;
    }

    /**
     * Libère toute la mémoire allouée aux textures.
     * <p>
     * Cette méthode doit être appelée lors de la fermeture du jeu
     * ou du changement d'écran pour éviter les fuites de mémoire.
     * </p>
     */
    public static void dispose() {
        if (playerTexture != null) playerTexture.dispose();
        if (enemyTexture != null) playerTexture.dispose();
        if (backgroundTexture != null) playerTexture.dispose();
        loaded = false;
    }

    /**
     * Indique si les textures sont déjà chargées.
     *
     * @return true si les textures sont chargées, sinon false
     */
    public static boolean isLoaded() {
        return loaded;
    }
}
