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
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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
 * BattleScreen — a timed bullet-dodge encounter used when entering Tempest Belt or Sky Fortress.
 * Player moves the ship vertically by tapping top/bottom halves of the screen.
 * Enemy cannon balls come from the right side at random heights.
 * Survive 30 seconds or deplete enemy health to win.
 */
public class BattleScreen implements Screen {

    private static final String BG = "ui/battle_screen.png";

    // ── textures (paths discovered via ls) ─────────────────────────────────
    private static final String PLAYER_TEX  = "sprites/character/Idle.png";
    private static final String BULLET_TEX  = "sprites/character/Shot.png";   // repurposed as cannon ball
    private static final String HURT_TEX    = "sprites/character/Hurt.png";

    // ── physics ─────────────────────────────────────────────────────────────
    private static final float PLAYER_SPEED     = 280f;
    private static final float ENEMY_SPAWN_INTERVAL = 1.2f;
    private static final float BULLET_SPEED     = 340f;
    private static final float PLAYER_W         = Constants.PLAYER_WIDTH;
    private static final float PLAYER_H         = Constants.PLAYER_HEIGHT;
    private static final float BULLET_W         = 24f;
    private static final float BULLET_H         = 16f;

    private final MainGame game;
    private final Stage    stage;

    // ── game objects ────────────────────────────────────────────────────────
    private float   playerX, playerY;
    private float   playerVY;
    private boolean movingUp;

    private final Array<Rectangle> bullets     = new Array<>();
    private final Array<Rectangle> playerShots = new Array<>();

    private int   playerHealth;
    private int   enemyHealth;
    private float invincTimer;

    private float battleTimer;
    private float enemySpawnTimer;
    private float playerShootTimer;

    private boolean battleOver;
    private boolean paused;

    // ── HUD ─────────────────────────────────────────────────────────────────
    private Label healthLabel;
    private Label timerLabel;
    private Label coinLabel;
    private int   coinsEarned;

