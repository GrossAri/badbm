package edu.touro.mco152.bm.observer;

import edu.touro.mco152.bm.externalsys.SlackManager;
import edu.touro.mco152.bm.persist.DiskRun;

/**
 * Observer that checks completed benchmark runs against notification rules.
 */
public class BenchmarkRulesObserver implements BenchmarkObserver {

    private static final double MAX_ALLOWED_OVER_AVERAGE_PERCENT = 1.03;

    private final SlackManager slackManager;

    /**
     * Creates a rules observer that sends benchmark notifications through Slack.
     */
    public BenchmarkRulesObserver() {
        this(new SlackManager("BadBM"));
    }

    /**
     * Creates a rules observer with the supplied Slack manager.
     *
     * @param slackManager the Slack manager used for notifications
     */
    public BenchmarkRulesObserver(SlackManager slackManager) {
        this.slackManager = slackManager;
    }

    /**
     * Checks a completed benchmark run against all benchmark notification rules.
     *
     * @param run the completed disk run
     */
    @Override
    public void benchmarkCompleted(DiskRun run) {
        if (shouldNotifyForReadConsistency(run)) {
            slackManager.postMsg2OurChannel(buildReadConsistencyMessage(run));
        }
    }

    /**
     * Determines whether a read run exceeded the allowed max-over-average threshold.
     *
     * @param run the completed disk run
     * @return true if the read consistency rule is triggered; false otherwise
     */
    private boolean shouldNotifyForReadConsistency(DiskRun run) {
        return run != null
                && run.getIoMode() == DiskRun.IOMode.READ
                && run.getRunAvg() > 0
                && run.getRunMax() > run.getRunAvg() * MAX_ALLOWED_OVER_AVERAGE_PERCENT;
    }

    /**
     * Builds the Slack message for a read consistency warning.
     *
     * @param run the completed disk run
     * @return the Slack message text
     */
    private String buildReadConsistencyMessage(DiskRun run) {
        return String.format(
                ":warning: Read benchmark consistency warning. Max %.2f MB/s exceeded average %.2f MB/s by more than 3%%.",
                run.getRunMax(),
                run.getRunAvg()
        );
    }
}
