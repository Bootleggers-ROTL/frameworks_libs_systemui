package com.android.systemui.monet;

import com.google.ux.material.libmonet.dynamiccolor.ColorSpec.SpecVersion;
import com.google.ux.material.libmonet.dynamiccolor.DynamicScheme;
import com.google.ux.material.libmonet.dynamiccolor.DynamicScheme.Platform;
import com.google.ux.material.libmonet.dynamiccolor.Variant;
import com.google.ux.material.libmonet.hct.Hct;
import com.google.ux.material.libmonet.palettes.TonalPalette;
import com.google.ux.material.libmonet.scheme.SchemeVibrant;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SchemePureColor extends DynamicScheme {
    private final PureColorPaletteSpec mPureColorSpec;
    private final Map<String, TonalPalette> mPinnedPalettes;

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
                /*neutral*/ neutralFrom(spec),
                /*neutralVariant*/ neutralFrom(spec),
                Optional.of(vibrant.errorPalette));
        mPureColorSpec = spec;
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

    private static TonalPalette neutralFrom(PureColorPaletteSpec spec) {
        Hct seed = Hct.fromInt(spec.pureColorNeutralSeedArgb);
        return TonalPalette.fromHueAndChroma(seed.getHue(), spec.pureColorNeutralChroma);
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

    public double anchorToneFor(String role) {
        return switch (role) {
            case "primary" -> isColorPureHere()
                    ? mPureColorSpec.pureColorAccentAnchorTone
                    : pureColorAccentDerivedHere() ? pureColorAccentTone()
                    : (isDark ? 80.0 : 40.0);
            case "secondary" -> pureColorAccentDerivedHere()
                    ? pureColorAccentTone()
                    : mPureColorSpec.pureColorAccentAnchorTone;
            case "onPrimary" -> 10.0;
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
