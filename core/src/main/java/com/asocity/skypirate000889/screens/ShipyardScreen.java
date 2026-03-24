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
 * Shipyard / Shop screen.
 * Power-ups: Shield (20), Magnet (30), 2× Score (50)
 * Ship skins: default (free), Skin 2 (100), Skin 3 (150)
 */
public class ShipyardScreen implements Screen {

    private static final String BG = "ui/shipyard_screen.png";

    private final MainGame  game;
    private final Stage     stage;
    private       Preferences prefs;
    private       int          coins;
    private       Label        coinLabel;

    public ShipyardScreen(MainGame game) {
        this.game = game;

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        game.playMusic("sounds/music/music_menu.ogg");

        prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        coins = prefs.getInteger(Constants.PREF_COINS, 0);

        stage = new Stage(new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT));
        buildUI();
        Gdx.input.setInputProcessor(stage);
    }

    private void buildUI() {
        TextButton.TextButtonStyle rect  = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton.TextButtonStyle small = UiFactory.makeRectStyle(game.manager, game.fontSmall);
        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,  Color.WHITE);
        Label.LabelStyle smallStyle = new Label.LabelStyle(game.fontSmall, Color.WHITE);
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.WHITE);

        // Title
        Label title = new Label("SHIPYARD", titleStyle);
        title.setWidth(Constants.WORLD_WIDTH);
        title.setAlignment(Align.center);
        title.setPosition(0, 430f);
        stage.addActor(title);

        // Coin balance HUD — top-Y=20, x=right@20 → libgdxX=854-180-20=654, libgdxY=480-20-44=416
        Image starImg = new Image(game.manager.get("ui/buttons/star.png", Texture.class));
        starImg.setSize(32f, 32f);
        starImg.setPosition(650f, 420f);
        stage.addActor(starImg);
        coinLabel = new Label(String.valueOf(coins), bodyStyle);
        coinLabel.setPosition(686f, 420f);
        stage.addActor(coinLabel);

        // ── POWER-UPS section ─────────────────────────────────────────────
        Label puHeader = new Label("POWER-UPS", bodyStyle);
        puHeader.setPosition(40f, 380f);
        stage.addActor(puHeader);

        // Shield  row y=330
        addPowerUpRow("SHIELD", "5s invincibility", Constants.PRICE_SHIELD,
                Constants.PREF_SHIELD_OWNED, 330f, small, smallStyle);

        // Magnet row y=270
        addPowerUpRow("MAGNET", "Auto-collect 10s", Constants.PRICE_MAGNET,
                Constants.PREF_MAGNET_OWNED, 270f, small, smallStyle);

        // 2× Score row y=210
        addPowerUpRow("2\u00d7 SCORE", "Double points", Constants.PRICE_DOUBLE_SCORE,
                Constants.PREF_DOUBLE_OWNED, 210f, small, smallStyle);

        // ── SHIP SKINS section ────────────────────────────────────────────
        Label skinsHeader = new Label("SHIP SKINS", bodyStyle);
        skinsHeader.setPosition(40f, 160f);
        stage.addActor(skinsHeader);

        addSkinRow("DEFAULT SKIN", 0, 0,    90f, small, smallStyle);
        addSkinRow("STORM SKIN",   1, 100,  50f, small, smallStyle);
        addSkinRow("SHADOW SKIN",  2, 150,  10f, small, smallStyle);

        // BACK button — top-Y=20, x=left@20 → libgdxX=20, libgdxY=480-20-44=416
        TextButton backBtn = UiFactory.makeButton("BACK", rect, 120f, 44f);
        backBtn.setPosition(20f, 416f);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.playSound("sounds/sfx/sfx_button_back.ogg");
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);

        stage.addListener(new InputListener() {
            @Override public boolean keyDown(com.badlogic.gdx.scenes.scene2d.InputEvent ev, int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        });
    }

    private void addPowerUpRow(String name, String desc, int price, String prefKey,
                               float y, TextButton.TextButtonStyle style, Label.LabelStyle labelStyle) {
        Label nameL = new Label(name + " — " + desc, labelStyle);
        nameL.setPosition(40f, y + 14f);
        stage.addActor(nameL);

        boolean owned = prefs.getBoolean(prefKey, false);
        String btnText = owned ? "OWNED" : price + " \u2605";
        TextButton btn = UiFactory.makeButton(btnText, style, 180f, 44f);
        btn.setPosition(Constants.WORLD_WIDTH - 200f, y);
        if (!owned) {
            btn.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent e, Actor a) {
                    buyPowerUp(prefKey, price, btn);
                }
            });
        }
        stage.addActor(btn);
    }

    private void addSkinRow(String name, int skinIdx, int price,
                            float y, TextButton.TextButtonStyle style, Label.LabelStyle labelStyle) {
        Label nameL = new Label(name, labelStyle);
        nameL.setPosition(40f, y + 14f);
        stage.addActor(nameL);

        int currentSkin = prefs.getInteger(Constants.PREF_SKIN, 0);
        boolean selected  = (currentSkin == skinIdx);
        boolean purchased = (skinIdx == 0) || prefs.getBoolean("skin_owned_" + skinIdx, false);

        String btnText = selected ? "EQUIPPED" : (purchased ? "EQUIP" : price + " \u2605");
        TextButton btn = UiFactory.makeButton(btnText, style, 180f, 44f);
        btn.setPosition(Constants.WORLD_WIDTH - 200f, y);
        btn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                selectSkin(skinIdx, price, btn);
            }
        });
        stage.addActor(btn);
    }

    private void buyPowerUp(String prefKey, int price, TextButton btn) {
        if (coins >= price) {
            coins -= price;
            prefs.putInteger(Constants.PREF_COINS, coins);
            prefs.putBoolean(prefKey, true);
            prefs.flush();
            coinLabel.setText(String.valueOf(coins));
            btn.setText("OWNED");
            game.playSound("sounds/sfx/sfx_coin.ogg");
        } else {
            game.playSound("sounds/sfx/sfx_hit.ogg");
        }
    }

    private void selectSkin(int skinIdx, int price, TextButton btn) {
        boolean purchased = (skinIdx == 0) || prefs.getBoolean("skin_owned_" + skinIdx, false);
        if (!purchased) {
            if (coins >= price) {
                coins -= price;
                prefs.putInteger(Constants.PREF_COINS, coins);
                prefs.putBoolean("skin_owned_" + skinIdx, true);
                prefs.flush();
                coinLabel.setText(String.valueOf(coins));
                game.playSound("sounds/sfx/sfx_coin.ogg");
            } else {
                game.playSound("sounds/sfx/sfx_hit.ogg");
                return;
            }
        }
        prefs.putInteger(Constants.PREF_SKIN, skinIdx);
        prefs.flush();
        game.playSound("sounds/sfx/sfx_button_click.ogg");
        btn.setText("EQUIPPED");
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
