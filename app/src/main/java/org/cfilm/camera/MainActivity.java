package org.cfilm.camera;

import android.app.Activity;
import android.hardware.Camera;
import android.os.Bundle;
import android.os.Handler;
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
    private boolean surfaceCallbackAttached;
    private boolean surfaceAvailable;
    private boolean capturePressed;
    private boolean captureInProgress;
    private boolean focusPressed;
    private volatile boolean previewFrameReceived;
    private String previewFailure;
    private final Handler previewHandler = new Handler();
    private final Runnable previewFrameTimeout = new Runnable() {
        @Override
        public void run() {
            if (activityResumed && previewReady && !previewFrameReceived) {
                shelfView.setCameraStatus("Preview started, but no live frames arrived");
                Log.e(TAG, "Camera.startPreview returned, but no preview frames arrived");
            }
        }
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN);

        shelfState = new FilmShelfState();
        shelfView = new FilmShelfView(this, shelfState);

        SurfaceView preview = new SurfaceView(this);
        surfaceHolder = preview.getHolder();
        surfaceHolder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);

        FrameLayout root = new FrameLayout(this);
        root.addView(preview, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(shelfView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        activityResumed = true;
        notifySonyCameraApp();
        setSonyPreviewColorDepth();
        shelfView.setCameraStatus("Opening Sony camera");
        try {
            cameraController = SonyCameraController.open();
            shelfView.setCameraStatus("Camera opened; waiting for preview surface");
        } catch (SonyCameraController.CameraAccessException e) {
            previewFailure = "Camera unavailable: " + e.getMessage();
            shelfView.setCameraStatus(previewFailure);
            Log.e(TAG, "Unable to initialize Sony camera", e);
            return;
        }
        surfaceHolder.addCallback(this);
        surfaceCallbackAttached = true;
    }

    @Override
    protected void onPause() {
        if (focusPressed && cameraController != null) {
            try {
                cameraController.endFocus();
            } catch (RuntimeException e) {
                Log.e(TAG, "Unable to cancel Sony autofocus while pausing", e);
            }
        }
        activityResumed = false;
        capturePressed = false;
        captureInProgress = false;
        focusPressed = false;
        previewReady = false;
        surfaceAvailable = false;
        previewFrameReceived = false;
        previewHandler.removeCallbacks(previewFrameTimeout);
        previewFailure = null;
        setSonyPreviewColorDepth();
        if (surfaceCallbackAttached) {
            surfaceHolder.removeCallback(this);
            surfaceCallbackAttached = false;
        }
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
                shelfView.setLastInput(shelfState.isRollLoaded()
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
        surfaceAvailable = true;
        shelfView.setCameraStatus("Preview surface created; connecting camera");
        openCameraAndStartPreview(holder);
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        surfaceAvailable = true;
        if (!previewReady) {
            shelfView.setCameraStatus("Preview surface changed: " + width + "x" + height);
        }
        openCameraAndStartPreview(holder);
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        surfaceAvailable = false;
        previewReady = false;
        previewFrameReceived = false;
        previewHandler.removeCallbacks(previewFrameTimeout);
        shelfView.setCameraStatus("Preview surface destroyed");
        if (cameraController != null) {
            try {
                cameraController.setPreviewFrameCallback(null);
                cameraController.stopPreview();
            } catch (RuntimeException e) {
                Log.e(TAG, "Unable to stop Sony camera preview", e);
            }
        }
    }

    private void openCameraAndStartPreview(SurfaceHolder holder) {
        if (!activityResumed) {
            return;
        }
        if (!surfaceAvailable) {
            shelfView.setCameraStatus("Waiting for preview surface-created callback");
            return;
        }
        if (holder == null) {
            shelfView.setCameraStatus("Preview surface callback returned no surface");
            return;
        }
        android.graphics.Rect surfaceFrame = holder.getSurfaceFrame();
        if (surfaceFrame.width() <= 1 || surfaceFrame.height() <= 1) {
            shelfView.setCameraStatus("Preview surface is too small; waiting for layout");
            return;
        }
        shelfView.setCameraStatus("Preview surface ready: "
            + surfaceFrame.width() + "x" + surfaceFrame.height());
        if (cameraController == null) {
            previewFailure = "Camera is not open";
            shelfView.setCameraStatus(previewFailure);
            return;
        }
        if (previewReady) {
            return;
        }
        try {
            previewFrameReceived = false;
            cameraController.startPreview(holder, new Camera.PreviewCallback() {
                @Override
                public void onPreviewFrame(byte[] data, Camera camera) {
                    if (previewFrameReceived) {
                        return;
                    }
                    previewFrameReceived = true;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            previewHandler.removeCallbacks(previewFrameTimeout);
                            if (activityResumed) {
                                shelfView.setCameraStatus(
                                    "Live camera frames received; load a roll to take photos");
                            }
                        }
                    });
                }
            });
            previewReady = true;
            previewFailure = null;
            shelfView.setCameraStatus("Preview started; waiting for live camera frames");
            previewHandler.postDelayed(previewFrameTimeout, 5000L);
        } catch (IOException e) {
            previewFailure = "Camera preview failed: " + e.getMessage();
            shelfView.setCameraStatus(previewFailure);
            Log.e(TAG, "Unable to connect Sony camera preview surface", e);
        } catch (RuntimeException e) {
            previewFailure = "Camera preview failed: " + e.getMessage();
            shelfView.setCameraStatus(previewFailure);
            Log.e(TAG, "Unable to start Sony camera preview", e);
        }
    }

    private void notifySonyCameraApp() {
        android.content.Intent intent =
            new android.content.Intent("com.android.server.DAConnectionManagerService.AppInfoReceive");
        intent.putExtra("package_name", getComponentName().getPackageName());
        intent.putExtra("class_name", getComponentName().getClassName());
        sendBroadcast(intent);
    }

    private void setSonyPreviewColorDepth() {
        try {
            Class<?> framebufferType = Class.forName(
                "com.sony.scalar.sysutil.didep.Gpelibrary$GS_FRAMEBUFFER_TYPE");
            Object rgba4444 = framebufferType.getField("RGBA4444").get(null);
            Class<?> gpeLibrary = Class.forName("com.sony.scalar.sysutil.didep.Gpelibrary");
            gpeLibrary.getMethod("changeFrameBufferPixel", framebufferType)
                .invoke(null, rgba4444);
        } catch (ClassNotFoundException e) {
            Log.w(TAG, "Sony display API is unavailable", e);
        } catch (NoSuchFieldException e) {
            Log.e(TAG, "Sony RGBA4444 display mode is unavailable", e);
        } catch (NoSuchMethodException e) {
            Log.e(TAG, "Sony framebuffer color-depth API is unavailable", e);
        } catch (IllegalAccessException e) {
            Log.e(TAG, "Cannot access Sony framebuffer color-depth API", e);
        } catch (java.lang.reflect.InvocationTargetException e) {
            Log.e(TAG, "Unable to set Sony framebuffer color depth", e.getCause());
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
        if (capturePressed || captureInProgress) {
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
            capturePressed = true;
            captureInProgress = true;
            shelfView.setLastInput("S2 capture requested; waiting for JPEG");
            cameraController.capture(new SonyCameraController.CaptureListener() {
                @Override
                public void onPictureTaken(final byte[] data) {
                    if (data == null || data.length == 0) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                captureInProgress = false;
                                shelfView.setLastInput("Camera returned no JPEG; photo not saved");
                            }
                        });
                        return;
                    }
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            shelfView.setLastInput("JPEG received; saving to camera storage");
                        }
                    });
                    CameraPhotoStore.saveJpeg(MainActivity.this, data,
                        new CameraPhotoStore.Callback() {
                            @Override
                            public void onSaved(final java.io.File file) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        captureInProgress = false;
                                        shelfView.setLastInput("Photo saved: " + file.getName());
                                    }
                                });
                            }

                            @Override
                            public void onFailed(final java.io.IOException error) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        captureInProgress = false;
                                        shelfView.setLastInput("Photo save failed: "
                                            + error.getMessage());
                                    }
                                });
                            }
                        });
                }

                @Override
                public void onPreviewRestarted() {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            previewReady = true;
                            shelfView.setCameraStatus("Preview resumed after capture");
                        }
                    });
                }

                @Override
                public void onPreviewRestartFailed(final RuntimeException error) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            previewReady = false;
                            shelfView.setCameraStatus("Preview restart failed: "
                                + error.getMessage());
                        }
                    });
                    Log.e(TAG, "Unable to restart Sony camera preview after capture", error);
                }
            });
        } catch (RuntimeException e) {
            capturePressed = false;
            captureInProgress = false;
            shelfView.setLastInput("Capture failed: " + e.getMessage());
            Log.e(TAG, "Sony photo capture failed", e);
        }
    }

    private void endCapture() {
        capturePressed = false;
        shelfView.setLastInput("Shutter released; waiting for photo save");
    }
}
