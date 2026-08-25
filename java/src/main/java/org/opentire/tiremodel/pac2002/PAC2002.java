package org.opentire.tiremodel.pac2002;

import java.util.LinkedHashMap;
import java.util.Map;
import org.opentire.core.TireState;
import org.opentire.tiremodel.SolverMode;
import org.opentire.tiremodel.TireModelBase;

/** An implementation of Pacejka 2002 as described in the first edition of Tire and Vehicle Dynamics. */
public class PAC2002 implements TireModelBase {

    private final Map<String, String> modelInfo = new LinkedHashMap<>();
    private Map<String, Double> coefficients = new LinkedHashMap<>();
    private PAC2002_Core core = new PAC2002_Core();

    // Turn-slip and parking calculated values.
    // Note that turn slip isn't implemented yet, therefore all these reduction factors are set to 1.
    private static final double ZETA0 = 1;
    private static final double ZETA1 = 1;
    private static final double ZETA2 = 1;
    private static final double ZETA3 = 1;
    private static final double ZETA4 = 1;
    private static final double ZETA5 = 1;
    private static final double ZETA6 = 1;
    private static final double ZETA7 = 1;
    private static final double ZETA8 = 1;

    @Override
    public void createModel() {
        modelInfo.clear();
        coefficients = new LinkedHashMap<>();

        modelInfo.put("Name", "PAC2002");
        modelInfo.put("Description",
                "An implementation of Pacejka 2002 as described in the First Editions of Tire and Vehicle Dynamics");

        core = new PAC2002_Core();

        // General Coefficients
        coefficients.put("FNOMIN", 4850.0);
        coefficients.put("UNLOADED_RADIUS", 0.344);
        coefficients.put("LONGVL", 16.6);

        // General Scaling Factors
        coefficients.put("LFZ0", 1.0);
        coefficients.put("LCZ", 1.0);

        // Pure Longitudinal Scaling Factors
        coefficients.put("LCX", 1.0);
        coefficients.put("LMUX", 1.0);
        coefficients.put("LEX", 1.0);
        coefficients.put("LKX", 1.0);
        coefficients.put("LHX", 1.0);
        coefficients.put("LVX", 1.0);
        coefficients.put("LGAX", 1.0);

        // Pure Lateral Scaling Factors
        coefficients.put("LCY", 1.0);
        coefficients.put("LMUY", 1.0);
        coefficients.put("LEY", 1.0);
        coefficients.put("LKY", 1.0);
        coefficients.put("LHY", 1.0);
        coefficients.put("LVY", 1.0);
        coefficients.put("LGAY", 1.0);

        // Pure Aligning Moment Scaling Factors
        coefficients.put("LTR", 1.0);
        coefficients.put("LRES", 1.0);
        coefficients.put("LGAZ", 1.0);

        // Combined Scaling Factors
        coefficients.put("LXAL", 1.0);
        coefficients.put("LYKA", 1.0);
        coefficients.put("LVYKA", 1.0);
        coefficients.put("LS", 1.0);

        // Overturning Scaling Factors
        coefficients.put("LMX", 1.0);
        coefficients.put("LVMX", 1.0);

        // Rolling Resistance Factors
        coefficients.put("LMY", 1.0);

        // Relaxation Scaling Factors
        coefficients.put("LSGKP", 1.0);
        coefficients.put("LSGAL", 1.0);

        // Pure Lateral Coefficients
        coefficients.put("PCY1", 1.3507);
        coefficients.put("PDY1", 1.0489);
        coefficients.put("PDY2", -0.18033);
        coefficients.put("PDY3", -2.8821);
        coefficients.put("PEY1", -0.0074722);
        coefficients.put("PEY2", -0.0063208);
        coefficients.put("PEY3", -9.9935);
        coefficients.put("PEY4", -760.14);
        coefficients.put("PKY1", -21.92);
        coefficients.put("PKY2", 2.0012);
        coefficients.put("PKY3", -0.024778);
        coefficients.put("PHY1", 0.0026747);
        coefficients.put("PHY2", 8.9094e-005);
        coefficients.put("PHY3", 0.031415);
        coefficients.put("PVY1", 0.037318);
        coefficients.put("PVY2", -0.010049);
        coefficients.put("PVY3", -0.32931);
        coefficients.put("PVY4", -0.69553);

        // Combined Lateral Coefficients
        coefficients.put("RBY1", 7.1433);
        coefficients.put("RBY2", 9.1916);
        coefficients.put("RBY3", -0.027856);
        coefficients.put("RCY1", 1.0719);
        coefficients.put("REY1", -0.27572);
        coefficients.put("REY2", 0.32802);
        coefficients.put("RHY1", 5.7448e-006);
        coefficients.put("RHY2", -3.1368e-005);
        coefficients.put("RVY1", -0.027825);
        coefficients.put("RVY2", 0.053604);
        coefficients.put("RVY3", -0.27568);
        coefficients.put("RVY4", 12.12);
        coefficients.put("RVY5", 1.9);
        coefficients.put("RVY6", -10.704);

        // Pure Aligning Torque Coefficients
        coefficients.put("QBZ1", 10.904);
        coefficients.put("QBZ2", -1.8412);
        coefficients.put("QBZ3", -0.52041);
        coefficients.put("QBZ4", 0.039211);
        coefficients.put("QBZ5", 0.41511);
        coefficients.put("QBZ9", 8.9846);
        coefficients.put("QBZ10", 0.0);
        coefficients.put("QCZ1", 1.2136);
        coefficients.put("QDZ1", 0.093509);
        coefficients.put("QDZ2", -0.009218);
        coefficients.put("QDZ3", -0.057061);
        coefficients.put("QDZ4", 0.73954);
        coefficients.put("QDZ6", -0.0067783);
        coefficients.put("QDZ7", 0.0052254);
        coefficients.put("QDZ8", -0.18175);
        coefficients.put("QDZ9", 0.029952);
        coefficients.put("QEZ1", -1.5697);
        coefficients.put("QEZ2", 0.33394);
        coefficients.put("QEZ3", 0.0);
        coefficients.put("QEZ4", 0.26711);
        coefficients.put("QEZ5", -3.594);
        coefficients.put("QHZ1", 0.0047326);
        coefficients.put("QHZ2", 0.0026687);
        coefficients.put("QHZ3", 0.11998);
        coefficients.put("QHZ4", 0.059083);

        // Combined Aligning Coefficients
        coefficients.put("SSZ1", 0.033372);
        coefficients.put("SSZ2", 0.0043624);
        coefficients.put("SSZ3", 0.56742);
        coefficients.put("SSZ4", -0.24116);

        // Pure Longitudinal Coefficients
        coefficients.put("PCX1", 1.6411);
        coefficients.put("PDX1", 1.1739);
        coefficients.put("PDX2", -0.16395);
        coefficients.put("PDX3", 5.0);
        coefficients.put("PEX1", 0.46403);
        coefficients.put("PEX2", 0.25022);
        coefficients.put("PEX3", 0.067842);
        coefficients.put("PEX4", -3.7604e-005);
        coefficients.put("PKX1", 22.303);
        coefficients.put("PKX2", 0.48896);
        coefficients.put("PKX3", 0.21253);
        coefficients.put("PHX1", 0.0012297);
        coefficients.put("PHX2", 0.0004318);
        coefficients.put("PVX1", -8.8098e-006);
        coefficients.put("PVX2", 1.862e-005);

        // Combined Longitudinal Coefficients
        coefficients.put("RBX1", 13.276);
        coefficients.put("RBX2", -13.778);
        coefficients.put("RCX1", 1.2568);
        coefficients.put("REX1", 0.65225);
        coefficients.put("REX2", -0.24948);
        coefficients.put("RHX1", 0.0050722);

        // Overturning Moment Coefficients
        coefficients.put("QSX1", 2.3155e-04);
        coefficients.put("QSX2", 0.51574);
        coefficients.put("QSX3", 0.046399);

        // Rolling Resistance Coefficients
        coefficients.put("QSY1", 0.01);
        coefficients.put("QSY2", 0.0);
        coefficients.put("QSY3", 0.0);
        coefficients.put("QSY4", 0.0);

        // Loaded Radius
        coefficients.put("QV1", 7.15073791e-005);
        coefficients.put("QV2", 0.14892);
        coefficients.put("QFCX", 0.0);
        coefficients.put("QFCY", 0.0);
        coefficients.put("QFCG", -3.0);
        coefficients.put("QFZ1", 28.0249);
        coefficients.put("QFZ2", 29.2);

        // Rolling Radius
        coefficients.put("BREFF", 8.4);
        coefficients.put("DREFF", 0.27);
        coefficients.put("FREFF", 0.07);

        // Lateral Relaxation
        coefficients.put("PTY1", 2.1439);
        coefficients.put("PTY2", 1.9829);

        // Longitudinal Relaxation
        coefficients.put("PTX1", 2.3657);
        coefficients.put("PTX2", 1.4112);
        coefficients.put("PTX3", 0.56626);
    }

