package org.opentire.tiremodel.pac2002;

import java.util.Map;
import org.opentire.core.TireState;

/**
 * Magic Formula building blocks used by {@link PAC2002}.
 *
 * <p>Equation numbers in the comments refer to the first edition of Tire and Vehicle Dynamics.</p>
 */
public class PAC2002_Core {

    private static double p(Map<String, Double> p, String name) {
        Double value = p.get(name);
        if (value == null) {
            throw new IllegalArgumentException("Missing coefficient: " + name);
        }
        return value;
    }

    // Region "Pure Fy"

    public double calculateGammaY(Map<String, Double> p, double gammaStar) {
        // 32
        return gammaStar * p(p, "LGAY");
    }

    public double calculateBY(double cY, double dY, double kY) {
        // 39 - We need to avoid division by zero
        if (cY * dY == 0.0) {
            return kY / 0.000000001;
        }
        return kY / (cY * dY);
    }

    public double calculateCY(Map<String, Double> p) {
        // 33
        return p(p, "PCY1") * p(p, "LCY");
    }

    public double calculateDY(Map<String, Double> p, TireState state, double dfz, double gammaY, double zeta1) {
        // 34
        double muY = calculateMuY(p, dfz, gammaY);
        return muY * state.get("FZ") * zeta1;
    }

    public double calculateEY(Map<String, Double> p, double dfz, double gammaY, double alphaY) {
        // 36
        double eY = (p(p, "PEY1") + p(p, "PEY2") * dfz)
                * (1 - (p(p, "PEY3") + p(p, "PEY4") * gammaY) * Math.signum(alphaY)) * p(p, "LEY");
        return Math.min(eY, 1.0);
    }

    public double calculateKY(Map<String, Double> p, TireState state, double gammaY, double zeta3) {
        // 37
        double denom = p(p, "PKY2") * p(p, "FNOMIN") * p(p, "LFZ0");
        if (denom == 0.0) {
            denom = 0.000000001;
        }

        double kY0 = p(p, "PKY1") * p(p, "FNOMIN") * Math.sin(2.0 * Math.atan(state.get("FZ") / denom))
                * p(p, "LFZ0") * p(p, "LKY");

        // 38
        return kY0 * (1 - p(p, "PKY3") * Math.abs(gammaY)) * zeta3;
    }

    public double calculateMuY(Map<String, Double> p, double dfz, double gammaY) {
        // 35
        return (p(p, "PDY1") + p(p, "PDY2") * dfz) * (1 - p(p, "PDY3") * gammaY * gammaY) * p(p, "LMUY");
    }

    public double calculateSHy(Map<String, Double> p, double dfz, double gammaY, double zeta0, double zeta4) {
        // 40
        return (p(p, "PHY1") + p(p, "PHY2") * dfz) * p(p, "LHY") + p(p, "PHY3") * gammaY * zeta0 + zeta4 - 1;
    }

    public double calculateSVy(Map<String, Double> p, TireState state, double dfz, double gammaY, double zeta4) {
        // 41
        return state.get("FZ")
                * ((p(p, "PVY1") + p(p, "PVY2") * dfz) * p(p, "LVY")
                        + (p(p, "PVY3") + p(p, "PVY4") * dfz) * gammaY)
                * p(p, "LMUY") * zeta4;
    }

    // Region "Combined Fy"

    public double calculateBYk(Map<String, Double> p, double alpha) {
        // 70
        return p(p, "RBY1") * Math.cos(Math.atan(p(p, "RBY2") * (alpha - p(p, "RBY3")))) * p(p, "LYKA");
    }

    public double calculateCYk(Map<String, Double> p) {
        // 71
        return p(p, "RCY1");
    }

    public double calculateEYk(Map<String, Double> p, double dfz) {
        // 73
        double eYk = p(p, "REY1") + p(p, "REY2") * dfz;
        return Math.min(eYk, 1.0);
    }

    public double calculateSHyk(Map<String, Double> p, double dfz) {
        // 74
        return p(p, "RHY1") + p(p, "RHY2") * dfz;
    }

    public double calculateDVyk(Map<String, Double> p, TireState state, double dfz, double gammaY,
            double alpha, double gamma) {
        double muY = calculateMuY(p, dfz, gammaY);

        // 76
        return muY * state.get("FZ") * (p(p, "RVY1") + p(p, "RVY2") * dfz + p(p, "RVY3") * gamma)
                * Math.cos(Math.atan(p(p, "RVY4") * alpha));
    }

    public double calculateSVyk(Map<String, Double> p, double kappa, double dVyk) {
        // 75
        return dVyk * Math.sin(p(p, "RVY5") * Math.atan(p(p, "RVY6") * kappa)) * p(p, "LVYKA");
    }

    // Region "Pure Fx"

    public double calculateBX(double cX, double dX, double kX) {
        // 26
        if (cX * dX == 0.0) {
            return 0.0;
        }
        return kX / (cX * dX);
    }

    public double calculateCX(Map<String, Double> p) {
        // 21
        return p(p, "PCX1") * p(p, "LCX");
    }

    public double calculateDX(Map<String, Double> p, TireState state, double dfz, double gammaStar, double zeta1) {
        double muX = calculateMuX(p, dfz, gammaStar);

        // 22
        return muX * state.get("FZ") * zeta1;
    }

    public double calculateEX(Map<String, Double> p, double dfz, double kappaX) {
        // 24
        double eX = (p(p, "PEX1") + p(p, "PEX2") * dfz + p(p, "PEX3") * dfz * dfz)
                * (1.0 - p(p, "PEX4") * Math.signum(kappaX)) * p(p, "LEX");
        return Math.min(eX, 1.0);
    }

