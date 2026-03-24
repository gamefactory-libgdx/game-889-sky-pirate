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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardScreen implements Screen {

    private static final String BG = "ui/leaderboard_screen.png";

    private final MainGame game;
    private final Stage    stage;
    private final StretchViewport viewport;

    // ── Static helper — saves top 10 scores to SharedPreferences ───────────

    public static void addScore(int score) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        List<Integer> scores = loadScores(prefs);
        scores.add(score);
        Collections.sort(scores, Collections.reverseOrder());
        if (scores.size() > Constants.LEADERBOARD_SIZE) {
            scores = scores.subList(0, Constants.LEADERBOARD_SIZE);
        }
        prefs.putString(Constants.PREF_LEADERBOARD, encodeScores(scores));
        prefs.flush();
    }

    private static List<Integer> loadScores(Preferences prefs) {
        String raw = prefs.getString(Constants.PREF_LEADERBOARD, "");
        List<Integer> list = new ArrayList<>();
        if (raw.isEmpty()) return list;
        for (String part : raw.split(",")) {
            try { list.add(Integer.parseInt(part.trim())); } catch (NumberFormatException ignored) {}
        }
        return list;
    }

    private static String encodeScores(List<Integer> scores) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < scores.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(scores.get(i));
        }
        return sb.toString();
    }

    // ── Constructor ────────────────────────────────────────────────────────

    public LeaderboardScreen(MainGame game) {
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
        Preferences prefs  = Gdx.app.getPreferences(Constants.PREFS_NAME);
        List<Integer> top  = loadScores(prefs);

        Label.LabelStyle bodyStyle  = new Label.LabelStyle(game.fontBody,  Color.WHITE);
        Label.LabelStyle smallStyle = new Label.LabelStyle(game.fontSmall, Color.WHITE);
        Label.LabelStyle goldStyle  = new Label.LabelStyle(game.fontBody,
                new Color(1f, 0.84f, 0.31f, 1f));

        // Title — top area (top-Y≈10, banner at y=10-80 → libgdxY ≈ 400)
        Label title = new Label("TOP PIRATES", new Label.LabelStyle(game.fontTitle, Color.WHITE));
        title.setAlignment(Align.center);
        title.setSize(Constants.WORLD_WIDTH, 60f);
        title.setPosition(0f, 406f);
        stage.addActor(title);

        // Leaderboard rows — 5 rank panels stacked (top-Y=90–390, each ~55px tall)
        // 5 panels visible, libgdx bottom of top panel ≈ 480-90-55=335, stepping down
        float rowH = 52f;
        float rowStartY = 335f; // first row bottom
        float rowStep   = 58f;  // spacing between rows
        int count = Math.min(top.size(), Constants.LEADERBOARD_SIZE);
        for (int i = 0; i < Math.min(count, 5); i++) {
            float y = rowStartY - i * rowStep;
            String text = (i + 1) + ".   " + top.get(i);
            Label rowLabel = new Label(text, i == 0 ? goldStyle : bodyStyle);
            rowLabel.setAlignment(Align.center);
            rowLabel.setSize(Constants.WORLD_WIDTH - 80f, rowH);
            rowLabel.setPosition(40f, y);
            stage.addActor(rowLabel);
        }
        if (count == 0) {
            Label empty = new Label("No scores yet!", bodyStyle);
            empty.setAlignment(Align.center);
            empty.setSize(Constants.WORLD_WIDTH, rowH);
            empty.setPosition(0f, rowStartY);
            stage.addActor(empty);
        }

        TextButton.TextButtonStyle smallBtnStyle = UiFactory.makeRectStyle(game.manager, game.fontSmall);
        TextButton.TextButtonStyle mainStyle     = UiFactory.makeRectStyle(game.manager, game.fontBody);

        // BACK — top-Y=20, x=left@20, size=120x44 → libgdxY = 480-20-44 = 416
        TextButton backBtn = UiFactory.makeButton("BACK", smallBtnStyle,
                Constants.BTN_W_SMALL, Constants.BTN_H_SMALL);
        backBtn.setPosition(20f, 416f);
        backBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_back.ogg");
                game.setScreen(new MainMenuScreen(game));
            }
        });
        stage.addActor(backBtn);

        // PLAY AGAIN — top-Y=440, x=right@20, size=200x36 → libgdxY = 480-440-36 = 4, x = 854-20-200 = 634
        TextButton playAgainBtn = UiFactory.makeButton("PLAY AGAIN", smallBtnStyle, 200f, 36f);
        playAgainBtn.setPosition(Constants.WORLD_WIDTH - 20f - 200f, 4f);
        playAgainBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new GameScreen(game));
            }
        });
        stage.addActor(playAgainBtn);

        // MY RANK — top-Y=400, x=centered, size=300x52 → libgdxY = 480-400-52 = 28
        int myScore = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        int myRank  = 0;
        for (int i = 0; i < top.size(); i++) {
            if (top.get(i) >= myScore) myRank = i + 1;
        }
        String rankText = myRank > 0 ? "MY BEST: #" + myRank + " (" + myScore + ")" : "MY BEST: " + myScore;
        TextButton myRankBtn = UiFactory.makeButton(rankText, mainStyle, 300f, 52f);
        myRankBtn.setPosition((Constants.WORLD_WIDTH - 300f) / 2f, 28f);
        stage.addActor(myRankBtn);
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
