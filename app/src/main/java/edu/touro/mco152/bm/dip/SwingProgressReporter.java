package edu.touro.mco152.bm.dip;

import edu.touro.mco152.bm.ui.Gui;
import edu.touro.mco152.bm.App;

/**
 * Swing implementation of ProgressReporter that forwards progress and messages
 * to the BadBM GUI.
 */
public class SwingProgressReporter implements ProgressReporter {

    @Override
    public void updateProgress(int percent) {
        Gui.progressBar.setValue(percent);
    }

    @Override
    public void showMessage(String message) {
        App.msg(message);
    }
}
