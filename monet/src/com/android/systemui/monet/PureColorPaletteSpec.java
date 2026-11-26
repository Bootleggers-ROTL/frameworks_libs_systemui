package com.android.systemui.monet;

import android.annotation.ColorInt;

import com.google.ux.material.libmonet.hct.Hct;

/* About PURE_COLOR: A monet palette that allow us to set a color
   on our system without being WCAG-Friendly at the expense of having a
   more realistic color palette */
public final class PureColorPaletteSpec {
    @ColorInt public final int pureColorAccentSeedArgb;
    @ColorInt public final int pureColorAccentAnchorArgb;
    @ColorInt public final int pureColorTertiarySeedArgb;
    @ColorInt public final int pureColorNeutralSeedArgb;
    @ColorInt public final int pureColorNeutralAnchorArgb;
    public final double pureColorAccentAnchorTone;
    public final double pureColorTertiaryAnchorTone;
    public final double pureColorNeutralAnchorTone;
    public final double pureColorTertiaryHueDelta;
    public final double pureColorTertiaryChromaFactor;
    public final double pureColorNeutralChroma;
    /** default value for pure_color_accent_affinity */
    public String pureColorPurityValue = "INHERIT";
    /** default value for pure_color_tertiary_affinity */
    public String pureColorTertiaryPurityValue = "INHERIT";
    /** Tonal Accent to use by default, fallback goes on vibrant. */
    public TonalAccentSpec tonalAccent = TonalAccentSpec.NONE;

    public static final class TonalAccentSpec {
        public static final TonalAccentSpec NONE = new TonalAccentSpec(0, 0, 0.0, 0.0);
        @ColorInt public final int lightArgb;
        @ColorInt public final int darkArgb;
        public final double lightTone;
        public final double darkTone;

        public TonalAccentSpec(@ColorInt int lightArgb, @ColorInt int darkArgb,
                double lightTone, double darkTone) {
            this.lightArgb = lightArgb;
            this.darkArgb = darkArgb;
            this.lightTone = lightTone;
            this.darkTone = darkTone;
        }
    }

    public PureColorPaletteSpec(
            @ColorInt int pureColorAccentSeedArgb,
            @ColorInt int pureColorAccentAnchorArgb,
            @ColorInt int pureColorTertiarySeedArgb,
            @ColorInt int pureColorNeutralSeedArgb,
            double pureColorAccentAnchorTone,
            double pureColorTertiaryAnchorTone,
            double pureColorTertiaryHueDelta,
            double pureColorTertiaryChromaFactor,
            double pureColorNeutralChroma,
            @ColorInt int pureColorNeutralAnchorArgb,
            double pureColorNeutralAnchorTone) {
        this.pureColorAccentSeedArgb = pureColorAccentSeedArgb;
        this.pureColorAccentAnchorArgb = pureColorAccentAnchorArgb;
        this.pureColorTertiarySeedArgb = pureColorTertiarySeedArgb;
        this.pureColorNeutralSeedArgb = pureColorNeutralSeedArgb;
        this.pureColorAccentAnchorTone = pureColorAccentAnchorTone;
        this.pureColorTertiaryAnchorTone = pureColorTertiaryAnchorTone;
        this.pureColorTertiaryHueDelta = pureColorTertiaryHueDelta;
        this.pureColorTertiaryChromaFactor = pureColorTertiaryChromaFactor;
        this.pureColorNeutralChroma = pureColorNeutralChroma;
        this.pureColorNeutralAnchorArgb = pureColorNeutralAnchorArgb;
        this.pureColorNeutralAnchorTone = pureColorNeutralAnchorTone;
    }

    /* to use in external apps */
    public static PureColorPaletteSpec fromSeed(int seed) {
        double tone = Hct.fromInt(seed).getTone();
        return new  PureColorPaletteSpec(seed, seed, seed, seed, tone, tone, 60.0, 0.65,
                0.0, 0, 0.0);
    }

    /* this is to set the color palette for the neutral seeds */
    public PureColorPaletteSpec withNeutralSeed(
            int newNeutralSeed, double neutralChroma, int neutralAnchorArgb) {
        PureColorPaletteSpec copy = new PureColorPaletteSpec(
                pureColorAccentSeedArgb, pureColorAccentAnchorArgb,
                pureColorTertiarySeedArgb, newNeutralSeed, pureColorAccentAnchorTone,
                pureColorTertiaryAnchorTone, pureColorTertiaryHueDelta,
                pureColorTertiaryChromaFactor, neutralChroma,
                neutralAnchorArgb,
                neutralAnchorArgb != 0 ? Hct.fromInt(neutralAnchorArgb).getTone() : 0.0);
                copy.pureColorPurityValue = pureColorPurityValue;
                copy.pureColorTertiaryPurityValue = pureColorTertiaryPurityValue;
                copy.tonalAccent = tonalAccent;
                return copy;
    }
}