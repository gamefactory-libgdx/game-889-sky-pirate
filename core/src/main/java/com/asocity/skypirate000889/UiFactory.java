package com.asocity.skypirate000889;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

/**
 * Central factory for all UI button styles.
 * Every screen must use these methods — never create raw TextButton without a style from here.
 */
public class UiFactory {

    /** Rectangle button style (normal + pressed). */
    public static TextButton.TextButtonStyle makeRectStyle(AssetManager mgr, BitmapFont font) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font  = font;
        s.up    = new TextureRegionDrawable(new TextureRegion(
                mgr.get("ui/buttons/button_rectangle_depth_gradient.png", Texture.class)));
        s.down  = new TextureRegionDrawable(new TextureRegion(
                mgr.get("ui/buttons/button_rectangle_depth_flat.png", Texture.class)));
        return s;
    }

    /** Round button style (normal + pressed). */
    public static TextButton.TextButtonStyle makeRoundStyle(AssetManager mgr, BitmapFont font) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font  = font;
        s.up    = new TextureRegionDrawable(new TextureRegion(
                mgr.get("ui/buttons/button_round_depth_gradient.png", Texture.class)));
        s.down  = new TextureRegionDrawable(new TextureRegion(
                mgr.get("ui/buttons/button_round_depth_flat.png", Texture.class)));
        return s;
    }

    /** Convenience: create and size a rectangle button in one call. */
    public static TextButton makeButton(String label, TextButton.TextButtonStyle style,
                                        float w, float h) {
        TextButton btn = new TextButton(label, style);
        btn.setSize(w, h);
        return btn;
    }

    /** Convenience: create and size a round button in one call. */
    public static TextButton makeRoundButton(String label, TextButton.TextButtonStyle style,
                                             float w, float h) {
        TextButton btn = new TextButton(label, style);
        btn.setSize(w, h);
        return btn;
    }
}