    @Override
    public String save(String fileName, Object data) {
        return "saving";
    }

    @Override
    public String load(String fileName) {
        return "loading";
    }

    @Override
    public TireState solve(TireState state, SolverMode mode) {
        if (mode == SolverMode.PureFy || mode == SolverMode.PureMz) {
            state.set("FY", calculatePureFy(state));
        }

        if (mode == SolverMode.Fy || mode == SolverMode.All) {
            state.set("FY", calculateFy(state));
        }

        if (mode == SolverMode.PureFx) {
            state.set("FX", calculatePureFx(state));
        }

        if (mode == SolverMode.Fx || mode == SolverMode.All) {
            state.set("FX", calculateFx(state));
        }

        if (mode == SolverMode.PureMz) {
            state.set("MZ", calculateMz(state));
        }

        if (mode == SolverMode.Mz || mode == SolverMode.All) {
            state.set("MZ", calculateMz(state));
        }

        if (mode == SolverMode.Mx || mode == SolverMode.All) {
            state.set("MX", calculateMx(state));
        }

        if (mode == SolverMode.Mz || mode == SolverMode.All) {
            state.set("MY", calculateMy(state));
        }

        if (mode == SolverMode.Radius || mode == SolverMode.All) {
            double[] radii = calculateRadius(state);
            state.set("RL", radii[0]);
            state.set("RE", radii[1]);
        }

        if (mode == SolverMode.Relaxation || mode == SolverMode.All) {
            state.set("SIGMA_ALPHA", calculateLateralRelaxationLength(state));
            state.set("SIGMA_KAPPA", calculateLongitudinalRelaxationLength(state));
        }

        return state;
    }

