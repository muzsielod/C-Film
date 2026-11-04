package org.cfilm.camera;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

final class FilmShelfView extends View {
    private static final int BACKGROUND = 0xff171716;
    private static final int PANEL = 0xff242421;
    private static final int TEXT = 0xfff0eee6;
    private static final int MUTED = 0xffaaa69a;
    private static final int ACCENT = 0xffe6b45c;
    private static final int GREEN = 0xff9fbe9a;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final FilmShelfState state;
    private String lastInput = "Waiting for camera keys";

    FilmShelfView(Context context, FilmShelfState state) {
        super(context);
        this.state = state;
        setFocusable(true);
    }

    void setLastInput(String input) {
        lastInput = input;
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
        float scale = Math.min(width / 960.0f, height / 540.0f);
        float left = (width - 960.0f * scale) / 2.0f;
        float top = (height - 540.0f * scale) / 2.0f;

        canvas.save();
        canvas.translate(left, top);
        canvas.scale(scale, scale);

        paint.setColor(BACKGROUND);
        canvas.drawColor(BACKGROUND);

        paint.setColor(ACCENT);
        canvas.drawRect(0, 0, 960, 7, paint);

        drawText(canvas, "C-FILM", 48, 52, 21, ACCENT, true);
        drawText(canvas, "FILM ROLL PROTOTYPE", 48, 83, 13, MUTED, false);
        drawText(canvas, "SONY ILCE-7 TARGET", 912, 58, 14, TEXT, true, Paint.Align.RIGHT);

        drawText(canvas, "FILM SHELF", 48, 135, 18, TEXT, true);
        for (int i = 0; i < FilmCatalog.LOOKS.length; i++) {
            float rowTop = 158 + i * 74;
            boolean selected = i == state.getSelectedIndex();
            FilmLook look = FilmCatalog.LOOKS[i];
            paint.setColor(selected ? 0xff37332b : PANEL);
            canvas.drawRoundRect(new RectF(48, rowTop, 596, rowTop + 62), 7, 7, paint);
            if (selected) {
                paint.setColor(ACCENT);
                canvas.drawRoundRect(new RectF(48, rowTop, 54, rowTop + 62), 3, 3, paint);
            }
            drawText(canvas, look.name, 72, rowTop + 27, 18,
                selected ? ACCENT : TEXT, true);
            drawText(canvas, look.description, 72, rowTop + 49, 12, MUTED, false);
        }

        paint.setColor(PANEL);
        canvas.drawRoundRect(new RectF(626, 158, 912, 378), 8, 8, paint);
        drawText(canvas, "ROLL", 652, 193, 13, MUTED, true);
        drawText(canvas, state.isRollLoaded() ? "LOADED" : "EMPTY",
            652, 230, 25, state.isRollLoaded() ? GREEN : TEXT, true);
        drawText(canvas, state.isRollLoaded() ? state.getRollLook().name : "No look loaded",
            652, 260, 15, TEXT, false);
        if (state.isRollLoaded()) {
            FilmLook look = state.getRollLook();
            drawText(canvas, "ISO " + look.iso + " / WB " + look.balanceKelvin + "K",
                652, 282, 11, MUTED, false);
        }
        drawText(canvas, "Exposure counter: not connected", 652, 311, 12, MUTED, false);
        drawText(canvas, "Film look is not applied to photos yet.", 652, 335, 11, MUTED, false);

        drawText(canvas, "CAMERA INPUT", 48, 423, 12, MUTED, true);
        drawText(canvas, lastInput, 48, 450, 15, TEXT, false);
        drawText(canvas, "UP / DOWN  SELECT LOOK     ENTER  LOAD / UNLOAD",
            48, 492, 12, TEXT, true);
        drawText(canvas, "HALF-SHUTTER / SHUTTER  INPUT TEST ONLY     DELETE  EXIT",
            48, 516, 11, MUTED, false);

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
