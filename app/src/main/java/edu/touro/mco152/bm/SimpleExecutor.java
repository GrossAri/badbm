package edu.touro.mco152.bm;

import java.util.ArrayList;
import java.util.List;

/**
 * Simple serial executor that runs benchmark commands one at a time
 * in the order they were added.
 */
public class SimpleExecutor {
    private final List<BenchmarkCommand> commands = new ArrayList<>();

    public void addCommand(BenchmarkCommand command) {
        commands.add(command);
    }

    public boolean executeAll() {
        for (BenchmarkCommand command : commands) {
            if (!command.execute()) {
                return false;
            }
        }
        return true;
    }
}
