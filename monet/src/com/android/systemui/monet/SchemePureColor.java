package com.android.systemui.monet;

import com.google.ux.material.libmonet.dynamiccolor.ColorSpec.SpecVersion;
import com.google.ux.material.libmonet.dynamiccolor.DynamicColor;
import com.google.ux.material.libmonet.dynamiccolor.DynamicScheme;
import com.google.ux.material.libmonet.dynamiccolor.DynamicScheme.Platform;
import com.google.ux.material.libmonet.dynamiccolor.MaterialDynamicColors;
import com.google.ux.material.libmonet.dynamiccolor.Variant;
import com.google.ux.material.libmonet.hct.Hct;
import com.google.ux.material.libmonet.palettes.TonalPalette;
import com.google.ux.material.libmonet.scheme.SchemeVibrant;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SchemePureColor extends DynamicScheme {
    /** Roles used for UI styles to generate the background palettes */
    public static final List<String> UI_STYLE_SURFACE_ROLES = Arrays.asList(
            "surface", "surface_dim", "surface_bright",
            "surface_container_lowest", "surface_container_low",
            "surface_container", "surface_container_high",
            "surface_container_highest", "surface_variant");

    private final MaterialDynamicColors mMaterialColors = new MaterialDynamicColors();
    private final PureColorPaletteSpec mPureColorSpec;
    private final Map<String, TonalPalette> mPinnedPalettes;
    private final TonalPalette mUIStyleSurfacePalette;

    public SchemePureColor(PureColorPaletteSpec spec, boolean isDark, double contrastLevel,
            SpecVersion specVersion, Platform platform) {
        this(spec, isDark, contrastLevel, specVersion, platform,
                new SchemeVibrant(Hct.fromInt(spec.pureColorAccentSeedArgb),
                        isDark, contrastLevel, specVersion, platform));
    }

    private SchemePureColor(PureColorPaletteSpec spec, boolean isDark, double contrastLevel,
            SpecVersion specVersion, Platform platform, SchemeVibrant vibrant) {
        super(
                Hct.fromInt(spec.pureColorAccentSeedArgb),
                Variant.VIBRANT,
                isDark,
                contrastLevel,
                platform,
                specVersion,
                /*primary*/ vibrant.primaryPalette,
                /*secondary*/ vibrant.secondaryPalette,
                /*tertiary*/ vibrant.tertiaryPalette,
                /*neutral*/ neutralFrom(spec, typographyChroma(spec)),
                /*neutralVariant*/ neutralFrom(spec, typographyChroma(spec)),
                Optional.of(vibrant.errorPalette));
        mPureColorSpec = spec;
        mUIStyleSurfacePalette = spec.pureColorNeutralAnchorArgb != 0
                ? TonalPalette.fromHueAndChroma(
                        Hct.fromInt(spec.pureColorNeutralSeedArgb).getHue(),
                        spec.pureColorNeutralChroma)
                : null;
        Map<String, TonalPalette> pinned = new HashMap<>();
        if (isColorPureHere()) {
            pinned.put("primary", TonalPalette.fromInt(spec.pureColorAccentAnchorArgb));
        } else if (pureColorAccentDerivedHere()) {
            pinned.put("primary", TonalPalette.fromInt(pureColorAccentArgb()));
        }
        /* Secondary colors are generated here, WCAG friendly color by default */
        pinned.put("secondary", TonalPalette.fromInt(pureColorSecondaryArgb()));
        if (isTertiaryColorPureHere()) {
            pinned.put("tertiary", TonalPalette.fromInt(spec.pureColorTertiarySeedArgb));
        }
        if (isColorPureHere() || pureColorAccentDerivedHere()) {
            pinned.put("onPrimary", TonalPalette.fromInt(pureColorAccentArgb()));
        }
        if (spec.pureColorNeutralAnchorArgb != 0) {
            pinned.put("background", TonalPalette.fromInt(spec.pureColorNeutralAnchorArgb));
        }
        mPinnedPalettes = pinned;
    }

    /** The color chroma is set to monochrome to avoid issues with some color seeds */
    private static double typographyChroma(PureColorPaletteSpec spec) {
        return spec.pureColorNeutralAnchorArgb != 0 ? 0.0 : spec.pureColorNeutralChroma;
    }

    private static TonalPalette neutralFrom(PureColorPaletteSpec spec, double chroma) {
        Hct seed = Hct.fromInt(spec.pureColorNeutralSeedArgb);
        return TonalPalette.fromHueAndChroma(seed.getHue(), chroma);
    }

    /* Whether we should use the pure color seed or generate one with VIBRANT */
    public boolean isColorPureHere() {
        String p = mPureColorSpec.pureColorPurityValue;
        if (p == null) p = "INHERIT";
        return "BOTH".equals(p)
                || "INHERIT".equals(p)
                || (isDark ? "DARK".equals(p) : "LIGHT".equals(p));
    }

    /* Whether we should use the pure tertiary color seed or generate one with VIBRANT */
    public boolean isTertiaryColorPureHere() {
        String p = mPureColorSpec.pureColorTertiaryPurityValue;
        if (p == null) p = "INHERIT";
        return "BOTH".equals(p)
                || "INHERIT".equals(p)
                || (isDark ? "DARK".equals(p) : "LIGHT".equals(p));
    }
    /* Whether we should use the raw color or use the VIBRANT approach */
    public boolean pureColorAccentDerivedHere() {
        if (isColorPureHere()) return false;
        PureColorPaletteSpec.TonalAccentSpec tonal = mPureColorSpec.tonalAccent;
        return isDark ? tonal.darkArgb != 0 : tonal.lightArgb != 0;
    }

    /* Whether we should do color offsets to the seed */
    public int pureColorAccentArgb() {
        if (isColorPureHere()) return mPureColorSpec.pureColorAccentAnchorArgb;
        PureColorPaletteSpec.TonalAccentSpec tonal = mPureColorSpec.tonalAccent;
        return isDark ? tonal.darkArgb : tonal.lightArgb;
    }

    /* Secondary colors are generated here, WCAG friendly color by default */
    public int pureColorSecondaryArgb() {
        return pureColorAccentDerivedHere() ? pureColorAccentArgb()
                : mPureColorSpec.pureColorAccentAnchorArgb;
    }

    private double pureColorAccentTone() {
        PureColorPaletteSpec.TonalAccentSpec tonal = mPureColorSpec.tonalAccent;
        return isDark ? tonal.darkTone : tonal.lightTone;
    }

    /* Whether we should implement UI Style surfaces */
    public boolean hasUIStyleSurfaces() {
        return mPureColorSpec.pureColorNeutralAnchorArgb != 0;
    }

    /* Sets the palette color according to a role */
    public TonalPalette surfacePaletteFor(String role) {
        if (mUIStyleSurfacePalette != null) {
            return mUIStyleSurfacePalette;
        }
        return "surface_variant".equals(role) ? neutralVariantPalette : neutralPalette;
    }

    /**
     * This is where we generate the palettes for all the surfaces
     * We can modify it's contrast with our custom values.
     */
    public double surfaceToneFor(String role) {
        if (!hasUIStyleSurfaces()) {
            return materialSurface(role).tone.apply(this);
        }
        double base = Hct.fromInt(mPureColorSpec.pureColorNeutralSeedArgb).getTone();
        double step = isDark ? 2.8 + 1.5 * contrastLevel : 2.0 + 1.0 * contrastLevel;
        double tone = switch (role) {
            case "surface" -> base;
            case "surface_dim" -> isDark ? base : base - 5.5 * step;
            case "surface_container_lowest" -> isDark ? base - 0.5 * step : base + step;
            case "surface_container_low" -> isDark ? base : base - step;
            case "surface_container" -> isDark ? base : base - 2.0 * step;
            case "surface_container_high" ->
                    isDark ? base + 2.75 * step : base - 3.0 * step;
            case "surface_container_highest" ->
                    isDark ? base + 3.75 * step : base - 4.0 * step;
            case "surface_bright" -> isDark ? base + 2.75 * step : base;
            case "surface_variant" -> isDark ? base + 3.25 * step : base - 4.0 * step;
            default -> base;
        };
        return Math.max(0.0, Math.min(100.0, tone));
    }

    /* ARGB values for the specific surface palette. */
    public int surfaceArgbFor(String role) {
        return surfacePaletteFor(role).tone((int) Math.round(surfaceToneFor(role)));
    }

    private DynamicColor materialSurface(String role) {
        return switch (role) {
            case "surface" -> mMaterialColors.surface();
            case "surface_dim" -> mMaterialColors.surfaceDim();
            case "surface_bright" -> mMaterialColors.surfaceBright();
            case "surface_container_lowest" -> mMaterialColors.surfaceContainerLowest();
            case "surface_container_low" -> mMaterialColors.surfaceContainerLow();
            case "surface_container" -> mMaterialColors.surfaceContainer();
            case "surface_container_high" -> mMaterialColors.surfaceContainerHigh();
            case "surface_container_highest" -> mMaterialColors.surfaceContainerHighest();
            case "surface_variant" -> mMaterialColors.surfaceVariant();
            default -> mMaterialColors.surface();
        };
    }

    public double anchorToneFor(String role) {
        return switch (role) {
            case "primary" -> isColorPureHere()
                    ? mPureColorSpec.pureColorAccentAnchorTone
                    : pureColorAccentDerivedHere() ? pureColorAccentTone()
                    : (isDark ? 80.0 : 40.0);
            case "secondary" -> pureColorAccentDerivedHere()
                    ? pureColorAccentTone()
                    : mPureColorSpec.pureColorAccentAnchorTone;
            case "onPrimary" -> anchorToneFor("primary") < 60.0 ? 100.0 : 10.0;
            case "tertiary" -> isTertiaryColorPureHere()
                    ? mPureColorSpec.pureColorTertiaryAnchorTone
                    : (isDark ? 80.0 : 40.0);
            case "background" -> mPureColorSpec.pureColorNeutralAnchorArgb != 0
                    ? mPureColorSpec.pureColorNeutralAnchorTone
                    : (isDark ? 4.0 : (platform == Platform.PHONE ? 97.0 : 98.0));
            default -> 50.0;
        };
    }

    public int pureColorAnchorShade(String role) {
        return (int) (1000 - 10 * anchorToneFor(role));
    }

    /* Where we should pin our palette color  */
    public TonalPalette paletteFor(String role) {
        TonalPalette pinned = mPinnedPalettes.get(role);
        if (pinned != null) return pinned;
        return switch (role) {
            case "background" -> neutralPalette;
            case "secondary" -> secondaryPalette;
            case "tertiary" -> tertiaryPalette;
            default -> primaryPalette;
        };
    }

    public boolean hasPinnedNeutralBackground() {
        return mPinnedPalettes.containsKey("background");
    }

    public PureColorPaletteSpec getPureColorSpec() {
        return mPureColorSpec;
    }
}
