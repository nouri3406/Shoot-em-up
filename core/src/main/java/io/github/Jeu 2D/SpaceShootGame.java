package com.mygame.hub.games.SpaceShoot;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class SpaceShootGame extends Game {

    @Override
    public void create() {
        AssetManager.load();
        SoundManager.load();
        ScoreManager.init();
        SoundManager.playMusic();
        setScreen(new GameScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
        AssetManager.dispose();
        SoundManager.dispose();
    }

    public static class GameScreen implements Screen {

        private final SpaceShootGame game;
        private GameWorld gameWorld;
        private GameRenderer gameRenderer;
        private SpriteBatch batch;
        private BitmapFont font;
        private String playerName = "";
        private boolean enteringName = false;
        private boolean showingScores = false;

        public GameScreen(SpaceShootGame game) {
            this.game = game;
        }

        @Override
        public void show() {
            gameWorld    = new GameWorld();
            gameRenderer = new GameRenderer(gameWorld);
            batch        = new SpriteBatch();
            font         = new BitmapFont();
            font.getData().setScale(1.5f);
            font.setColor(Color.WHITE);
        }

        @Override
        public void render(float delta) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                Gdx.app.exit();
                return;
            }

            Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

            if (!gameWorld.isGameOver() && !showingScores) {
                gameWorld.update(delta);
                gameRenderer.render();
            } else if (gameWorld.isGameOver() && !enteringName && !showingScores) {
                renderGameOver();
            } else if (enteringName) {
                handleNameInput();
                renderNameInput();
            } else if (showingScores) {
                renderHighScores();
            }
        }

        private void renderGameOver() {
            batch.begin();
            int sw = Gdx.graphics.getWidth();
            int sh = Gdx.graphics.getHeight();
            font.draw(batch, "GAME OVER  -  Score : " + gameWorld.getScore(),
                sw / 2f - 180, sh / 2f + 60);
            if (ScoreManager.isHighScore(gameWorld.getScore())) {
                font.draw(batch, "HIGH SCORE ! Entrez votre nom :",
                    sw / 2f - 180, sh / 2f + 10);
                enteringName = true;
            } else {
                font.draw(batch, "R  ->  Rejouer",    sw / 2f - 100, sh / 2f - 30);
                font.draw(batch, "ESC  ->  Quitter",  sw / 2f - 100, sh / 2f - 80);
            }
            batch.end();
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) restart();
        }

        private void handleNameInput() {
            for (int i = Input.Keys.A; i <= Input.Keys.Z; i++) {
                if (Gdx.input.isKeyJustPressed(i) && playerName.length() < 10) {
                    playerName += (char)('A' + (i - Input.Keys.A));
                }
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE) && playerName.length() > 0) {
                playerName = playerName.substring(0, playerName.length() - 1);
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                ScoreManager.addScore(playerName.isEmpty() ? "PLAYER" : playerName,
                    gameWorld.getScore());
                enteringName  = false;
                showingScores = true;
            }
        }

        private void renderNameInput() {
            int sw = Gdx.graphics.getWidth();
            int sh = Gdx.graphics.getHeight();
            batch.begin();
            font.draw(batch, "HIGH SCORE ! Entrez votre nom :", sw / 2f - 180, sh / 2f + 50);
            font.draw(batch, playerName + "_",                   sw / 2f - 50,  sh / 2f);
            font.draw(batch, "ENTER  ->  Confirmer",             sw / 2f - 100, sh / 2f - 50);
            batch.end();
        }

        private void renderHighScores() {
            batch.begin();
            ScoreManager.renderScores(batch, font);
            font.draw(batch, "R  ->  Rejouer  |  ESC  ->  Quitter",
                Gdx.graphics.getWidth() / 2f - 160, 50);
            batch.end();
            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) restart();
        }

        private void restart() {
            playerName    = "";
            enteringName  = false;
            showingScores = false;
            gameWorld.restart();
            gameRenderer  = new GameRenderer(gameWorld);
        }

        @Override
        public void resize(int width, int height) {
            if (gameRenderer != null) gameRenderer.resize(width, height);
        }

        @Override
        public void dispose() {
            if (gameWorld    != null) gameWorld.dispose();
            if (gameRenderer != null) gameRenderer.dispose();
            if (batch        != null) batch.dispose();
            if (font         != null) font.dispose();
        }

        @Override public void pause()  {}
        @Override public void resume() {}
        @Override public void hide()   {}
    }
}
