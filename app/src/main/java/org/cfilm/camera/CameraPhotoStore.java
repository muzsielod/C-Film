package org.cfilm.camera;

import android.content.Context;
import android.media.MediaScannerConnection;
import android.os.Environment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

final class CameraPhotoStore {
    interface Callback {
        void onSaved(File file);
        void onFailed(IOException error);
    }

    private CameraPhotoStore() {}

    static void saveJpeg(Context context, final byte[] jpeg, final Callback callback) {
        final Context appContext = context.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                File output = null;
                try {
                    if (jpeg == null || jpeg.length == 0) {
                        throw new IOException("Camera returned an empty JPEG");
                    }
                    if (!Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())) {
                        throw new IOException("Camera storage is not mounted");
                    }

                    File cameraDirectory = new File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                        "Camera");
                    if (!cameraDirectory.isDirectory() && !cameraDirectory.mkdirs()) {
                        throw new IOException("Cannot create " + cameraDirectory.getPath());
                    }

                    long timestamp = System.currentTimeMillis();
                    output = new File(cameraDirectory, "IMG_" + timestamp + ".jpg");
                    while (output.exists()) {
                        output = new File(cameraDirectory, "IMG_" + (++timestamp) + ".jpg");
                    }

                    FileOutputStream stream = null;
                    try {
                        stream = new FileOutputStream(output);
                        stream.write(jpeg);
                        stream.flush();
                    } finally {
                        if (stream != null) {
                            stream.close();
                        }
                    }

                    final File savedFile = output;
                    MediaScannerConnection.scanFile(appContext,
                        new String[] { savedFile.getAbsolutePath() },
                        new String[] { "image/jpeg" }, null);
                    callback.onSaved(savedFile);
                } catch (IOException e) {
                    if (output != null && output.exists()) {
                        output.delete();
                    }
                    callback.onFailed(e);
                }
            }
        }, "C-Film-photo-save").start();
    }
}
