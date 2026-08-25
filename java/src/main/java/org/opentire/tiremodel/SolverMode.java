package org.opentire.tiremodel;

/** Selects which physical quantities a tire model solves for. */
public enum SolverMode {
    All(0),
    Fy(1),
    Fx(2),
    Mz(3),
    Mx(4),
    Radius(5),
    Relaxation(6),
    PureFy(7),
    PureFx(8),
    PureMx(9),
    PureMz(10);

    private final int code;

    SolverMode(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public static SolverMode fromCode(int code) {
        for (SolverMode mode : values()) {
            if (mode.code == code) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unknown solver mode code: " + code);
    }
}
