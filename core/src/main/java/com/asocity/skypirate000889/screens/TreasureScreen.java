package com.asocity.skypirate000889.screens;

import com.asocity.skypirate000889.Constants;
import com.asocity.skypirate000889.MainGame;
import com.asocity.skypirate000889.UiFactory;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;

/**
 * Shown after completing a run — displays doubloons earned and lets player claim or double them.
 */
public class TreasureScreen implements Screen {

    private static final String BG = "ui/treasure_screen.png";

    private final MainGame game;
    private final int      doubloonsEarned;
    private final Stage    stage;

    public TreasureScreen(MainGame game, int doubloonsEarned) {
        this.game            = game;
        this.doubloonsEarned = doubloonsEarned;

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        game.playSound("sounds/sfx/sfx_level_complete.ogg");

        stage = new Stage(new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT));
        buildUI();
        Gdx.input.setInputProcessor(stage);
    }

    private void buildUI() {
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,  Color.WHITE);

        // Title
        Label titleLabel = new Label("TREASURE COLLECTED!", titleStyle);
        titleLabel.setWidth(Constants.WORLD_WIDTH);
        titleLabel.setAlignment(Align.center);
        titleLabel.setPosition(0, 420f);
        stage.addActor(titleLabel);

        // Doubloons earned
        Label earnedLabel = new Label("Doubloons: " + doubloonsEarned, bodyStyle);
        earnedLabel.setWidth(Constants.WORLD_WIDTH);
        earnedLabel.setAlignment(Align.center);
        earnedLabel.setPosition(0, 350f);
        stage.addActor(earnedLabel);

        // Star icon + current balance
        Image starIcon = new Image(game.manager.get("ui/buttons/star.png", Texture.class));
        starIcon.setSize(32f, 32f);
        starIcon.setPosition(Constants.WORLD_WIDTH / 2f - 80f, 310f);
        stage.addActor(starIcon);

        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int balance = prefs.getInteger(Constants.PREF_COINS, 0);
        Label balanceLabel = new Label("Balance: " + balance, bodyStyle);
        balanceLabel.setPosition(Constants.WORLD_WIDTH / 2f - 40f, 310f);
        stage.addActor(balanceLabel);

        TextButton.TextButtonStyle rect = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // CLAIM — top-Y=390, size=260x60 → libgdxY=480-390-60=30
        TextButton claimBtn = UiFactory.makeButton("CLAIM", rect, 260f, 60f);
        claimBtn.setPosition((Constants.WORLD_WIDTH - 260f) / 2f, 30f);
        claimBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.playSound("sounds/sfx/sfx_coin.ogg");
                awardCoins(doubloonsEarned);
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(claimBtn);

        // CONTINUE (skip) — top-Y=450 → y = 480-450-44 = -14, clamp to 2
        TextButton continueBtn = UiFactory.makeButton("SKIP", rect, 200f, 44f);
        continueBtn.setPosition((Constants.WORLD_WIDTH - 200f) / 2f, 2f);
        continueBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                awardCoins(doubloonsEarned);
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(continueBtn);

        stage.addListener(new InputListener() {
            @Override public boolean keyDown(com.badlogic.gdx.scenes.scene2d.InputEvent ev, int keycode) {
                if (keycode == Input.Keys.BACK) {
                    awardCoins(doubloonsEarned);
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        });
    }

    private void awardCoins(int amount) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int current = prefs.getInteger(Constants.PREF_COINS, 0);
        prefs.putInteger(Constants.PREF_COINS, current + amount);
        prefs.flush();
    }

    @Override public void show() { Gdx.input.setInputProcessor(stage); }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}
    @Override public void dispose() { stage.dispose(); }
}
