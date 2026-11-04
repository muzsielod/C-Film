package org.cfilm.camera;

final class FilmShelfState {
    private int selectedIndex;
    private boolean rollLoaded;
    private int rollLookIndex = -1;

    int getSelectedIndex() {
        return selectedIndex;
    }

    FilmLook getSelectedLook() {
        return FilmCatalog.LOOKS[selectedIndex];
    }

    boolean isRollLoaded() {
        return rollLoaded;
    }

    FilmLook getRollLook() {
        return rollLoaded ? FilmCatalog.LOOKS[rollLookIndex] : null;
    }

    void moveSelection(int offset) {
        selectedIndex = (selectedIndex + offset + FilmCatalog.LOOKS.length) % FilmCatalog.LOOKS.length;
    }

    void toggleRoll() {
        rollLoaded = !rollLoaded;
        rollLookIndex = rollLoaded ? selectedIndex : -1;
    }
}