    @Override
    public Map<String, Double> getParameters() {
        return coefficients;
    }

    @Override
    public boolean setParameters(Map<String, Double> params) {
        // TODO: Must check that params keys actually match the model's coefficients.
        coefficients = params;
        return true;
    }

    @Override
    public Map<String, String> getModelInfo() {
        return modelInfo;
    }

    // Private properties

    private double p(String name) {
        Double value = coefficients.get(name);
        if (value == null) {
            throw new IllegalStateException("Missing coefficient: " + name);
        }
        return value;
    }

    /** Returns the common values dfz, alpha_star, gamma_star and kappa (in that order). */
    private double[] calculateCommonValues(TireState state) {
        double dfz = (state.get("FZ") - p("FNOMIN")) / p("FNOMIN");
        double alphaStar = Math.tan(state.get("SA")) * Math.signum(state.get("V"));
        double gammaStar = Math.sin(state.get("IA"));
        double kappa = state.get("SR");

        return new double[] {dfz, alphaStar, gammaStar, kappa};
    }

    public double calculateFx(TireState state) {
        Map<String, Double> p = coefficients;
        double[] common = calculateCommonValues(state);
        double dfz = common[0];
        double alphaStar = common[1];
        double kappa = common[3];

        double fX0 = calculatePureFx(state);

        double sHxa = core.calculateSHxa(p);

        // 60
        double alphaS = alphaStar + sHxa;

        double bXa = core.calculateBXa(p, kappa);
        double cXa = core.calculateCXa(p);
        double eXa = core.calculateEXa(p, dfz);

        // 66
        double gXaNumerator = Math.cos(cXa * Math.atan(bXa * alphaS - eXa * (bXa * alphaS - Math.atan(bXa * alphaS))));
        double gXaDenominator = Math.cos(cXa * Math.atan(bXa * sHxa - eXa * (bXa * sHxa - Math.atan(bXa * sHxa))));
        double gXa = gXaNumerator / gXaDenominator;

        return fX0 * gXa;
    }

