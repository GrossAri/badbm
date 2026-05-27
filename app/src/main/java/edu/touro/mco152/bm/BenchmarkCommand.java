package edu.touro.mco152.bm;

import edu.touro.mco152.bm.persist.DiskRun;

/**
 * Represents a benchmark operation that can be executed by a benchmark executor.
 */
public interface BenchmarkCommand {

    /**
     * Executes the benchmark command.
     *
     * @return true if the benchmark completed successfully; false otherwise
     */
    boolean execute();

    /**
     * Gets the completed disk run produced by this command.
     *
     * @return the completed disk run, or null if the command has not completed successfully
     */
    DiskRun getCompletedRun();
}
