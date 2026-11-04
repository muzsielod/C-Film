package org.cfilm.camera;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;

public final class MainActivity extends Activity {
    private FilmShelfState shelfState;
    private FilmShelfView shelfView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN);

        shelfState = new FilmShelfState();
        shelfView = new FilmShelfView(this, shelfState);
        setContentView(shelfView);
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
            shelfState.toggleRoll();
            shelfView.stateChanged(shelfState.isRollLoaded()
                ? "Roll loaded: " + shelfState.getSelectedLook().name
                : "Roll unloaded");
        } else if (scanCode == SonyKeys.HALF_SHUTTER) {
            shelfView.setLastInput("Half-shutter input received; focus is not connected");
        } else if (scanCode == SonyKeys.SHUTTER || keyCode == KeyEvent.KEYCODE_CAMERA) {
            shelfView.setLastInput("Shutter input received; capture is not connected");
        } else {
            shelfView.setLastInput("Key input: code " + keyCode + ", scan " + scanCode);
        }

        return true;
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        if (event.getScanCode() == SonyKeys.DELETE
            || keyCode == KeyEvent.KEYCODE_BACK) {
            finish();
            return true;
        }
        return true;
    }

    private boolean is(int scanCode, int keyCode, int sonyScanCode, int androidKeyCode) {
        return scanCode == sonyScanCode || keyCode == androidKeyCode;
    }
}