    public double calculatePureFx(TireState state) {
        Map<String, Double> p = coefficients;
        double[] common = calculateCommonValues(state);
        double dfz = common[0];
        double gammaStar = common[2];
        double kappa = common[3];

        double cX = core.calculateCX(p);
        double dX = core.calculateDX(p, state, dfz, gammaStar, ZETA1);
        double sHx = core.calculateSHx(p, dfz);

        // 19
        double kappaX = kappa + sHx;

        double eX = core.calculateEX(p, dfz, kappaX);
        double kX = core.calculateKX(p, state, dfz);
        double bX = core.calculateBX(cX, dX, kX);
        double sVx = core.calculateSVx(p, state, dfz, ZETA1);

        // 18
        return dX * Math.sin(cX * Math.atan(bX * kappaX - eX * (bX * kappaX - Math.atan(bX * kappaX)))) + sVx;
    }

    public double calculateFy(TireState state) {
        Map<String, Double> p = coefficients;
        double[] common = calculateCommonValues(state);
        double dfz = common[0];
        double alphaStar = common[1];
        double gammaStar = common[2];
        double kappa = common[3];

        double fY0 = calculatePureFy(state);

        double gammaY = core.calculateGammaY(p, gammaStar);
        double bYk = core.calculateBYk(p, alphaStar);
        double cYk = core.calculateCYk(p);
        double eYk = core.calculateEYk(p, dfz);

        double dVyk = core.calculateDVyk(p, state, dfz, gammaY, alphaStar, gammaStar);
        double sVyk = core.calculateSVyk(p, kappa, dVyk);

        // 69
        double sHyk = core.calculateSHyk(p, dfz);
        double kappaS = kappa + sHyk;

        // 77
        double gYkNumerator = Math.cos(cYk * Math.atan(bYk * kappaS - eYk * (bYk * kappaS - Math.atan(bYk * kappaS))));
        double gYkDenominator = Math.cos(cYk * Math.atan(bYk * sHyk - eYk * (bYk * sHyk - Math.atan(bYk * sHyk))));
        double gYk = gYkNumerator / gYkDenominator;

        return gYk * fY0 + sVyk;
    }

    public double calculatePureFy(TireState state) {
        Map<String, Double> p = coefficients;
        double[] common = calculateCommonValues(state);
        double dfz = common[0];
        double alphaStar = common[1];
        double gammaStar = common[2];

        double gammaY = core.calculateGammaY(p, gammaStar);

        double cY = core.calculateCY(p);
        double dY = core.calculateDY(p, state, dfz, gammaY, ZETA1);
        double sHy = core.calculateSHy(p, dfz, gammaY, ZETA0, ZETA4);

        // 31
        double alphaY = alphaStar + sHy;

        double eY = core.calculateEY(p, dfz, gammaY, alphaY);
        double kY = core.calculateKY(p, state, gammaY, ZETA3);
        double bY = core.calculateBY(cY, dY, kY);
        double sVy = core.calculateSVy(p, state, dfz, gammaY, ZETA4);

        // 30
        return dY * Math.sin(cY * Math.atan(bY * alphaY - eY * (bY * alphaY - Math.atan(bY * alphaY)))) + sVy;
    }

