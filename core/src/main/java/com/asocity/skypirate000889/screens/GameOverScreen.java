package com.asocity.skypirate000889.screens;

import com.asocity.skypirate000889.Constants;
import com.asocity.skypirate000889.MainGame;
import com.asocity.skypirate000889.UiFactory;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;

public class GameOverScreen implements Screen {

    private static final String BG = "ui/game_over_screen.png";

    private final MainGame game;
    private final int      score;
    private final int      extra;   // e.g. coins collected — passed for display
    private final Stage    stage;
    private final StretchViewport viewport;

    public GameOverScreen(MainGame game, int score, int extra) {
        this.game  = game;
        this.score = score;
        this.extra = extra;

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        saveHighScore();
        LeaderboardScreen.addScore(score);

        buildUI();
        registerInput();
        game.playMusicOnce("sounds/music/music_game_over.ogg");
        game.playSound("sounds/sfx/sfx_game_over.ogg");
    }

    private void saveHighScore() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int best = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > best) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
            prefs.flush();
        }
    }

    private void buildUI() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int best = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,  Color.WHITE);
        Label.LabelStyle scoreStyle = new Label.LabelStyle(game.fontScore, new Color(1f, 0.84f, 0.31f, 1f));

        // Score display — center of scroll area
        Label scoreLabel = new Label("SCORE: " + score, scoreStyle);
        scoreLabel.setAlignment(Align.center);
        scoreLabel.setSize(Constants.WORLD_WIDTH, 40f);
        scoreLabel.setPosition(0f, 260f);
        stage.addActor(scoreLabel);

        Label bestLabel = new Label("BEST: " + best, bodyStyle);
        bestLabel.setAlignment(Align.center);
        bestLabel.setSize(Constants.WORLD_WIDTH, 32f);
        bestLabel.setPosition(0f, 215f);
        stage.addActor(bestLabel);

        Label coinsLabel = new Label("DOUBLOONS: +" + extra, bodyStyle);
        coinsLabel.setAlignment(Align.center);
        coinsLabel.setSize(Constants.WORLD_WIDTH, 32f);
        coinsLabel.setPosition(0f, 178f);
        stage.addActor(coinsLabel);

        TextButton.TextButtonStyle mainStyle = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // RETRY — top-Y=375, x=centered, size=240x56 → libgdxY = 480-375-56 = 49
        TextButton retryBtn = UiFactory.makeButton("RETRY", mainStyle, 240f, 56f);
        retryBtn.setPosition((Constants.WORLD_WIDTH - 240f) / 2f, 49f);
        retryBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(retryBtn);

        // MAIN MENU — top-Y=375, x=right@120px, size=200x56 → libgdxY=49, x=854-120-200=534
        TextButton menuBtn = UiFactory.makeButton("MAIN MENU", mainStyle, 200f, 56f);
        menuBtn.setPosition(Constants.WORLD_WIDTH - 120f - 200f, 49f);
        menuBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(menuBtn);

        // SHARE (no-op stub) — top-Y=375, x=left@120px, size=200x56 → libgdxY=49, x=120
        TextButton shareBtn = UiFactory.makeButton("SHARE", mainStyle, 200f, 56f);
        shareBtn.setPosition(120f, 49f);
        shareBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                // Share functionality requires platform bridge — stub for now
            }
        });
        stage.addActor(shareBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.playSound("sounds/sfx/sfx_button_back.ogg");
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        }));
    }

    @Override public void show()   { registerInput(); }
    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
