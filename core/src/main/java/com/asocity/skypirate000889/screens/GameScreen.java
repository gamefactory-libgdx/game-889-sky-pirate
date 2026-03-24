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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;

/**
 * Main gameplay screen — jetpack-joyride style.
 * Hold screen to thrust up, release to fall.
 * Avoid obstacles, collect doubloons.
 * Zone transitions at ZONE_1_DISTANCE and ZONE_2_DISTANCE.
 */
public class GameScreen implements Screen {

    // ── Generated UI background ─────────────────────────────────────────────
    private static final String BG_GAME = "ui/game_screen.png";

    // ── Sprite paths (discovered via ls assets/sprites/) ───────────────────
    private static final String PLAYER_IDLE = "sprites/character/Idle.png";
    private static final String PLAYER_RUN  = "sprites/character/Run.png";
    private static final String PLAYER_JUMP = "sprites/character/Jump.png";
    private static final String PLAYER_HURT = "sprites/character/Hurt.png";
    private static final String OBS_TEX     = "sprites/tileset/1.png";   // obstacle
    private static final String COIN_TEX    = "ui/buttons/star.png";     // doubloon

    // ── Layout constants ────────────────────────────────────────────────────
    private static final float PW = Constants.PLAYER_WIDTH;
    private static final float PH = Constants.PLAYER_HEIGHT;
    private static final float OW = Constants.OBSTACLE_WIDTH;

    private final MainGame game;
    private final Stage    stage;

    // ── Player state ─────────────────────────────────────────────────────────
    private float   playerY;
    private float   velY;
    private boolean thrusting;
    private float   invincTimer;
    private int     health;

    // ── Scroll / distance ────────────────────────────────────────────────────
    private float scrollSpeed;
    private float distanceTravelled;
    private int   currentZone;
    private boolean zoneBannerShown;

    // ── Obstacles ────────────────────────────────────────────────────────────
    private final Array<Rectangle> obstacles   = new Array<>();
    private float obstacleTimer;

    // ── Coins ────────────────────────────────────────────────────────────────
    private final Array<Rectangle> coins = new Array<>();
    private float coinTimer;

    // ── Power-up state ───────────────────────────────────────────────────────
    private boolean shieldActive;
    private boolean magnetActive;
    private boolean doubleScore;
    private float   shieldTimer;
    private float   magnetTimer;

    // ── Scoring ──────────────────────────────────────────────────────────────
    private int   score;
    private int   coinsCollected;

    // ── Parallax bg layers ──────────────────────────────────────────────────
    private float bgOffset1, bgOffset2;

    // ── Game state ───────────────────────────────────────────────────────────
    private boolean paused;
    private boolean gameOver;

    // ── HUD labels ───────────────────────────────────────────────────────────
    private Label scoreLabel;
    private Label coinHudLabel;

