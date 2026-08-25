package org.opentire.examples;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SlipAngleSweepExampleTest {

    @Test
    void slipAngleSweepCoversMinusTwelveToTwelveDegreesScaled() {
        double[] angles = SlipAngleSweepExample.slipAngles();

        assertEquals(240, angles.length);
        assertEquals(-0.12, angles[0], 1e-12);
        assertEquals(0.1190, angles[angles.length - 1], 1e-12);
    }
}
