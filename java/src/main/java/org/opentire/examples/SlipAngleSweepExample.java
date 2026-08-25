package org.opentire.examples;

import org.opentire.OpenTire;
import org.opentire.core.TireState;
import org.opentire.tiremodel.TireModelBase;

/**
 * Sweeps slip angle for a set of vertical loads and prints the resulting lateral force as CSV.
 *
 * <p>Java port of {@code code/testEnv.py}. Plotting is left to the consumer of the CSV output.</p>
 */
public final class SlipAngleSweepExample {

    private static final double[] LOADS = {500.0, 1000.0, 1500.0};

    private SlipAngleSweepExample() {}

    /** Slip angles from -12 to 12 in steps of 0.1, scaled by 0.01 (radians). */
    static double[] slipAngles() {
        int count = (int) Math.round((12.0 - -12.0) / 0.1);
        double[] angles = new double[count];
        for (int i = 0; i < count; i++) {
            angles[i] = (-12.0 + i * 0.1) * 0.01;
        }
        return angles;
    }

    public static void main(String[] args) {
        OpenTire openTire = new OpenTire();
        TireModelBase tireModel = openTire.createModel("PAC2002");

        TireState state = new TireState();
        state.set("FZ", 1500.0);
        state.set("IA", 0.0);
        state.set("SR", 0.0);
        state.set("SA", 0.0);
        state.set("FY", 0.0);
        state.set("V", 10.0);
        state.set("P", 260000.0);

        System.out.println("FZ,SA_DEG,SA_RAD,FY");

        for (double fz : LOADS) {
            for (double slipAngle : slipAngles()) {
                state.set("SA", slipAngle);
                state.set("FZ", fz);

                TireState result = tireModel.solve(state);
                double sa = result.get("SA");
                double fy = result.get("FY");

                System.out.printf("%.1f,%.4f,%.6f,%.6f%n", fz, sa * 180.0 / Math.PI, sa, fy);
            }
        }
    }
}
