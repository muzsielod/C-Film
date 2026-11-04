package org.cfilm.camera;

/*
 * Film-look values adapted from HNGSeries/M-Film's ml-dev/films/films.py.
 * Changes made in 2026: translated the selected definitions to FilmLook
 * objects and expanded monochrome curves to RGB tuples. See THIRD_PARTY.md.
 */
final class FilmCatalog {
    static final FilmLook[] LOOKS = {
        new FilmLook(
            "Kodak Portra 400",
            "Negative / ISO 400",
            FilmLook.Kind.NEGATIVE,
            400,
            5500,
            0.3f,
            0.85f,
            new float[] {0.165f, 0.17f, 0.158f},
            new float[] {-0.15f, 0.0f, 0.1f},
            new float[] {0.03f, 0.026f, 0.028f},
            new float[] {0.97f, 0.955f, 0.92f},
            null,
            new FilmLook.HueAdjustment[] {
                new FilmLook.HueAdjustment("orange", "red", 0.06f, 1.05f),
                new FilmLook.HueAdjustment("green", "yellow", 0.12f, 0.85f),
                new FilmLook.HueAdjustment("blue", "cyan", 0.08f, 0.85f)
            },
            0.018f,
            1.1f,
            0.7f,
            1.0f
        ),
        new FilmLook(
            "Ilford HP5 Plus 400",
            "Black and white / ISO 400",
            FilmLook.Kind.MONOCHROME,
            400,
            5500,
            0.2f,
            1.0f,
            new float[] {0.175f, 0.175f, 0.175f},
            new float[] {0.0f, 0.0f, 0.0f},
            new float[] {0.03f, 0.03f, 0.03f},
            new float[] {0.96f, 0.96f, 0.96f},
            new float[] {0.30f, 0.60f, 0.10f},
            null,
            0.028f,
            1.3f,
            0.7f,
            0.4f
        ),
        new FilmLook(
            "Kodak Tri-X 400",
            "Black and white / ISO 400",
            FilmLook.Kind.MONOCHROME,
            400,
            5500,
            0.0f,
            1.0f,
            new float[] {0.205f, 0.205f, 0.205f},
            new float[] {0.1f, 0.1f, 0.1f},
            new float[] {0.02f, 0.02f, 0.02f},
            new float[] {0.97f, 0.97f, 0.97f},
            new float[] {0.42f, 0.48f, 0.10f},
            null,
            0.036f,
            1.3f,
            0.6f,
            0.4f
        )
    };

    private FilmCatalog() {}
}
