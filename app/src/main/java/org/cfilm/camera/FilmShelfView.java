package org.cfilm.camera;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

final class FilmShelfView extends View {
    private static final float DESIGN_WIDTH = 640.0f;
    private static final float DESIGN_HEIGHT = 480.0f;
    private static final int PANEL = 0xff242421;
    private static final int TEXT = 0xfff0eee6;
    private static final int MUTED = 0xffaaa69a;
    private static final int ACCENT = 0xffe6b45c;
    private static final int GREEN = 0xff9fbe9a;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final FilmShelfState state;
    private String lastInput = "Waiting for camera keys";
    private String cameraStatus = "Waiting for preview surface";
    private boolean exposureTrackingAvailable;

    FilmShelfView(Context context, FilmShelfState state) {
        super(context);
        this.state = state;
        setFocusable(true);
    }

    void setLastInput(String input) {
        lastInput = input;
        invalidate();
    }

    void setCameraStatus(String status) {
        cameraStatus = status;
        invalidate();
    }

    void setExposureTrackingAvailable(boolean available) {
        exposureTrackingAvailable = available;
        invalidate();
    }

    void stateChanged(String input) {
        lastInput = input;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        float scale = Math.min(width / DESIGN_WIDTH, height / DESIGN_HEIGHT);
        float left = (width - DESIGN_WIDTH * scale) / 2.0f;
        float top = (height - DESIGN_HEIGHT * scale) / 2.0f;

        canvas.drawColor(0x70000000);

        canvas.save();
        canvas.translate(left, top);
        canvas.scale(scale, scale);

        paint.setColor(ACCENT);
        canvas.drawRect(0, 0, DESIGN_WIDTH, 5, paint);

        drawText(canvas, "C-FILM", 32, 38, 22, ACCENT, true);
        drawText(canvas, "FILM ROLL PROTOTYPE", 32, 61, 13, MUTED, false);
        drawText(canvas, "SONY ILCE-7", 608, 40, 15, TEXT, true, Paint.Align.RIGHT);

        drawText(canvas, "FILM SHELF", 32, 96, 17, TEXT, true);
        for (int i = 0; i < FilmCatalog.LOOKS.length; i++) {
            float rowTop = 112 + i * 70;
            boolean selected = i == state.getSelectedIndex();
            FilmLook look = FilmCatalog.LOOKS[i];
            paint.setColor(selected ? 0xff37332b : PANEL);
            canvas.drawRoundRect(new RectF(32, rowTop, 376, rowTop + 58), 7, 7, paint);
            if (selected) {
                paint.setColor(ACCENT);
                canvas.drawRoundRect(new RectF(32, rowTop, 38, rowTop + 58), 3, 3, paint);
            }
            drawText(canvas, look.name, 52, rowTop + 25, 17,
                selected ? ACCENT : TEXT, true);
            drawText(canvas, look.description, 52, rowTop + 46, 12, MUTED, false);
        }

        paint.setColor(PANEL);
        canvas.drawRoundRect(new RectF(394, 112, 608, 344), 8, 8, paint);
        paint.setColor(0xff080808);
        canvas.drawRoundRect(new RectF(402, 120, 600, 224), 4, 4, paint);
        drawText(canvas, "ROLL", 412, 246, 13, MUTED, true);
        drawText(canvas, state.isRollLoaded() ? "LOADED" : "EMPTY",
            412, 272, 19, state.isRollLoaded() ? GREEN : TEXT, true);
        drawText(canvas, state.isRollLoaded() ? state.getRollLook().name : "No look loaded",
            412, 292, 11, TEXT, false);
        if (state.isRollLoaded()) {
            FilmLook look = state.getRollLook();
            drawText(canvas, "ISO " + look.iso + " / WB " + look.balanceKelvin + "K",
                412, 312, 11, MUTED, false);
        }
        String frameCount = exposureTrackingAvailable
            ? "FRAMES " + state.getExposureCount()
            : "FRAMES ?";
        drawText(canvas, state.isRollLoaded() ? frameCount : "LOAD ROLL TO ENABLE S2",
            412, 333, 10, MUTED, true);

        drawText(canvas, "CAMERA STATUS", 32, 354, 13, MUTED, true);
        drawText(canvas, cameraStatus, 32, 379, 13, TEXT, false);
        drawText(canvas, "LAST INPUT: " + lastInput, 32, 401, 11, MUTED, false);
        drawText(canvas, "UP / DOWN  SELECT LOOK        ENTER  LOAD / UNLOAD",
            32, 436, 12, TEXT, true);
        drawText(canvas, "S1_1 FOCUS   S2 CAPTURE   DELETE EXIT",
            32, 463, 12, MUTED, false);

        canvas.restore();
    }

    private void drawText(Canvas canvas, String text, float x, float y, float size,
                          int color, boolean bold) {
        drawText(canvas, text, x, y, size, color, bold, Paint.Align.LEFT);
    }

    private void drawText(Canvas canvas, String text, float x, float y, float size,
                          int color, boolean bold, Paint.Align align) {
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTextAlign(align);
        paint.setTypeface(Typeface.create(Typeface.MONOSPACE,
            bold ? Typeface.BOLD : Typeface.NORMAL));
        canvas.drawText(text, x, y, paint);
    }
}