    public double calculateMz(TireState state) {
        Map<String, Double> p = coefficients;
        double[] common = calculateCommonValues(state);
        double dfz = common[0];
        double alphaStar = common[1];
        double gammaStar = common[2];
        double kappa = common[3];

        // 32
        double gammaY = core.calculateGammaY(p, gammaStar);
        double gammaZ = core.calculateGammaZ(p, gammaStar);

        // Combined trail calcs
        double sHt = core.calculateSHt(p, dfz, gammaZ);

        // 47
        double alphaT = alphaStar + sHt;
        double kX = core.calculateKX(p, state, dfz);
        double kY = core.calculateKY(p, state, gammaY, ZETA3);

        // 84
        double alphaTeq = Math.atan(Math.sqrt(Math.pow(Math.tan(alphaT), 2)
                + Math.pow(kX / kY, 2) * Math.pow(kappa, 2)) * Math.signum(alphaT));
        double bT = core.calculateBT(p, dfz, gammaZ);
        double cT = core.calculateCT(p);
        double dT = core.calculateDT(p, state, dfz, gammaZ, ZETA5);
        double eT = core.calculateET(p, dfz, gammaZ, alphaT, bT, cT);

        // Combined trail calc, here we are using alpha_teq instead of alpha_t
        double t = core.calculateT(p, bT, cT, dT, eT, alphaTeq, alphaStar);

        // Combined residual torque calcs
        double sHy = core.calculateSHy(p, dfz, gammaY, ZETA0, ZETA4);
        double sVy = core.calculateSVy(p, state, dfz, gammaY, ZETA4);
        double sHf = core.calculateSHf(sHy, sVy, kY);

        // 47
        double alphaR = alphaStar + sHf;

        // 85
        double alphaReq = Math.atan(Math.sqrt(Math.pow(Math.tan(alphaR), 2)
                + Math.pow(kX / kY, 2) * Math.pow(kappa, 2)) * Math.signum(alphaR));

        double cY = core.calculateCY(p);
        double dY = core.calculateDY(p, state, dfz, gammaY, ZETA1);
        double bY = core.calculateBY(cY, dY, kY);
        double bR = core.calculateBR(p, bY, cY, ZETA6);
        double cR = core.calculateCR(ZETA7);
        double dR = core.calculateDR(p, state, dfz, gammaZ, ZETA8);

        double mZr = core.calculateMZr(bR, cR, dR, alphaReq, alphaStar);

        // FY prime calcs
        double dVyk = core.calculateDVyk(p, state, dfz, gammaY, alphaStar, gammaStar);
        double sVyk = core.calculateSVyk(p, kappa, dVyk);

        // This is the combined lateral force without Fx induced Fy
        double fyPrime = state.get("FY") - sVyk;

        // Pneumatic scrub (s) calcs
        double s = p("UNLOADED_RADIUS") * (p("SSZ1")
                + p("SSZ2") * (state.get("FY") / (p("FNOMIN") * p("LFZ0")))
                + (p("SSZ3") + p("SSZ4") * dfz) * gammaStar) * p("LS");

        return -t * fyPrime + mZr + s * state.get("FX");
    }

    public double calculatePureMz(TireState state) {
        Map<String, Double> p = coefficients;
        double[] common = calculateCommonValues(state);
        double dfz = common[0];
        double alphaStar = common[1];
        double gammaStar = common[2];

        double gammaZ = core.calculateGammaZ(p, gammaStar);
        double gammaY = core.calculateGammaY(p, gammaStar);

        // Trail calculations (D_t, C_t, B_t, E_t)
        double sHt = core.calculateSHt(p, dfz, gammaZ);

        // 47
        double alphaT = alphaStar + sHt;

        double bT = core.calculateBT(p, dfz, gammaZ);
        double cT = core.calculateCT(p);
        double dT = core.calculateDT(p, state, dfz, gammaZ, ZETA5);
        double eT = core.calculateET(p, dfz, gammaZ, alphaT, bT, cT);

        // Trail calculation
        double t = core.calculateT(p, bT, cT, dT, eT, alphaT, alphaStar);

        // Residual moment calculations (C_r, D_r, B_r).
        // These calcs use pure Fy calculations, so they are repeated here (such as K_y and D_y).
        double sHy = core.calculateSHy(p, dfz, gammaY, ZETA0, ZETA4);
        double sVy = core.calculateSVy(p, state, dfz, gammaY, ZETA4);
        double kY = core.calculateKY(p, state, gammaY, ZETA3);
        double cY = core.calculateCY(p);
        double dY = core.calculateDY(p, state, dfz, gammaY, ZETA1);
        double bY = core.calculateBY(cY, dY, kY);

        double bR = core.calculateBR(p, bY, cY, ZETA6);
        double cR = core.calculateCR(ZETA7);
        double dR = core.calculateDR(p, state, dfz, gammaZ, ZETA8);
        double sHf = core.calculateSHf(sHy, sVy, kY);

        // 47
        double alphaR = alphaStar + sHf;

        // Residual moment calculation
        double mZr = core.calculateMZr(bR, cR, dR, alphaR, alphaStar);

        // This requires that FY has been calculated already
        double fyPure = state.get("FY");

        return -t * fyPure + mZr;
    }

