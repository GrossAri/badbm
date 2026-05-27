package edu.touro.mco152.bm;

import edu.touro.mco152.bm.dip.ProgressReporter;
import edu.touro.mco152.bm.persist.DiskRun;
import edu.touro.mco152.bm.persist.EM;
import edu.touro.mco152.bm.ui.Gui;

import jakarta.persistence.EntityManager;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import static edu.touro.mco152.bm.App.*;
import static edu.touro.mco152.bm.DiskMark.MarkType.READ;

/**
 * Command that performs a read benchmark using constructor-supplied run parameters.
 * This separates read benchmark execution from DiskWorker.
 */
public class ReadCommand implements BenchmarkCommand {

    private final ProgressReporter reporter;
    private final BenchmarkCallback callback;
    private final int numOfMarks;
    private final int numOfBlocks;
    private final int blockSizeKb;
    private final DiskRun.BlockSequence blockSequence;

    private DiskRun completedRun;

    public ReadCommand(ProgressReporter reporter, BenchmarkCallback callback,
                       int numOfMarks, int numOfBlocks, int blockSizeKb,
                       DiskRun.BlockSequence blockSequence) {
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
        int rUnitsComplete = 0;
        int unitsTotal = numOfBlocks * numOfMarks;

        DiskRun run = new DiskRun(DiskRun.IOMode.READ, blockSequence);
        run.setNumMarks(numOfMarks);
        run.setNumBlocks(numOfBlocks);
        run.setBlockSize(blockSizeKb);
        run.setTxSize(App.targetTxSizeKb());
        run.setDiskInfo(Util.getDiskInfo(dataDir));

        reporter.showMessage("disk info: (" + run.getDiskInfo() + ")");
        Gui.chartPanel.getChart().getTitle().setVisible(true);
        Gui.chartPanel.getChart().getTitle().setText(run.getDiskInfo());

        int startFileNum = App.nextMarkNumber;

        for (int m = startFileNum; m < startFileNum + numOfMarks && !callback.isCancelled(); m++) {
            if (App.multiFile) {
                testFile = new File(dataDir.getAbsolutePath()
                        + File.separator + "testdata" + m + ".jdm");
            }

            DiskMark rMark = new DiskMark(READ);
            rMark.setMarkNum(m);

            long startTime = System.nanoTime();
            long totalBytesReadInMark = 0;

            try {
                try (RandomAccessFile rAccFile = new RandomAccessFile(testFile, "r")) {
                    for (int b = 0; b < numOfBlocks; b++) {
                        if (blockSequence == DiskRun.BlockSequence.RANDOM) {
                            int rLoc = Util.randInt(0, numOfBlocks - 1);
                            rAccFile.seek((long) rLoc * blockSize);
                        } else {
                            rAccFile.seek((long) b * blockSize);
                        }

                        rAccFile.readFully(blockArr, 0, blockSize);
                        totalBytesReadInMark += blockSize;
                        rUnitsComplete++;

                        float percentComplete =
                                (float) rUnitsComplete / (float) unitsTotal * 100f;

                        callback.setProgressPercent((int) percentComplete);
                        reporter.updateProgress((int) percentComplete);
                    }
                }
            } catch (FileNotFoundException ex) {
                Logger.getLogger(App.class.getName()).log(Level.SEVERE, null, ex);
                reporter.showMessage("ERROR: May not have done Write Benchmarks, so no data available to read. " + ex.getMessage());
                return false;
            } catch (IOException ex) {
                Logger.getLogger(App.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }

            long endTime = System.nanoTime();
            double sec = (double) (endTime - startTime) / 1000000000;
            double mbRead = (double) totalBytesReadInMark / (double) MEGABYTE;

            rMark.setBwMbSec(mbRead / sec);

            reporter.showMessage("m:" + m + " READ IO is " + rMark.getBwMbSec() + " MB/s");

            App.updateMetrics(rMark);
            callback.publishMark(rMark);

            run.setRunMax(rMark.getCumMax());
            run.setRunMin(rMark.getCumMin());
            run.setRunAvg(rMark.getCumAvg());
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
