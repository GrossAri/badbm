package edu.touro.mco152.bm;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DiskMarkTest {

    @Test
    void setAndGetMarkNumStoresExpectedValue() {
        DiskMark mark = new DiskMark(DiskMark.MarkType.READ);

        /**
         * Right-BICEP - Right: verifies that a normal valid mark number is stored and returned correctly.
         */
        mark.setMarkNum(5);

        assertEquals(5, mark.getMarkNum());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, 12.345, 999.999})
    void setAndGetBandwidthStoresExpectedValues(double bandwidth) {
        DiskMark mark = new DiskMark(DiskMark.MarkType.WRITE);

        /**
         * Right-BICEP - Cross-check: parameterized test checks several different valid bandwidth values.
         * CORRECT Boundary - Boundary: includes 0.0 as the lower edge for a bandwidth result.
         */
        mark.setBwMbSec(bandwidth);

        assertEquals(bandwidth, mark.getBwMbSec());
    }

    @Test
    void toStringIncludesTypeMarkBandwidthAndAverage() {
        DiskMark mark = new DiskMark(DiskMark.MarkType.READ);
        mark.setMarkNum(2);
        mark.setBwMbSec(15.75);
        mark.setCumAvg(10.5);

        /**
         * Right-BICEP - Existence: confirms that the string representation includes the key fields.
         */
        String result = mark.toString();

        assertTrue(result.contains("READ"));
        assertTrue(result.contains("2"));
        assertTrue(result.contains("15.75"));
        assertTrue(result.contains("10.5"));
    }
}
