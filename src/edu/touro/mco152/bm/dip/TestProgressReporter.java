package edu.touro.mco152.bm.dip;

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
