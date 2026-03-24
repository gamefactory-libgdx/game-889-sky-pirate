package com.asocity.skypirate000889;

public class Constants {

    // ── World ──────────────────────────────────────────────────────────────
    public static final float WORLD_WIDTH  = 854f;
    public static final float WORLD_HEIGHT = 480f;

    // ── Physics ────────────────────────────────────────────────────────────
    public static final float GRAVITY           = -900f;
    public static final float THRUST            = 1800f;   // ≥ 2× |GRAVITY|
    public static final float MAX_FALL_SPEED    = -700f;
    public static final float MAX_RISE_SPEED    =  600f;

    // ── Player ─────────────────────────────────────────────────────────────
    public static final float PLAYER_WIDTH      = 64f;
    public static final float PLAYER_HEIGHT     = 64f;
    public static final float PLAYER_START_X    = 120f;
    public static final float PLAYER_START_Y    = WORLD_HEIGHT / 2f;

    // ── Obstacles ──────────────────────────────────────────────────────────
    public static final float SCROLL_SPEED_INITIAL  = 200f;
    public static final float SCROLL_SPEED_MAX      = 500f;
    public static final float SCROLL_ACCEL          = 5f;
    public static final float OBSTACLE_GAP          = 180f;
    public static final float OBSTACLE_WIDTH        = 48f;
    public static final float OBSTACLE_SPAWN_INTERVAL = 2.0f;
    public static final float CANNON_BALL_SPEED     = 300f;

    // ── Collectibles ───────────────────────────────────────────────────────
    public static final float COIN_WIDTH        = 32f;
    public static final float COIN_HEIGHT       = 32f;
    public static final float MAGNET_RADIUS     = 160f;
    public static final int   COIN_SCORE_VALUE  = 10;     // direct score if no shop; kept for ShopScreen coin currency

    // ── Zones ──────────────────────────────────────────────────────────────
    public static final int   ZONE_TRADE_WINDS  = 0;
    public static final int   ZONE_TEMPEST_BELT = 1;
    public static final int   ZONE_SKY_FORTRESS = 2;
    public static final float ZONE_1_DISTANCE   = 2000f;
    public static final float ZONE_2_DISTANCE   = 5000f;

    // ── Battle ─────────────────────────────────────────────────────────────
    public static final int   PLAYER_MAX_HEALTH   = 3;
    public static final float INVINCIBILITY_SECS  = 5f;
    public static final float BATTLE_DURATION     = 30f;   // seconds per battle encounter

    // ── Shop / Upgrades ────────────────────────────────────────────────────
    public static final int   PRICE_SHIELD        = 20;
    public static final int   PRICE_MAGNET        = 30;
    public static final int   PRICE_DOUBLE_SCORE  = 50;
    public static final int   PRICE_SHIP_SKIN_2   = 100;
    public static final int   PRICE_SHIP_SKIN_3   = 150;
    public static final float SHIELD_DURATION     = 5f;
    public static final float MAGNET_DURATION     = 10f;

    // ── Score ──────────────────────────────────────────────────────────────
    public static final int   DISTANCE_SCORE_RATE = 1;  // points per world-unit

    // ── UI ─────────────────────────────────────────────────────────────────
    public static final float BTN_W_MAIN    = 260f;
    public static final float BTN_H_MAIN    = 60f;
    public static final float BTN_W_STD     = 220f;
    public static final float BTN_H_STD     = 52f;
    public static final float BTN_W_SMALL   = 120f;
    public static final float BTN_H_SMALL   = 44f;
    public static final float BTN_W_ROUND   = 60f;
    public static final float BTN_H_ROUND   = 60f;

    // ── Fonts (size) ───────────────────────────────────────────────────────
    public static final int FONT_SIZE_TITLE = 48;
    public static final int FONT_SIZE_BODY  = 28;
    public static final int FONT_SIZE_SMALL = 20;
    public static final int FONT_SIZE_SCORE = 36;
    public static final int FONT_SIZE_HUD   = 22;

    // ── SharedPreferences keys ─────────────────────────────────────────────
    public static final String PREFS_NAME      = "SkyPiratePrefs";
    public static final String PREF_MUSIC      = "musicEnabled";
    public static final String PREF_SFX        = "sfxEnabled";
    public static final String PREF_VIBRATION  = "vibrationEnabled";
    public static final String PREF_HIGH_SCORE = "highScore";
    public static final String PREF_COINS      = "coins";
    public static final String PREF_SKIN       = "selectedSkin";
    public static final String PREF_SHIELD_OWNED    = "shieldOwned";
    public static final String PREF_MAGNET_OWNED    = "magnetOwned";
    public static final String PREF_DOUBLE_OWNED    = "doubleScoreOwned";
    public static final String PREF_LEADERBOARD     = "leaderboard";

    // ── Leaderboard ────────────────────────────────────────────────────────
    public static final int LEADERBOARD_SIZE   = 10;

    // ── Parallax ───────────────────────────────────────────────────────────
    public static final float BG_LAYER1_SPEED  = 0.2f;
    public static final float BG_LAYER2_SPEED  = 0.5f;
    public static final float BG_LAYER3_SPEED  = 1.0f;
}
