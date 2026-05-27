package edu.touro.mco152.bm.observer;

import edu.touro.mco152.bm.persist.DiskRun;

/**
 * Observer that is notified when a benchmark command completes a disk run.
 */
public interface BenchmarkObserver {

    /**
     * Handles a completed benchmark disk run.
     *
     * @param run the completed disk run
     */
    void benchmarkCompleted(DiskRun run);
}
