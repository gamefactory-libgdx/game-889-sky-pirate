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

public class SettingsScreen implements Screen {

    private static final String BG = "ui/settings_screen.png";

    private final MainGame game;
    private final Stage    stage;
    private final StretchViewport viewport;

    private Label soundLabel;
    private Label musicLabel;
    private Label vibLabel;

    public SettingsScreen(MainGame game) {
        this.game = game;

        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        stage    = new Stage(viewport, game.batch);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        buildUI();
        registerInput();
    }

    private void buildUI() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        game.musicEnabled     = prefs.getBoolean(Constants.PREF_MUSIC,     true);
        game.sfxEnabled       = prefs.getBoolean(Constants.PREF_SFX,       true);
        game.vibrationEnabled = prefs.getBoolean(Constants.PREF_VIBRATION, true);

        TextButton.TextButtonStyle rectStyle  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle smallStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);

        Label.LabelStyle bodyStyle = new Label.LabelStyle(game.fontBody, Color.WHITE);

        // BACK — top-Y=20, x=left@20, size=120x44 → libgdxY = 480-20-44 = 416
        TextButton backBtn = UiFactory.makeButton("BACK", smallStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        backBtn.setPosition(20f, 416f);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_back.ogg");
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);

        // ── SOUND toggle — top-Y=108, size=540x60 → libgdxY = 480-108-60 = 312
        float toggleX = (Constants.WORLD_WIDTH - 540f) / 2f; // 157

        TextButton soundBtn = UiFactory.makeButton(
                game.sfxEnabled ? "SOUND: ON" : "SOUND: OFF", rectStyle, 540f, 60f);
        soundBtn.setPosition(toggleX, 312f);
        soundLabel = soundBtn.getLabel();
        soundBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.sfxEnabled = !game.sfxEnabled;
                prefs.putBoolean(Constants.PREF_SFX, game.sfxEnabled);
                prefs.flush();
                soundLabel.setText(game.sfxEnabled ? "SOUND: ON" : "SOUND: OFF");
                if (game.sfxEnabled) game.playSound("sounds/sfx/sfx_toggle.ogg");
            }
        });
        stage.addActor(soundBtn);

        // ── MUSIC toggle — top-Y=185, size=540x60 → libgdxY = 480-185-60 = 235
        TextButton musicBtn = UiFactory.makeButton(
                game.musicEnabled ? "MUSIC: ON" : "MUSIC: OFF", rectStyle, 540f, 60f);
        musicBtn.setPosition(toggleX, 235f);
        musicLabel = musicBtn.getLabel();
        musicBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.musicEnabled = !game.musicEnabled;
                prefs.putBoolean(Constants.PREF_MUSIC, game.musicEnabled);
                prefs.flush();
                musicLabel.setText(game.musicEnabled ? "MUSIC: ON" : "MUSIC: OFF");
                if (game.currentMusic != null) {
                    if (game.musicEnabled) game.currentMusic.play();
                    else game.currentMusic.pause();
                }
                if (game.sfxEnabled) game.playSound("sounds/sfx/sfx_toggle.ogg");
            }
        });
        stage.addActor(musicBtn);

        // ── VIBRATION toggle — top-Y=262, size=540x60 → libgdxY = 480-262-60 = 158
        TextButton vibBtn = UiFactory.makeButton(
                game.vibrationEnabled ? "VIBRATION: ON" : "VIBRATION: OFF", rectStyle, 540f, 60f);
        vibBtn.setPosition(toggleX, 158f);
        vibLabel = vibBtn.getLabel();
        vibBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.vibrationEnabled = !game.vibrationEnabled;
                prefs.putBoolean(Constants.PREF_VIBRATION, game.vibrationEnabled);
                prefs.flush();
                vibLabel.setText(game.vibrationEnabled ? "VIBRATION: ON" : "VIBRATION: OFF");
                if (game.sfxEnabled) game.playSound("sounds/sfx/sfx_toggle.ogg");
            }
        });
        stage.addActor(vibBtn);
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
