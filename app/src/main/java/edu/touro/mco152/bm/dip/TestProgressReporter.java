package edu.touro.mco152.bm.dip;

/**
 * Non-Swing ProgressReporter implementation for tests and command clients.
 * It records the latest progress value and message.
 */
public class TestProgressReporter implements ProgressReporter {

    private int progress;
    private String lastMessage;

    @Override
    public void updateProgress(int percent) {
        this.progress = percent;
    }

    @Override
    public void showMessage(String message) {
        this.lastMessage = message;
    }

    public int getProgress() {
        return progress;
    }

    public String getLastMessage() {
        return lastMessage;
    }
}
