package com.asocity.skypirate000889.screens;

import com.asocity.skypirate000889.Constants;
import com.asocity.skypirate000889.MainGame;
import com.asocity.skypirate000889.UiFactory;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.StretchViewport;

/**
 * Cinematic zone-transition screen shown between zones.
 * Caller passes the zone index so we show the correct name and subtitle.
 */
public class ZoneBannerScreen implements Screen {

    private static final String BG = "ui/zone_banner_screen.png";

    private static final String[] ZONE_NAMES = {
        "TRADE WINDS",
        "TEMPEST BELT",
        "SKY FORTRESS"
    };
    private static final String[] ZONE_SUBTITLES = {
        "Clear skies and golden opportunity await",
        "Lightning and fury — brace for battle",
        "The final stronghold — claim your glory"
    };

    private final MainGame game;
    private final int      zoneIndex;
    private final Stage    stage;

    public ZoneBannerScreen(MainGame game, int zoneIndex) {
        this.game      = game;
        this.zoneIndex = zoneIndex;

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        stage = new Stage(new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT));
        buildUI();
        Gdx.input.setInputProcessor(stage);
    }

    private void buildUI() {
        // Zone name  — top-Y=170, size=500x100 → libgdxY=480-170-100=210
        Label.LabelStyle titleStyle = new Label.LabelStyle(game.fontTitle, Color.WHITE);
        String name = (zoneIndex >= 0 && zoneIndex < ZONE_NAMES.length)
                ? ZONE_NAMES[zoneIndex] : "UNKNOWN ZONE";
        Label nameLabel = new Label(name, titleStyle);
        nameLabel.setWidth(500f);
        nameLabel.setAlignment(Align.center);
        nameLabel.setPosition((Constants.WORLD_WIDTH - 500f) / 2f, 210f);
        stage.addActor(nameLabel);

        // Subtitle — top-Y=285, size=400x44 → libgdxY=480-285-44=151
        Label.LabelStyle bodyStyle = new Label.LabelStyle(game.fontBody, Color.WHITE);
        String sub = (zoneIndex >= 0 && zoneIndex < ZONE_SUBTITLES.length)
                ? ZONE_SUBTITLES[zoneIndex] : "";
        Label subLabel = new Label(sub, bodyStyle);
        subLabel.setWidth(400f);
        subLabel.setAlignment(Align.center);
        subLabel.setWrap(true);
        subLabel.setPosition((Constants.WORLD_WIDTH - 400f) / 2f, 151f);
        stage.addActor(subLabel);

        // CONTINUE — top-Y=360, size=220x52 → libgdxY=480-360-52=68
        TextButton.TextButtonStyle rect = UiFactory.makeRectStyle(game.manager, game.fontBody);
        TextButton continueBtn = UiFactory.makeButton("CONTINUE", rect, 220f, 52f);
        continueBtn.setPosition((Constants.WORLD_WIDTH - 220f) / 2f, 68f);
        continueBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(continueBtn);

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
