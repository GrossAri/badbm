package edu.touro.mco152.bm;

import edu.touro.mco152.bm.*;
import edu.touro.mco152.bm.dip.ProgressReporter;
import edu.touro.mco152.bm.persist.DiskRun;
import edu.touro.mco152.bm.persist.EM;
import edu.touro.mco152.bm.ui.Gui;

import jakarta.persistence.EntityManager;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import static edu.touro.mco152.bm.App.*;
import static edu.touro.mco152.bm.DiskMark.MarkType.WRITE;

/**
 * Command that performs a write benchmark using constructor-supplied run parameters.
 * This separates write benchmark execution from DiskWorker.
 */
public class WriteCommand implements BenchmarkCommand {

    private final ProgressReporter reporter;
    private final BenchmarkCallback callback;

    private final int numOfMarks;
    private final int numOfBlocks;
    private final int blockSizeKb;
    private final DiskRun.BlockSequence blockSequence;

    private DiskRun completedRun;

    public WriteCommand(
            ProgressReporter reporter,
            BenchmarkCallback callback,
            int numOfMarks,
            int numOfBlocks,
            int blockSizeKb,
            DiskRun.BlockSequence blockSequence
    ) {
        this.reporter = reporter;
        this.callback = callback;
        this.numOfMarks = numOfMarks;
        this.numOfBlocks = numOfBlocks;
        this.blockSizeKb = blockSizeKb;
        this.blockSequence = blockSequence;
    }

    @Override
    public boolean execute() {

        int blockSize = blockSizeKb * KILOBYTE;

        byte[] blockArr = new byte[blockSize];

        for (int b = 0; b < blockArr.length; b++) {
            if (b % 2 == 0) {
                blockArr[b] = (byte) 0xFF;
            }
        }

        int wUnitsComplete = 0;
        int unitsTotal = numOfBlocks * numOfMarks;

        DiskRun run = new DiskRun(DiskRun.IOMode.WRITE, blockSequence);

        run.setNumMarks(numOfMarks);
        run.setNumBlocks(numOfBlocks);
        run.setBlockSize(blockSizeKb);
        run.setTxSize(App.targetTxSizeKb());
        run.setDiskInfo(Util.getDiskInfo(dataDir));

        reporter.showMessage("disk info: (" + run.getDiskInfo() + ")");

        Gui.chartPanel.getChart().getTitle().setVisible(true);
        Gui.chartPanel.getChart().getTitle().setText(run.getDiskInfo());

        int startFileNum = App.nextMarkNumber;

        if (!App.multiFile) {
            testFile = new File(dataDir.getAbsolutePath() + File.separator + "testdata.jdm");
        }

        for (int m = startFileNum; m < startFileNum + numOfMarks && !callback.isCancelled(); m++) {

            if (App.multiFile) {
                testFile = new File(dataDir.getAbsolutePath()
                        + File.separator + "testdata" + m + ".jdm");
            }

            DiskMark wMark = new DiskMark(WRITE);

            wMark.setMarkNum(m);

            long startTime = System.nanoTime();

            long totalBytesWrittenInMark = 0;

            String mode = "rw";

            if (App.writeSyncEnable) {
                mode = "rwd";
            }

            try {
                try (RandomAccessFile rAccFile = new RandomAccessFile(testFile, mode)) {

                    for (int b = 0; b < numOfBlocks; b++) {

                        if (blockSequence == DiskRun.BlockSequence.RANDOM) {
                            int rLoc = Util.randInt(0, numOfBlocks - 1);
                            rAccFile.seek((long) rLoc * blockSize);
                        } else {
                            rAccFile.seek((long) b * blockSize);
                        }

                        rAccFile.write(blockArr, 0, blockSize);

                        totalBytesWrittenInMark += blockSize;

                        wUnitsComplete++;

                        float percentComplete =
                                (float) wUnitsComplete / (float) unitsTotal * 100f;

                        callback.setProgressPercent((int) percentComplete);

                        reporter.updateProgress((int) percentComplete);
                    }
                }
            } catch (IOException ex) {
                Logger.getLogger(App.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }

            long endTime = System.nanoTime();

            long elapsedTimeNs = endTime - startTime;

            double sec = (double) elapsedTimeNs / (double) 1000000000;

            double mbWritten = (double) totalBytesWrittenInMark / (double) MEGABYTE;

            wMark.setBwMbSec(mbWritten / sec);

            reporter.showMessage(
                    "m:" + m + " write IO is " + wMark.getBwMbSecAsString() + " MB/s"
            );

            App.updateMetrics(wMark);

            callback.publishMark(wMark);

            run.setRunMax(wMark.getCumMax());
            run.setRunMin(wMark.getCumMin());
            run.setRunAvg(wMark.getCumAvg());
            run.setEndTime(new Date());
        }

        EntityManager em = EM.getEntityManager();

        em.getTransaction().begin();
        em.persist(run);
        em.getTransaction().commit();

        Gui.runPanel.addRun(run);
        completedRun = run;
        return true;
    }
    @Override
    public DiskRun getCompletedRun() {
        return completedRun;
    }
}
