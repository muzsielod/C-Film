package org.cfilm.camera;

final class FilmLook {
    enum Kind {
        NEGATIVE,
        SLIDE,
        MONOCHROME,
        CINE
    }

    static final class HueAdjustment {
        final String fromHue;
        final String toHue;
        final float amount;
        final float saturationScale;

        HueAdjustment(String fromHue, String toHue, float amount, float saturationScale) {
            this.fromHue = fromHue;
            this.toHue = toHue;
            this.amount = amount;
            this.saturationScale = saturationScale;
        }
    }

    final String name;
    final String description;
    final Kind kind;
    final int iso;
    final int balanceKelvin;
    final float exposureEv;
    final float saturation;
    final float[] contrast;
    final float[] pivot;
    final float[] blackPoint;
    final float[] whitePoint;
    final float[] monochromeMix;
    final HueAdjustment[] hueAdjustments;
    final float grain;
    final float grainSizePixels;
    final float softnessPixels;
    final float halation;

    FilmLook(String name, String description, Kind kind, int iso, int balanceKelvin,
             float exposureEv, float saturation, float[] contrast, float[] pivot,
             float[] blackPoint, float[] whitePoint, float[] monochromeMix,
             HueAdjustment[] hueAdjustments, float grain, float grainSizePixels,
             float softnessPixels, float halation) {
        if (name == null || name.length() == 0 || kind == null || iso <= 0
            || balanceKelvin <= 0 || contrast.length != 3 || pivot.length != 3
            || blackPoint.length != 3 || whitePoint.length != 3
            || (monochromeMix != null && monochromeMix.length != 3)) {
            throw new IllegalArgumentException("Invalid film look");
        }

        this.name = name;
        this.description = description;
        this.kind = kind;
        this.iso = iso;
        this.balanceKelvin = balanceKelvin;
        this.exposureEv = exposureEv;
        this.saturation = saturation;
        this.contrast = contrast.clone();
        this.pivot = pivot.clone();
        this.blackPoint = blackPoint.clone();
        this.whitePoint = whitePoint.clone();
        this.monochromeMix = monochromeMix == null ? null : monochromeMix.clone();
        this.hueAdjustments = hueAdjustments == null
            ? new HueAdjustment[0] : hueAdjustments.clone();
        this.grain = grain;
        this.grainSizePixels = grainSizePixels;
        this.softnessPixels = softnessPixels;
        this.halation = halation;
    }
}
