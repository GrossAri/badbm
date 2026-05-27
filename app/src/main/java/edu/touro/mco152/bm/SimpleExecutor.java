package edu.touro.mco152.bm;

import edu.touro.mco152.bm.observer.BenchmarkObserver;
import edu.touro.mco152.bm.persist.DiskRun;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple serial executor that runs benchmark commands one at a time
 * in the order they were added.
 */
public class SimpleExecutor {
    private final List<BenchmarkCommand> commands = new ArrayList<>();
    private final List<BenchmarkObserver> observers = new ArrayList<>();

    /**
     * Adds a benchmark command to be executed later.
     *
     * @param command the benchmark command to add
     */
    public void addCommand(BenchmarkCommand command) {
        commands.add(command);
    }

    /**
     * Adds an observer that will be notified after each benchmark command completes.
     *
     * @param observer the observer to add
     */
    public void addObserver(BenchmarkObserver observer) {
        observers.add(observer);
    }

    /**
     * Executes all registered benchmark commands.
     *
     * @return true if all commands complete successfully; false otherwise
     */
    public boolean executeAll() {
        for (BenchmarkCommand command : commands) {
            if (!command.execute()) {
                return false;
            }

            notifyObservers(command.getCompletedRun());
        }
        return true;
    }

    /**
     * Notifies all observers about a completed benchmark run.
     *
     * @param run the completed benchmark run
     */
    private void notifyObservers(DiskRun run) {
        if (run == null) {
            return;
        }

        for (BenchmarkObserver observer : observers) {
            observer.benchmarkCompleted(run);
        }
    }
}