    public double calculateKX(Map<String, Double> p, TireState state, double dfz) {
        // 25
        return state.get("FZ") * (p(p, "PKX1") + p(p, "PKX2") * dfz) * Math.exp(p(p, "PKX3") * dfz) * p(p, "LKX");
    }

    public double calculateMuX(Map<String, Double> p, double dfz, double gammaStar) {
        // 20
        double gammaX = gammaStar * p(p, "LGAX");

        // 23 - note that it uses gamma_x here
        return (p(p, "PDX1") + p(p, "PDX2") * dfz) * (1.0 - p(p, "PDX3") * Math.pow(gammaX, 2.0)) * p(p, "LMUX");
    }

    public double calculateSHx(Map<String, Double> p, double dfz) {
        // 27
        return (p(p, "PHX1") + p(p, "PHX2") * dfz) * p(p, "LHX");
    }

    public double calculateSVx(Map<String, Double> p, TireState state, double dfz, double zeta1) {
        // 28
        return state.get("FZ") * (p(p, "PVX1") + p(p, "PVX2") * dfz) * p(p, "LVX") * p(p, "LMUX") * zeta1;
    }

    // Region "Combined Fx"

    public double calculateSHxa(Map<String, Double> p) {
        // 65
        return p(p, "RHX1");
    }

    public double calculateBXa(Map<String, Double> p, double kappa) {
        // 61
        return p(p, "RBX1") * Math.cos(Math.atan(p(p, "RBX2") * kappa)) * p(p, "LXAL");
    }

    public double calculateCXa(Map<String, Double> p) {
        // 62
        return p(p, "RCX1");
    }

    public double calculateEXa(Map<String, Double> p, double dfz) {
        // 64
        double eXa = p(p, "REX1") + p(p, "REX2") * dfz;
        return Math.min(eXa, 1.0);
    }

    // Region "Pure Mz"

    public double calculateGammaZ(Map<String, Double> p, double gammaStar) {
        // 49
        return gammaStar * p(p, "LGAZ");
    }

    // Trail calcs

    public double calculateBT(Map<String, Double> p, double dfz, double gammaZ) {
        // 50
        return (p(p, "QBZ1") + p(p, "QBZ2") * dfz + p(p, "QBZ3") * Math.pow(dfz, 2))
                * (1 + p(p, "QBZ4") * gammaZ + p(p, "QBZ5") * Math.abs(gammaZ))
                * p(p, "LKY") / p(p, "LMUY");
    }

    public double calculateCT(Map<String, Double> p) {
        // 51
        return p(p, "QCZ1");
    }

    public double calculateDT(Map<String, Double> p, TireState state, double dfz, double gammaZ, double zeta5) {
        // 52
        return state.get("FZ") * (p(p, "QDZ1") + p(p, "QDZ2") * dfz)
                * (1 + p(p, "QDZ3") * gammaZ + p(p, "QDZ4") * Math.pow(gammaZ, 2))
                * p(p, "UNLOADED_RADIUS") / p(p, "FNOMIN") * p(p, "LTR") * zeta5;
    }

    public double calculateET(Map<String, Double> p, double dfz, double gammaZ, double alphaT, double bT, double cT) {
        // 53
        double eT = (p(p, "QEZ1") + p(p, "QEZ2") * dfz + p(p, "QEZ3") * Math.pow(dfz, 2))
                * (1 + (p(p, "QEZ4") + p(p, "QEZ5") * gammaZ) * ((2 / Math.PI) * Math.atan(bT * cT * alphaT)));
        return Math.min(eT, 1.0);
    }

    public double calculateSHt(Map<String, Double> p, double dfz, double gammaZ) {
        // 54
        return p(p, "QHZ1") + p(p, "QHZ2") * dfz + (p(p, "QHZ3") + p(p, "QHZ4") * dfz) * gammaZ;
    }

    public double calculateT(Map<String, Double> p, double bT, double cT, double dT, double eT,
            double alphaT, double alphaStar) {
        // 44 - Trail
        return dT * Math.cos(cT * Math.atan(bT * alphaT - eT * (bT * alphaT - Math.atan(bT * alphaT))))
                * Math.cos(alphaStar);
    }

    // Residual moment calcs

    public double calculateBR(Map<String, Double> p, double bY, double cY, double zeta6) {
        // 55
        return (p(p, "QBZ9") * p(p, "LKY") / p(p, "LMUY") + p(p, "QBZ10") * bY * cY) * zeta6;
    }

    public double calculateCR(double zeta7) {
        // after 55
        return zeta7;
    }

    public double calculateDR(Map<String, Double> p, TireState state, double dfz, double gammaZ, double zeta8) {
        // 56
        return state.get("FZ")
                * ((p(p, "QDZ6") + p(p, "QDZ7") * dfz) * p(p, "LRES")
                        + (p(p, "QDZ8") + p(p, "QDZ9") * dfz) * gammaZ)
                * p(p, "UNLOADED_RADIUS") * p(p, "LMUY") + zeta8 - 1.0;
    }

    public double calculateSHf(double sHy, double sVy, double kY) {
        // 48
        return sHy + sVy / kY;
    }

    public double calculateMZr(double bR, double cR, double dR, double alphaR, double alphaStar) {
        // 46 - Residual moment
        return dR * Math.cos(cR * Math.atan(bR * alphaR)) * Math.cos(alphaStar);
    }
}