    public GameScreen(MainGame game) {
        this.game = game;

        // Load assets
        ensureLoaded(BG_GAME);
        ensureLoaded(PLAYER_IDLE);
        ensureLoaded(PLAYER_RUN);
        ensureLoaded(PLAYER_JUMP);
        ensureLoaded(PLAYER_HURT);
        ensureLoaded(OBS_TEX);
        // COIN_TEX (star.png) already loaded in loadCoreAssets

        // Load saved power-ups
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        shieldActive = prefs.getBoolean(Constants.PREF_SHIELD_OWNED, false);
        magnetActive = prefs.getBoolean(Constants.PREF_MAGNET_OWNED, false);
        doubleScore  = prefs.getBoolean(Constants.PREF_DOUBLE_OWNED, false);
        if (shieldActive) { shieldTimer = Constants.SHIELD_DURATION; prefs.putBoolean(Constants.PREF_SHIELD_OWNED, false); prefs.flush(); }
        if (magnetActive) { magnetTimer = Constants.MAGNET_DURATION; prefs.putBoolean(Constants.PREF_MAGNET_OWNED, false); prefs.flush(); }
        if (doubleScore)  { prefs.putBoolean(Constants.PREF_DOUBLE_OWNED, false); prefs.flush(); }

        // Reset state
        playerY          = Constants.PLAYER_START_Y - PH / 2f;
        velY             = 0;
        health           = Constants.PLAYER_MAX_HEALTH;
        scrollSpeed      = Constants.SCROLL_SPEED_INITIAL;
        distanceTravelled = 0;
        currentZone      = Constants.ZONE_TRADE_WINDS;
        score            = 0;
        coinsCollected   = 0;

        game.playMusic("sounds/music/music_gameplay.ogg");

        stage = new Stage(new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT));
        buildHUD();
        Gdx.input.setInputProcessor(stage);
    }

    private void ensureLoaded(String path) {
        if (!game.manager.isLoaded(path)) {
            game.manager.load(path, Texture.class);
            game.manager.finishLoading();
        }
    }

    // ── HUD ─────────────────────────────────────────────────────────────────

    private void buildHUD() {
        Label.LabelStyle hudStyle = new Label.LabelStyle(game.fontHud, Color.WHITE);

        // PAUSE button — top-Y=10, x=right@10 → libgdxX=784, libgdxY=410
        TextButton.TextButtonStyle round = UiFactory.makeRoundStyle(game.manager, game.fontHud);
        TextButton pauseBtn = UiFactory.makeRoundButton("||", round,
                Constants.BTN_W_ROUND, Constants.BTN_H_ROUND);
        pauseBtn.setPosition(784f, 410f);
        pauseBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                if (!gameOver) {
                    game.playSound("sounds/sfx/sfx_button_click.ogg");
                    game.setScreen(new PauseScreen(game, GameScreen.this));
                }
            }
        });
        stage.addActor(pauseBtn);

        // Doubloon icon + counter — top-Y=10, x=left@10 → libgdxX=10, libgdxY=426
        Image starImg = new Image(game.manager.get(COIN_TEX, Texture.class));
        starImg.setSize(26f, 26f);
        starImg.setPosition(10f, 430f);
        stage.addActor(starImg);
        coinHudLabel = new Label("0", hudStyle);
        coinHudLabel.setPosition(40f, 430f);
        stage.addActor(coinHudLabel);

        // Score — top-Y=10, x=centered (altitude) → libgdxX=307, libgdxY=446
        scoreLabel = new Label("0m", hudStyle);
        scoreLabel.setPosition(307f, 446f);
        stage.addActor(scoreLabel);

        stage.addListener(new InputListener() {
            @Override public boolean keyDown(InputEvent ev, int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        });
    }

    // ── Update ──────────────────────────────────────────────────────────────

    private void update(float delta) {
        if (gameOver) return;

        // Thrust — poll input directly (works through any Stage event capture)
        thrusting = Gdx.input.isTouched();

        // Physics
        float accel = thrusting ? Constants.THRUST : Constants.GRAVITY;
        velY += accel * delta;
        velY  = MathUtils.clamp(velY, Constants.MAX_FALL_SPEED, Constants.MAX_RISE_SPEED);
        playerY += velY * delta;

        // Clamp to world bounds
        if (playerY < 0) {
            playerY = 0;
            velY    = 0;
            triggerGameOver();
            return;
        }
        if (playerY > Constants.WORLD_HEIGHT - PH) {
            playerY = Constants.WORLD_HEIGHT - PH;
            velY    = 0;
        }

        // Scroll speed ramp
        scrollSpeed = Math.min(scrollSpeed + Constants.SCROLL_ACCEL * delta, Constants.SCROLL_SPEED_MAX);

        // Distance & score
        distanceTravelled += scrollSpeed * delta;
        score = (int)(distanceTravelled * Constants.DISTANCE_SCORE_RATE);
        if (doubleScore) score *= 2;
        scoreLabel.setText((int) distanceTravelled + "m");

        // Parallax offsets
        bgOffset1 = (bgOffset1 + scrollSpeed * Constants.BG_LAYER1_SPEED * delta)
                % Constants.WORLD_WIDTH;
        bgOffset2 = (bgOffset2 + scrollSpeed * Constants.BG_LAYER2_SPEED * delta)
                % Constants.WORLD_WIDTH;

        // Zone transitions
        checkZoneTransition();

        // Invincibility
        if (invincTimer > 0) invincTimer -= delta;
        if (shieldTimer  > 0) { shieldTimer -= delta; if (shieldTimer <= 0) shieldActive = false; }
        if (magnetTimer  > 0) { magnetTimer -= delta; if (magnetTimer <= 0) magnetActive = false; }

        // Spawn obstacles
        obstacleTimer += delta;
        if (obstacleTimer >= Constants.OBSTACLE_SPAWN_INTERVAL) {
            obstacleTimer = 0;
            spawnObstaclePair();
        }

        // Spawn coins
        coinTimer += delta;
        if (coinTimer >= 1.5f) {
            coinTimer = 0;
            spawnCoin();
        }

        // Move & check obstacles
        Rectangle playerRect = new Rectangle(Constants.PLAYER_START_X, playerY, PW, PH);
        for (int i = obstacles.size - 1; i >= 0; i--) {
            Rectangle obs = obstacles.get(i);
            obs.x -= scrollSpeed * delta;
            if (obs.x + OW < 0) { obstacles.removeIndex(i); continue; }
            if (!shieldActive && invincTimer <= 0 && playerRect.overlaps(obs)) {
                obstacles.removeIndex(i);
                health--;
                invincTimer = 1.5f;
                game.playSound("sounds/sfx/sfx_hit.ogg");
                game.vibrate(80);
                if (health <= 0) { triggerGameOver(); return; }
            }
        }

        // Move & check coins
        Rectangle playerMagnetRect = magnetActive
                ? new Rectangle(Constants.PLAYER_START_X - Constants.MAGNET_RADIUS,
                                 playerY - Constants.MAGNET_RADIUS,
                                 PW + Constants.MAGNET_RADIUS * 2f,
                                 PH + Constants.MAGNET_RADIUS * 2f)
                : playerRect;

        for (int i = coins.size - 1; i >= 0; i--) {
            Rectangle coin = coins.get(i);
            // Magnet pull
            if (magnetActive) {
                float cx = coin.x + coin.width / 2f;
                float cy = coin.y + coin.height / 2f;
                float px = Constants.PLAYER_START_X + PW / 2f;
                float py = playerY + PH / 2f;
                float dx = px - cx, dy = py - cy;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist < Constants.MAGNET_RADIUS) {
                    coin.x += dx / dist * 400f * delta;
                    coin.y += dy / dist * 400f * delta;
                }
            }
            coin.x -= scrollSpeed * delta;
            if (coin.x + coin.width < 0) { coins.removeIndex(i); continue; }
            if (playerRect.overlaps(coin)) {
                coins.removeIndex(i);
                coinsCollected++;
                coinHudLabel.setText(String.valueOf(coinsCollected));
                game.playSound("sounds/sfx/sfx_coin.ogg");
            }
        }
    }

    private void checkZoneTransition() {
        int targetZone = Constants.ZONE_TRADE_WINDS;
        if (distanceTravelled >= Constants.ZONE_2_DISTANCE) {
            targetZone = Constants.ZONE_SKY_FORTRESS;
        } else if (distanceTravelled >= Constants.ZONE_1_DISTANCE) {
            targetZone = Constants.ZONE_TEMPEST_BELT;
        }

        if (targetZone != currentZone && !zoneBannerShown) {
            currentZone    = targetZone;
            zoneBannerShown = true;
            game.setScreen(new ZoneBannerScreen(game, currentZone));
        }
        // Reset flag when we're past the next threshold
        if (zoneBannerShown && currentZone == Constants.ZONE_TRADE_WINDS) zoneBannerShown = false;
    }

    private void spawnObstaclePair() {
        float gap     = Constants.OBSTACLE_GAP;
        float gapY    = MathUtils.random(gap / 2f + 20f,
                Constants.WORLD_HEIGHT - gap / 2f - 20f);
        float h       = (Constants.WORLD_HEIGHT - gap) / 2f;
        float spawnX  = Constants.WORLD_WIDTH + 20f;

        // Bottom obstacle
        obstacles.add(new Rectangle(spawnX, 0, OW, gapY - gap / 2f));
        // Top obstacle
        obstacles.add(new Rectangle(spawnX, gapY + gap / 2f, OW,
                Constants.WORLD_HEIGHT - (gapY + gap / 2f)));
    }

    private void spawnCoin() {
        float y = MathUtils.random(40f, Constants.WORLD_HEIGHT - 72f);
        coins.add(new Rectangle(Constants.WORLD_WIDTH + 10f, y,
                Constants.COIN_WIDTH, Constants.COIN_HEIGHT));
    }

    private void triggerGameOver() {
        if (gameOver) return;
        gameOver = true;
        saveScore();
        game.playSound("sounds/sfx/sfx_game_over.ogg");
        game.playMusicOnce("sounds/music/music_game_over.ogg");
        // Delay transition
        final float[] delay = {1.2f};
        com.badlogic.gdx.utils.Timer.schedule(new com.badlogic.gdx.utils.Timer.Task() {
            @Override public void run() {
                game.setScreen(new GameOverScreen(game, coinsCollected, score));
            }
        }, 1.2f);
    }

    private void saveScore() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int high = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        if (score > high) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
        }
        // Shift leaderboard
        int[] scores = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_LEADERBOARD + "_" + i, 0);
        }
        // Insert current score in sorted position
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            if (score > scores[i]) {
                // Shift down
                for (int j = Constants.LEADERBOARD_SIZE - 1; j > i; j--) {
                    scores[j] = scores[j - 1];
                }
                scores[i] = score;
                break;
            }
        }
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            prefs.putInteger(Constants.PREF_LEADERBOARD + "_" + i, scores[i]);
        }
        prefs.flush();
    }

    // ── Render ──────────────────────────────────────────────────────────────

    @Override
    public void render(float delta) {
        if (!paused) update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        Texture bgTex   = game.manager.get(BG_GAME, Texture.class);
        Texture obsTex  = game.manager.get(OBS_TEX, Texture.class);
        Texture coinTex = game.manager.get(COIN_TEX, Texture.class);

        game.batch.begin();

        // Background — two copies for seamless scroll
        game.batch.draw(bgTex, -bgOffset1, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.draw(bgTex, Constants.WORLD_WIDTH - bgOffset1, 0,
                Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Obstacles
        for (Rectangle obs : obstacles) {
            game.batch.draw(obsTex, obs.x, obs.y, obs.width, obs.height);
        }

        // Coins
        for (Rectangle coin : coins) {
            game.batch.draw(coinTex, coin.x, coin.y, coin.width, coin.height);
        }

        // Player — flicker when invincible
        boolean drawPlayer = invincTimer <= 0 || (int)(invincTimer * 8) % 2 == 0;
        if (drawPlayer) {
            Texture playerTex;
            if (velY > 100f)       playerTex = game.manager.get(PLAYER_JUMP, Texture.class);
            else if (thrusting)    playerTex = game.manager.get(PLAYER_RUN,  Texture.class);
            else                   playerTex = game.manager.get(PLAYER_IDLE, Texture.class);

            // Tint blue when shield active
            if (shieldActive) game.batch.setColor(0.5f, 0.8f, 1f, 1f);
            game.batch.draw(playerTex, Constants.PLAYER_START_X, playerY, PW, PH);
            game.batch.setColor(1f, 1f, 1f, 1f);
        }

        game.batch.end();

        // HUD — always runs even when paused so buttons remain responsive
        stage.act(delta);
        stage.draw();
    }

    @Override public void show() {
        paused = false;
        Gdx.input.setInputProcessor(stage);
    }

    @Override public void resize(int w, int h) { stage.getViewport().update(w, h, true); }
    @Override public void pause()  { paused = true; }
    @Override public void resume() { paused = false; }
    @Override public void hide()   {}

    @Override
    public void dispose() {
        stage.dispose();
    }
}
