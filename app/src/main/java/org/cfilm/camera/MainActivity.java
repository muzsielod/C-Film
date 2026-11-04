package org.cfilm.camera;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowManager;
import android.widget.FrameLayout;

import java.io.IOException;

public final class MainActivity extends Activity implements SurfaceHolder.Callback {
    private static final String TAG = "C-Film";

    private FilmShelfState shelfState;
    private FilmShelfView shelfView;
    private SurfaceHolder surfaceHolder;
    private SonyCameraController cameraController;
    private boolean previewReady;
    private boolean activityResumed;
    private boolean capturePressed;
    private boolean focusPressed;
    private String previewFailure;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN);

        shelfState = new FilmShelfState();
        shelfView = new FilmShelfView(this, shelfState);

        final SurfaceView preview = new SurfaceView(this);
        surfaceHolder = preview.getHolder();
        surfaceHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
        surfaceHolder.addCallback(this);
        preview.setZOrderMediaOverlay(true);

        FrameLayout root = new FrameLayout(this) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                int width = MeasureSpec.getSize(widthMeasureSpec);
                int height = MeasureSpec.getSize(heightMeasureSpec);
                float scale = Math.min(width / 640.0f, height / 480.0f);
                int previewWidth = Math.round(198.0f * scale);
                int previewHeight = Math.round(104.0f * scale);
                shelfView.measure(
                    MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
                preview.measure(
                    MeasureSpec.makeMeasureSpec(previewWidth, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(previewHeight, MeasureSpec.EXACTLY));
            }

            @Override
            protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
                int width = right - left;
                int height = bottom - top;
                float scale = Math.min(width / 640.0f, height / 480.0f);
                int offsetX = Math.round((width - 640.0f * scale) / 2.0f);
                int offsetY = Math.round((height - 480.0f * scale) / 2.0f);
                shelfView.layout(0, 0, width, height);
                int previewLeft = offsetX + Math.round(402.0f * scale);
                int previewTop = offsetY + Math.round(120.0f * scale);
                preview.layout(previewLeft, previewTop,
                    previewLeft + preview.getMeasuredWidth(),
                    previewTop + preview.getMeasuredHeight());
            }
        };
        root.addView(shelfView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(preview, new FrameLayout.LayoutParams(1, 1));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        activityResumed = true;
        if (surfaceHolder.getSurface().isValid()) {
            openCameraAndStartPreview(surfaceHolder);
        } else {
            shelfView.setLastInput("Waiting for camera preview surface");
        }
    }

    @Override
    protected void onPause() {
        if (capturePressed && cameraController != null) {
            try {
                cameraController.cancelCapture();
            } catch (SonyCameraController.CameraAccessException e) {
                Log.e(TAG, "Unable to cancel Sony shutter while pausing", e);
            }
        }
        if (focusPressed && cameraController != null) {
            try {
                cameraController.endFocus();
            } catch (RuntimeException e) {
                Log.e(TAG, "Unable to cancel Sony autofocus while pausing", e);
            }
        }
        activityResumed = false;
        capturePressed = false;
        focusPressed = false;
        previewReady = false;
        previewFailure = null;
        if (cameraController != null) {
            cameraController.close();
            cameraController = null;
        }
        super.onPause();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (event.getRepeatCount() > 0) {
            return true;
        }

        int scanCode = event.getScanCode();
        if (is(scanCode, keyCode, SonyKeys.UP, KeyEvent.KEYCODE_DPAD_UP)) {
            shelfState.moveSelection(-1);
            shelfView.stateChanged("UP - selected " + shelfState.getSelectedLook().name);
        } else if (is(scanCode, keyCode, SonyKeys.DOWN, KeyEvent.KEYCODE_DPAD_DOWN)) {
            shelfState.moveSelection(1);
            shelfView.stateChanged("DOWN - selected " + shelfState.getSelectedLook().name);
        } else if (is(scanCode, keyCode, SonyKeys.ENTER, KeyEvent.KEYCODE_DPAD_CENTER)
            || keyCode == KeyEvent.KEYCODE_ENTER) {
            if (capturePressed) {
                shelfView.setLastInput("Release the shutter before changing the roll");
            } else {
                shelfState.toggleRoll();
                shelfView.stateChanged(shelfState.isRollLoaded()
                    ? "Roll loaded: " + shelfState.getSelectedLook().name
                    : "Roll unloaded");
            }
        } else if (scanCode == SonyKeys.HALF_SHUTTER_FIRST_STAGE) {
            startFocus();
        } else if (scanCode == SonyKeys.HALF_SHUTTER_SECOND_STAGE) {
            shelfView.setLastInput("S1_2 (517): second half-press stage; full shutter is S2 (518)");
        } else if (scanCode == SonyKeys.SHUTTER || keyCode == KeyEvent.KEYCODE_CAMERA) {
            beginCapture();
        } else {
            shelfView.setLastInput("Key input: code " + keyCode + ", scan " + scanCode);
        }

        return true;
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        int scanCode = event.getScanCode();
        if (scanCode == SonyKeys.HALF_SHUTTER_FIRST_STAGE && focusPressed) {
            endFocus();
        } else if ((scanCode == SonyKeys.SHUTTER || keyCode == KeyEvent.KEYCODE_CAMERA)
            && capturePressed) {
            endCapture();
        }

        if (scanCode == SonyKeys.DELETE
            || keyCode == KeyEvent.KEYCODE_BACK) {
            finish();
            return true;
        }
        return true;
    }

    private boolean is(int scanCode, int keyCode, int sonyScanCode, int androidKeyCode) {
        return scanCode == sonyScanCode || keyCode == androidKeyCode;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        openCameraAndStartPreview(holder);
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        openCameraAndStartPreview(holder);
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        previewReady = false;
        if (cameraController != null) {
            try {
                cameraController.stopPreview();
            } catch (RuntimeException e) {
                Log.e(TAG, "Unable to stop Sony camera preview", e);
            }
        }
    }

    private void openCameraAndStartPreview(SurfaceHolder holder) {
        if (!activityResumed || holder == null || !holder.getSurface().isValid()) {
            return;
        }
        if (cameraController == null) {
            try {
                cameraController = SonyCameraController.open();
                previewFailure = null;
                shelfView.setLastInput("Camera opened; starting preview");
            } catch (SonyCameraController.CameraAccessException e) {
                previewFailure = "Camera unavailable: " + e.getMessage();
                shelfView.setLastInput(previewFailure);
                Log.e(TAG, "Unable to initialize Sony camera", e);
                return;
            }
        }
        if (previewReady) {
            return;
        }
        try {
            cameraController.startPreview(holder);
            previewReady = true;
            previewFailure = null;
            shelfView.setLastInput("Camera preview ready; load a roll to take photos");
        } catch (IOException e) {
            previewFailure = "Camera preview failed: " + e.getMessage();
            shelfView.setLastInput(previewFailure);
            Log.e(TAG, "Unable to connect Sony camera preview surface", e);
        } catch (RuntimeException e) {
            previewFailure = "Camera preview failed: " + e.getMessage();
            shelfView.setLastInput(previewFailure);
            Log.e(TAG, "Unable to start Sony camera preview", e);
        }
    }

    private void startFocus() {
        if (!previewReady) {
            openCameraAndStartPreview(surfaceHolder);
        }
        if (cameraController == null || !previewReady) {
            shelfView.setLastInput(previewFailure == null
                ? "S1_1 detected; waiting for camera preview"
                : previewFailure);
            return;
        }
        try {
            cameraController.beginFocus();
            focusPressed = true;
            shelfView.setLastInput("S1_1 half-press: autofocus requested");
        } catch (RuntimeException e) {
            shelfView.setLastInput("Autofocus failed: " + e.getMessage());
            Log.e(TAG, "Sony autofocus failed", e);
        }
    }

    private void endFocus() {
        focusPressed = false;
        if (cameraController == null) {
            return;
        }
        try {
            cameraController.endFocus();
        } catch (RuntimeException e) {
            shelfView.setLastInput("Autofocus release failed: " + e.getMessage());
            Log.e(TAG, "Unable to release Sony autofocus", e);
        }
    }

    private void beginCapture() {
        if (capturePressed) {
            return;
        }
        if (!shelfState.isRollLoaded()) {
            shelfView.setLastInput("S2 detected; load a film roll before taking a photo");
            return;
        }
        if (!previewReady) {
            openCameraAndStartPreview(surfaceHolder);
        }
        if (cameraController == null || !previewReady) {
            shelfView.setLastInput(previewFailure == null
                ? "S2 detected; waiting for camera preview"
                : previewFailure);
            return;
        }
        try {
            cameraController.capture();
            capturePressed = true;
            shelfView.setLastInput("S2 capture requested; check camera playback for the photo");
        } catch (RuntimeException e) {
            shelfView.setLastInput("Capture failed: " + e.getMessage());
            Log.e(TAG, "Sony photo capture failed", e);
        }
    }

    private void endCapture() {
        capturePressed = false;
        if (cameraController == null) {
            return;
        }
        try {
            cameraController.cancelCapture();
            shelfView.setLastInput("Capture released; check camera playback for the photo");
        } catch (SonyCameraController.CameraAccessException e) {
            shelfView.setLastInput("Capture release failed: " + e.getMessage());
            Log.e(TAG, "Unable to release Sony shutter", e);
        }
    }
}