    public BattleScreen(MainGame game) {
        this.game = game;

        // Load assets
        ensureLoaded(BG);
        ensureLoaded(PLAYER_TEX);
        ensureLoaded(BULLET_TEX);
        ensureLoaded(HURT_TEX);

        game.playMusic("sounds/music/music_gameplay.ogg");

        // Init state
        playerX      = Constants.PLAYER_START_X;
        playerY      = Constants.PLAYER_START_Y - PLAYER_H / 2f;
        playerHealth = Constants.PLAYER_MAX_HEALTH;
        enemyHealth  = 10;
        battleTimer  = Constants.BATTLE_DURATION;
        coinsEarned  = 0;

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

    private void buildHUD() {
        TextButton.TextButtonStyle round = UiFactory.makeRoundStyle(game.manager, game.fontHud);
        Label.LabelStyle hudStyle = new Label.LabelStyle(game.fontHud, Color.WHITE);

        // PAUSE — top-Y=10, x=right@10 → libgdxX=784, libgdxY=410
        TextButton pauseBtn = UiFactory.makeRoundButton("||", round, Constants.BTN_W_ROUND, Constants.BTN_H_ROUND);
        pauseBtn.setPosition(784f, 410f);
        pauseBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                game.playSound("sounds/sfx/sfx_button_click.ogg");
                game.setScreen(new PauseScreen(game, BattleScreen.this));
            }
        });
        stage.addActor(pauseBtn);

        // DOUBLOONS — top-Y=10, x=left@10 → libgdxX=10, libgdxY=426
        Image starImg = new Image(game.manager.get("ui/buttons/star.png", Texture.class));
        starImg.setSize(26f, 26f);
        starImg.setPosition(10f, 430f);
        stage.addActor(starImg);
        coinLabel = new Label("0", hudStyle);
        coinLabel.setPosition(40f, 430f);
        stage.addActor(coinLabel);

        // HEALTH — top-Y=88, x=left@10 → libgdxY=480-88-24=368
        healthLabel = new Label("HP: " + playerHealth + "/" + Constants.PLAYER_MAX_HEALTH, hudStyle);
        healthLabel.setPosition(10f, 368f);
        stage.addActor(healthLabel);

        // Timer (enemy HP bar doubles as countdown)
        timerLabel = new Label("30s", hudStyle);
        timerLabel.setPosition((Constants.WORLD_WIDTH - 60f) / 2f, 455f);
        stage.addActor(timerLabel);

        // Back key listener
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
        if (battleOver) return;

        // Player input — top half → move up, bottom half → move down
        boolean touching = Gdx.input.isTouched();
        if (touching) {
            float worldTouchY = (1f - Gdx.input.getY() / (float) Gdx.graphics.getHeight())
                    * Constants.WORLD_HEIGHT;
            movingUp = worldTouchY > Constants.WORLD_HEIGHT / 2f;
            playerVY = movingUp ? PLAYER_SPEED : -PLAYER_SPEED;
        } else {
            playerVY = 0;
        }

        playerY += playerVY * delta;
        playerY  = MathUtils.clamp(playerY, 0, Constants.WORLD_HEIGHT - PLAYER_H);

        // Invincibility countdown
        if (invincTimer > 0) invincTimer -= delta;

        // Enemy shoots cannon balls
        enemySpawnTimer += delta;
        if (enemySpawnTimer >= ENEMY_SPAWN_INTERVAL) {
            enemySpawnTimer = 0;
            float spawnY = MathUtils.random(40f, Constants.WORLD_HEIGHT - 60f);
            Rectangle ball = new Rectangle(Constants.WORLD_WIDTH, spawnY, BULLET_W, BULLET_H);
            bullets.add(ball);
        }

        // Player auto-shoots every 0.8s
        playerShootTimer += delta;
        if (playerShootTimer >= 0.8f) {
            playerShootTimer = 0;
            Rectangle shot = new Rectangle(playerX + PLAYER_W, playerY + PLAYER_H / 2f - BULLET_H / 2f,
                    BULLET_W, BULLET_H);
            playerShots.add(shot);
            game.playSound("sounds/sfx/sfx_shoot.ogg");
        }

        // Move enemy bullets
        for (int i = bullets.size - 1; i >= 0; i--) {
            Rectangle b = bullets.get(i);
            b.x -= BULLET_SPEED * delta;
            if (b.x + BULLET_W < 0) { bullets.removeIndex(i); continue; }
            // Hit player
            if (invincTimer <= 0) {
                Rectangle playerRect = new Rectangle(playerX, playerY, PLAYER_W, PLAYER_H);
                if (playerRect.overlaps(b)) {
                    bullets.removeIndex(i);
                    playerHealth--;
                    invincTimer = Constants.INVINCIBILITY_SECS;
                    healthLabel.setText("HP: " + playerHealth + "/" + Constants.PLAYER_MAX_HEALTH);
                    game.playSound("sounds/sfx/sfx_hit.ogg");
                    game.vibrate(60);
                    if (playerHealth <= 0) { endBattle(false); return; }
                }
            }
        }

        // Move player shots
        for (int i = playerShots.size - 1; i >= 0; i--) {
            Rectangle s = playerShots.get(i);
            s.x += BULLET_SPEED * delta;
            if (s.x > Constants.WORLD_WIDTH) { playerShots.removeIndex(i); continue; }
            // Damage enemy (simplified — each shot removes 1 HP from a virtual enemy at right side)
            Rectangle enemyRect = new Rectangle(Constants.WORLD_WIDTH - 60f, 0, 60f, Constants.WORLD_HEIGHT);
            if (enemyRect.overlaps(s)) {
                playerShots.removeIndex(i);
                enemyHealth--;
                coinsEarned += 5;
                coinLabel.setText(String.valueOf(coinsEarned));
                game.playSound("sounds/sfx/sfx_coin.ogg");
                if (enemyHealth <= 0) { endBattle(true); return; }
            }
        }

        // Countdown timer
        battleTimer -= delta;
        timerLabel.setText(Math.max(0, (int) battleTimer) + "s");
        if (battleTimer <= 0) {
            endBattle(playerHealth > 0);
        }
    }

    private void endBattle(boolean won) {
        if (battleOver) return;
        battleOver = true;
        if (won) {
            game.playSound("sounds/sfx/sfx_level_complete.ogg");
            game.setScreen(new TreasureScreen(game, coinsEarned));
        } else {
            game.playMusicOnce("sounds/music/music_game_over.ogg");
            game.setScreen(new GameOverScreen(game, coinsEarned, 0));
        }
    }

    // ── Render ──────────────────────────────────────────────────────────────

    @Override
    public void render(float delta) {
        if (!paused) update(delta);

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        Texture playerTex = game.manager.get(
                (invincTimer > 0 && (int)(invincTimer * 6) % 2 == 0) ? HURT_TEX : PLAYER_TEX,
                Texture.class);
        game.batch.draw(playerTex, playerX, playerY, PLAYER_W, PLAYER_H);

        // Draw enemy cannon balls
        Texture bulletTex = game.manager.get(BULLET_TEX, Texture.class);
        for (Rectangle b : bullets) {
            game.batch.draw(bulletTex, b.x, b.y, b.width, b.height);
        }
        // Draw player shots (flip horizontally)
        for (Rectangle s : playerShots) {
            TextureRegion tr = new TextureRegion(bulletTex);
            tr.flip(true, false);
            game.batch.draw(tr, s.x, s.y, s.width, s.height);
        }

        game.batch.end();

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