    public double calculateMx(TireState state) {
        double[] common = calculateCommonValues(state);
        double gammaStar = common[2];

        // 86
        return p("UNLOADED_RADIUS") * state.get("FZ")
                * (p("QSX1") * p("LVMX") - p("QSX2") * gammaStar + p("QSX3") * state.get("FY") / p("FNOMIN"))
                * p("LMX");
    }

    public double calculateMy(TireState state) {
        // 87
        return p("UNLOADED_RADIUS") * state.get("FZ")
                * (p("QSY1")
                        + p("QSY2") * state.get("FX") / p("FNOMIN")
                        + p("QSY3") * Math.abs(state.get("V") / p("LONGVL"))
                        + p("QSY4") * Math.pow(state.get("V") / p("LONGVL"), 4))
                * p("LMY");
    }

    /** Returns the loaded radius (R_l) and the effective rolling radius (R_e), in that order. */
    public double[] calculateRadius(TireState state) {
        double[] common = calculateCommonValues(state);
        double gammaStar = common[2];

        // If we don't have omega, we use an approximation
        double omega = state.get("V") / (p("UNLOADED_RADIUS") * 0.98);

        // First we solve for dynamic displacement - external effects
        double speedEffect = p("QV2") * Math.abs(omega) * p("UNLOADED_RADIUS") / p("LONGVL");
        double fxEffect = Math.pow(p("QFCX") * state.get("FX") / p("FNOMIN"), 2);
        double fyEffect = Math.pow(p("QFCY") * state.get("FY") / p("FNOMIN"), 2);
        double camberEffect = p("QFCG") * Math.pow(gammaStar, 2);
        double externalEffects = 1.0 + speedEffect - fxEffect - fyEffect + camberEffect;

        // Fz/(external_effects * Fz0) = a*x2 + b*x
        // 0 = a*x2 + b*x + c
        double a = Math.pow(p("QFZ2") / p("UNLOADED_RADIUS"), 2);
        double b = p("QFZ1") / p("UNLOADED_RADIUS");
        double c = -(state.get("FZ") / (externalEffects * p("FNOMIN")));

        double rho;
        if (b * b - 4 * a * c > 0) {
            rho = (-b + Math.sqrt(b * b - 4 * a * c)) / (2 * a);
        } else {
            rho = 999999;
        }

        // Then we calculate the free-spinning radius
        double rOmega = p("UNLOADED_RADIUS")
                + p("QV1") * p("UNLOADED_RADIUS") * Math.pow(omega * p("UNLOADED_RADIUS") / p("LONGVL"), 2);

        // The loaded radius is the free-spinning radius minus the deflection
        double rL = rOmega - rho;

        // Nominal stiffness
        double cZ0 = p("FNOMIN") / p("UNLOADED_RADIUS") * Math.sqrt(Math.pow(p("QFZ1"), 2) + 4.0 * p("QFZ2"));
        if (cZ0 == 0.0) {
            return new double[] {0.0, 0.0};
        }

        // Effective rolling radius, Pac 2002
        double rhoFz0 = p("FNOMIN") / (cZ0 * p("LCZ"));
        double rhoD = rho / rhoFz0;

        double rE = rOmega - rhoFz0 * (p("DREFF") * Math.atan(p("BREFF") * rhoD) + p("FREFF") * rhoD);

        return new double[] {rL, rE};
    }

    public double calculateLateralRelaxationLength(TireState state) {
        Map<String, Double> p = coefficients;

        if (p("PTY2") == 0) {
            return 0;
        }

        double[] common = calculateCommonValues(state);
        double gammaStar = common[2];
        double gammaY = core.calculateGammaY(p, gammaStar);

        // 93
        return p("PTY1") * Math.sin(2.0 * Math.atan(state.get("FZ") / (p("PTY2") * p("FNOMIN") * p("LFZ0"))))
                * (1 - p("PKY3") * Math.abs(gammaY)) * p("UNLOADED_RADIUS") * p("LFZ0") * p("LSGAL");
    }

    public double calculateLongitudinalRelaxationLength(TireState state) {
        double[] common = calculateCommonValues(state);
        double dfz = common[0];

        // 92
        return state.get("FZ") * (p("PTX1") + p("PTX2") * dfz) * Math.exp(-p("PTX3") * dfz)
                * (p("UNLOADED_RADIUS") / p("FNOMIN")) * p("LSGKP");
    }
}
