package org.cfilm.camera;

import android.hardware.Camera;
import android.util.Log;
import android.view.SurfaceHolder;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

final class SonyCameraController {
    private static final String TAG = "C-Film";
    private static final String CAMERA_EX_CLASS = "com.sony.scalar.hardware.CameraEx";
    private static final String OPEN_OPTIONS_CLASS =
        "com.sony.scalar.hardware.CameraEx$OpenOptions";

    private final Class<?> cameraExType;
    private final Object cameraEx;
    private final Camera camera;
    private boolean closed;

    private SonyCameraController(Class<?> cameraExType, Object cameraEx, Camera camera) {
        this.cameraExType = cameraExType;
        this.cameraEx = cameraEx;
        this.camera = camera;
    }

    static SonyCameraController open() throws CameraAccessException {
        Class<?> cameraExType;
        Class<?> openOptionsType;
        try {
            cameraExType = Class.forName(CAMERA_EX_CLASS);
            openOptionsType = Class.forName(OPEN_OPTIONS_CLASS);
        } catch (ClassNotFoundException e) {
            throw new CameraAccessException("Sony CameraEx is not available on this camera", e);
        }

        Object cameraEx;
        try {
            Method open = cameraExType.getMethod("open", Integer.TYPE, openOptionsType);
            cameraEx = open.invoke(null, Integer.valueOf(0), null);
        } catch (NoSuchMethodException e) {
            throw new CameraAccessException("Sony CameraEx open API is unavailable", e);
        } catch (IllegalAccessException e) {
            throw new CameraAccessException("Cannot access Sony CameraEx", e);
        } catch (InvocationTargetException e) {
            throw fromInvocation("Sony camera could not be opened", e);
        }

        if (cameraEx == null) {
            throw new CameraAccessException("Sony CameraEx returned no camera");
        }

        Object normalCamera;
        try {
            normalCamera = cameraExType.getMethod("getNormalCamera").invoke(cameraEx);
        } catch (NoSuchMethodException e) {
            releaseAfterOpenFailure(cameraExType, cameraEx);
            throw new CameraAccessException("Sony normal camera API is unavailable", e);
        } catch (IllegalAccessException e) {
            releaseAfterOpenFailure(cameraExType, cameraEx);
            throw new CameraAccessException("Cannot access Sony normal camera", e);
        } catch (InvocationTargetException e) {
            releaseAfterOpenFailure(cameraExType, cameraEx);
            throw fromInvocation("Sony camera preview is unavailable", e);
        }

        if (!(normalCamera instanceof Camera)) {
            releaseAfterOpenFailure(cameraExType, cameraEx);
            throw new CameraAccessException("Sony CameraEx returned an incompatible camera");
        }

        return new SonyCameraController(cameraExType, cameraEx, (Camera) normalCamera);
    }

    void startPreview(SurfaceHolder holder, Camera.PreviewCallback callback) throws IOException {
        camera.setPreviewDisplay(holder);
        camera.setOneShotPreviewCallback(callback);
        camera.startPreview();
    }

    void setPreviewFrameCallback(Camera.PreviewCallback callback) {
        camera.setOneShotPreviewCallback(callback);
    }

    void stopPreview() {
        camera.stopPreview();
    }

    void beginFocus() {
        camera.autoFocus(null);
    }

    String getFocusMode() {
        return camera.getParameters().getFocusMode();
    }

    void endFocus() {
        camera.cancelAutoFocus();
    }

    void startDirectShutter() throws CameraAccessException {
        invokeCameraEx("startDirectShutter", new Class<?>[0], new Object[0],
            "Sony direct shutter could not be started");
    }

    void stopDirectShutter(final DirectShutterListener listener) throws CameraAccessException {
        final Class<?> callbackType;
        try {
            callbackType = Class.forName(
                "com.sony.scalar.hardware.CameraEx$DirectShutterStoppedCallback");
        } catch (ClassNotFoundException e) {
            throw new CameraAccessException(
                "Sony direct shutter stop callback is unavailable", e);
        }

        Object callback = Proxy.newProxyInstance(callbackType.getClassLoader(),
            new Class<?>[] { callbackType }, new InvocationHandler() {
                @Override
                public Object invoke(Object proxy, Method method, Object[] arguments) {
                    if ("onShutterStopped".equals(method.getName())) {
                        listener.onStopped();
                    }
                    return null;
                }
            });
        invokeCameraEx("stopDirectShutter", new Class<?>[] { callbackType },
            new Object[] { callback }, "Sony direct shutter could not be stopped");
    }

    interface DirectShutterListener {
        void onStopped();
    }

    void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            cameraExType.getMethod("release").invoke(cameraEx);
        } catch (NoSuchMethodException e) {
            Log.e(TAG, "Sony CameraEx release API is unavailable", e);
            camera.release();
        } catch (IllegalAccessException e) {
            Log.e(TAG, "Cannot access Sony CameraEx release API", e);
            camera.release();
        } catch (InvocationTargetException e) {
            Log.e(TAG, "Sony CameraEx failed to release the camera", e.getCause());
            camera.release();
        }
    }

    private void invokeCameraEx(String methodName, Class<?>[] parameterTypes, Object[] arguments,
                                String errorMessage) throws CameraAccessException {
        try {
            cameraExType.getMethod(methodName, parameterTypes).invoke(cameraEx, arguments);
        } catch (NoSuchMethodException e) {
            throw new CameraAccessException(errorMessage + ": API is unavailable", e);
        } catch (IllegalAccessException e) {
            throw new CameraAccessException(errorMessage + ": cannot access API", e);
        } catch (InvocationTargetException e) {
            throw fromInvocation(errorMessage, e);
        }
    }

    private static void releaseAfterOpenFailure(Class<?> cameraExType, Object cameraEx) {
        try {
            cameraExType.getMethod("release").invoke(cameraEx);
        } catch (NoSuchMethodException e) {
            Log.e(TAG, "Sony CameraEx release API is unavailable", e);
        } catch (IllegalAccessException e) {
            Log.e(TAG, "Cannot access Sony CameraEx release API", e);
        } catch (InvocationTargetException e) {
            Log.e(TAG, "Sony CameraEx failed to release after open failure", e.getCause());
        }
    }

    private static CameraAccessException fromInvocation(String message,
                                                         InvocationTargetException error) {
        Throwable cause = error.getCause();
        String detail = cause == null ? message : message + ": " + cause.getMessage();
        return new CameraAccessException(detail, cause == null ? error : cause);
    }

    static final class CameraAccessException extends Exception {
        CameraAccessException(String message) {
            super(message);
        }

        CameraAccessException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
