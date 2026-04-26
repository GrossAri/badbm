package edu.touro.mco152.bm.dip;

public interface ProgressReporter {
    void updateProgress(int percent);
    void showMessage(String message);
}
