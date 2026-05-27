package edu.touro.mco152.bm.dip;

/**
 * UI abstraction used by benchmark code to report progress and messages
 * without depending directly on Swing components.
 */
public interface ProgressReporter {
    void updateProgress(int percent);
    void showMessage(String message);
}
