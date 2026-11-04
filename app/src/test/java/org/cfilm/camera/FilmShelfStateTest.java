package org.cfilm.camera;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FilmShelfStateTest {
    @Test
    public void selectionWrapsAroundShelf() {
        FilmShelfState state = new FilmShelfState();

        state.moveSelection(-1);
        assertEquals("Kodak Tri-X 400", state.getSelectedLook().name);

        state.moveSelection(1);
        assertEquals("Kodak Portra 400", state.getSelectedLook().name);
    }

    @Test
    public void loadedRollKeepsSelectedLookUntilUnloaded() {
        FilmShelfState state = new FilmShelfState();

        assertFalse(state.isRollLoaded());
        assertEquals(null, state.getRollLook());
        state.toggleRoll();
        assertTrue(state.isRollLoaded());
        assertEquals("Kodak Portra 400", state.getRollLook().name);

        state.moveSelection(1);
        assertEquals("Ilford HP5 Plus 400", state.getSelectedLook().name);
        assertEquals("Kodak Portra 400", state.getRollLook().name);

        state.toggleRoll();
        assertFalse(state.isRollLoaded());
        assertEquals(null, state.getRollLook());
    }

    @Test
    public void catalogHasRgbParametersForEveryDemoLook() {
        for (FilmLook look : FilmCatalog.LOOKS) {
            assertEquals(3, look.contrast.length);
            assertEquals(3, look.pivot.length);
            assertEquals(3, look.blackPoint.length);
            assertEquals(3, look.whitePoint.length);
        }
        assertEquals(3, FilmCatalog.LOOKS[0].hueAdjustments.length);
        assertEquals(3, FilmCatalog.LOOKS[1].monochromeMix.length);
    }
}
