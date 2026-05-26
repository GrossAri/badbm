package edu.touro.mco152.bm;

import edu.touro.mco152.bm.DiskMark;

public interface BenchmarkCallback {
    boolean isCancelled();
    void setProgressPercent(int percentComplete);
    void publishMark(DiskMark mark);
}
