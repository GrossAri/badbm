package edu.touro.mco152.bm.observer;

import edu.touro.mco152.bm.BenchmarkCommand;
import edu.touro.mco152.bm.SimpleExecutor;
import edu.touro.mco152.bm.persist.DiskRun;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that SimpleExecutor notifies registered benchmark observers.
 */
public class SimpleExecutorObserverTest {

    private static boolean observerWasCalled = false;

    /**
     * Verifies after all tests that the test observer was invoked.
     */
    @AfterAll
    static void observerWasCalled() {
        assertTrue(observerWasCalled, "Expected benchmark observer to be called");
    }

    /**
     * Executes a fake command and confirms that observer notification occurs.
     */
    @Test
    void executorNotifiesObserverAfterCommandCompletes() {
        SimpleExecutor executor = new SimpleExecutor();

        executor.addObserver(run -> observerWasCalled = true);
        executor.addCommand(new FakeBenchmarkCommand());

        assertTrue(executor.executeAll());
    }

    /**
     * Fake benchmark command that returns a completed DiskRun without doing disk I/O.
     */
    private static class FakeBenchmarkCommand implements BenchmarkCommand {

        private DiskRun completedRun;

        /**
         * Creates a fake completed disk run.
         *
         * @return true because this fake command always succeeds
         */
        @Override
        public boolean execute() {
            completedRun = new DiskRun(DiskRun.IOMode.READ, DiskRun.BlockSequence.SEQUENTIAL);
            return true;
        }

        /**
         * Gets the fake completed disk run.
         *
         * @return the fake completed disk run
         */
        @Override
        public DiskRun getCompletedRun() {
            return completedRun;
        }
    }
}
