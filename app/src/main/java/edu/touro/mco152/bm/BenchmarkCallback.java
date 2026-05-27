package edu.touro.mco152.bm;

import edu.touro.mco152.bm.DiskMark;

/**
 * Callback used by benchmark commands to communicate progress and completed marks
 * back to the client without depending directly on SwingWorker.
 */
public interface BenchmarkCallback {
    boolean isCancelled();
    void setProgressPercent(int percentComplete);
    void publishMark(DiskMark mark);
}
