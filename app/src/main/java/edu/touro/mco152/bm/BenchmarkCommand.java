package edu.touro.mco152.bm;

/**
 * Command interface for a disk benchmark operation.
 * Implementations encapsulate one benchmark request and can be run by an executor.
 */
public interface BenchmarkCommand {
    boolean execute();
}
