package edu.touro.mco152.bm.persist;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class DiskRunTest {

    @Test
    void constructorStoresIoModeAndBlockOrder() {
        DiskRun run = new DiskRun(DiskRun.IOMode.READ, DiskRun.BlockSequence.SEQUENTIAL);

        /**
         * Right-BICEP - Right: verifies constructor stores normal expected enum values.
         */
        assertEquals(DiskRun.IOMode.READ, run.getIoMode());
        assertEquals(DiskRun.BlockSequence.SEQUENTIAL, run.getBlockOrder());
    }

    @Test
    void getMinReturnsDashDashForNegativeOne() {
        DiskRun run = new DiskRun();
        run.setMin(-1);

        /**
         * Right-BICEP - Error condition: -1 is used by this class as a special "no value" case.
         * CORRECT Boundary - Conformance: checks the documented/special sentinel value of -1.
         */
        assertEquals("- -", run.getMin());
    }

    @Test
    void getMaxFormatsNormalNumber() {
        DiskRun run = new DiskRun();
        run.setMax(123.456);

        /**
         * Right-BICEP - Performance characteristic not relevant here; this checks formatting behavior.
         * Right-BICEP - Right: verifies normal display formatting for a valid max value.
         */
        assertEquals("123.46", run.getMax());
    }

    @Test
    void getAvgFormatsZeroCorrectly() {
        DiskRun run = new DiskRun();
        run.SetAvg(0);

        /**
         * CORRECT Boundary - Boundary: zero is the boundary between no throughput and positive throughput.
         */
        assertEquals("0", run.getAvg());
    }

    @Test
    void getDurationUnknownWhenEndTimeIsNull() {
        DiskRun run = new DiskRun();

        /**
         * Right-BICEP - Error condition: null endTime means duration cannot be calculated.
         * CORRECT Boundary - Existence: verifies behavior when the end time does not exist.
         */
        assertEquals("unknown", run.getDuration());
    }

    @Test
    void getDurationReturnsSecondsWhenEndTimeExists() {
        DiskRun run = new DiskRun();
        Date start = new Date();
        run.setEndTime(new Date(start.getTime() + 5000));

        /**
         * Right-BICEP - Inverse relationship: avoided per assignment instruction.
         * Right-BICEP - Cross-check: checks duration calculation from start time to end time.
         */
        assertEquals("5s", run.getDuration());
    }
}