package com.asocity.skypirate000889;

import com.asocity.skypirate000889.screens.MainMenuScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;

public class MainGame extends Game {

    // ── Shared rendering ───────────────────────────────────────────────────
    public SpriteBatch   batch;
    public AssetManager  manager;

    // ── Fonts ──────────────────────────────────────────────────────────────
    public BitmapFont fontTitle;  // Ferrum — big headings
    public BitmapFont fontBody;   // GaliverSans — buttons / labels
    public BitmapFont fontSmall;  // GaliverSans small
    public BitmapFont fontScore;  // GaliverSans score display
    public BitmapFont fontHud;    // GaliverSans tiny HUD numbers

    // ── Audio state ────────────────────────────────────────────────────────
    public boolean musicEnabled     = true;
    public boolean sfxEnabled       = true;
    public boolean vibrationEnabled = true;
    public Music   currentMusic     = null;

    // ── Lifecycle ──────────────────────────────────────────────────────────

    @Override
    public void create() {
        batch   = new SpriteBatch();
        manager = new AssetManager();

        generateFonts();
        loadCoreAssets();
        manager.finishLoading();

        loadAudioPrefs();
        setScreen(new MainMenuScreen(this));
    }

    // ── Font generation ────────────────────────────────────────────────────

    private void generateFonts() {
        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/Ferrum.otf"));
        FreeTypeFontGenerator bodyGen  = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/GaliverSans.ttf"));

        FreeTypeFontParameter p = new FreeTypeFontParameter();
        p.borderColor = new Color(0f, 0f, 0f, 0.85f);

        // Title — large
        p.size        = Constants.FONT_SIZE_TITLE;
        p.borderWidth = 3;
        fontTitle = titleGen.generateFont(p);

        // Score
        p.size        = Constants.FONT_SIZE_SCORE;
        p.borderWidth = 3;
        fontScore = bodyGen.generateFont(p);

        // Body
        p.size        = Constants.FONT_SIZE_BODY;
        p.borderWidth = 2;
        fontBody = bodyGen.generateFont(p);

        // HUD
        p.size        = Constants.FONT_SIZE_HUD;
        p.borderWidth = 2;
        fontHud = bodyGen.generateFont(p);

        // Small
        p.size        = Constants.FONT_SIZE_SMALL;
        p.borderWidth = 1;
        fontSmall = bodyGen.generateFont(p);

        titleGen.dispose();
        bodyGen.dispose();
    }

    // ── Core asset loading ─────────────────────────────────────────────────

    private void loadCoreAssets() {
        // Button sprites
        manager.load("ui/buttons/button_rectangle_depth_gradient.png", Texture.class);
        manager.load("ui/buttons/button_rectangle_depth_flat.png",     Texture.class);
        manager.load("ui/buttons/button_round_depth_gradient.png",     Texture.class);
        manager.load("ui/buttons/button_round_depth_flat.png",         Texture.class);
        manager.load("ui/buttons/star.png",                            Texture.class);
        manager.load("ui/buttons/star_outline.png",                    Texture.class);

        // Music
        manager.load("sounds/music/music_menu.ogg",      Music.class);
        manager.load("sounds/music/music_gameplay.ogg",  Music.class);
        manager.load("sounds/music/music_game_over.ogg", Music.class);

        // SFX
        manager.load("sounds/sfx/sfx_button_click.ogg",   Sound.class);
        manager.load("sounds/sfx/sfx_button_back.ogg",    Sound.class);
        manager.load("sounds/sfx/sfx_toggle.ogg",         Sound.class);
        manager.load("sounds/sfx/sfx_coin.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_jump.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_hit.ogg",            Sound.class);
        manager.load("sounds/sfx/sfx_game_over.ogg",      Sound.class);
        manager.load("sounds/sfx/sfx_level_complete.ogg", Sound.class);
        manager.load("sounds/sfx/sfx_power_up.ogg",       Sound.class);
        manager.load("sounds/sfx/sfx_shoot.ogg",          Sound.class);
    }

    // ── Preferences ────────────────────────────────────────────────────────

    private void loadAudioPrefs() {
        var prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        musicEnabled     = prefs.getBoolean(Constants.PREF_MUSIC,     true);
        sfxEnabled       = prefs.getBoolean(Constants.PREF_SFX,       true);
        vibrationEnabled = prefs.getBoolean(Constants.PREF_VIBRATION, true);
    }

    // ── Music helpers ──────────────────────────────────────────────────────

    /** Start looping music. Does nothing if the same track is already playing. */
    public void playMusic(String path) {
        Music requested = manager.get(path, Music.class);
        if (requested == currentMusic && currentMusic.isPlaying()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = requested;
        currentMusic.setLooping(true);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    /** Play music once (game over jingle — never loops). */
    public void playMusicOnce(String path) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = manager.get(path, Music.class);
        currentMusic.setLooping(false);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    /** Play a one-shot SFX. */
    public void playSound(String path) {
        if (sfxEnabled) manager.get(path, Sound.class).play(1.0f);
    }

    /** Vibrate for millis if permitted. */
    public void vibrate(int millis) {
        if (vibrationEnabled) {
            try { Gdx.input.vibrate(millis); } catch (Exception ignored) {}
        }
    }

    // ── Dispose ────────────────────────────────────────────────────────────

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        manager.dispose();
        fontTitle.dispose();
        fontBody.dispose();
        fontSmall.dispose();
        fontScore.dispose();
        fontHud.dispose();
    }
}
