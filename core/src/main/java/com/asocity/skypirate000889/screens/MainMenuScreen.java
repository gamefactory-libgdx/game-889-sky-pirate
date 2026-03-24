package com.asocity.skypirate000889.screens;

import com.asocity.skypirate000889.Constants;
import com.asocity.skypirate000889.MainGame;
import com.asocity.skypirate000889.UiFactory;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.StretchViewport;

public class MainMenuScreen implements Screen {

    private static final String BG = "ui/main_menu_screen.png";

    private final MainGame game;
    private final Stage    stage;
    private final StretchViewport viewport;

    public MainMenuScreen(MainGame game) {
        this.game = game;

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        buildUI();
        registerInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    private void buildUI() {
        TextButton.TextButtonStyle mainStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        // PLAY — top-Y=195, size=260x60 → libgdxY = 480-195-60 = 225
        TextButton playBtn = UiFactory.makeButton("PLAY", mainStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_MAIN);
        playBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 225f);
        playBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(playBtn);

        // SHIPYARD — top-Y=270, size=260x52 → libgdxY = 480-270-52 = 158
        TextButton shipyardBtn = UiFactory.makeButton("SHIPYARD", mainStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_STD);
        shipyardBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 158f);
        shipyardBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new ShipyardScreen(game));
            }
        });
        stage.addActor(shipyardBtn);

        // LEADERBOARD — top-Y=335, size=260x52 → libgdxY = 480-335-52 = 93
        TextButton lbBtn = UiFactory.makeButton("LEADERBOARD", mainStyle,
                Constants.BTN_W_MAIN, Constants.BTN_H_STD);
        lbBtn.setPosition((Constants.WORLD_WIDTH - Constants.BTN_W_MAIN) / 2f, 93f);
        lbBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new LeaderboardScreen(game));
            }
        });
        stage.addActor(lbBtn);

        // SETTINGS — top-Y=440, x=right@20, size=120x36 → libgdxY = 480-440-36 = 4, x = 854-20-120 = 714
        TextButton settingsBtn = UiFactory.makeButton("SETTINGS", smallStyle,
                Constants.BTN_W_SMALL, 36f);
        settingsBtn.setPosition(Constants.WORLD_WIDTH - 20f - Constants.BTN_W_SMALL, 4f);
        settingsBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new SettingsScreen(game));
            }
        });
        stage.addActor(settingsBtn);
    }

    private void registerInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    Gdx.app.exit();
                    return true;
                }
                return false;
            }
        }));
    }

    @Override public void show()   { registerInput(); game.playMusic("sounds/music/music_menu.ogg"); }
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
