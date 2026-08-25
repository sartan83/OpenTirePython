package org.opentire.tiremodel;

import java.util.Map;
import org.opentire.core.TireState;

/** Contract shared by all tire model implementations. */
public interface TireModelBase {

    /** Information about the model, such as its name and description. */
    Map<String, String> getModelInfo();

    /** Populates the model with its default coefficient set. */
    void createModel();

    /** Retrieves model data from the given source. */
    String load(String fileName);

    /** Writes model data to the given destination. */
    String save(String fileName, Object data);

    /** Calculates the steady state forces and moments for the given state. */
    TireState solve(TireState state, SolverMode mode);

    /** Convenience overload solving for everything the model supports. */
    default TireState solve(TireState state) {
        return solve(state, SolverMode.All);
    }

    /** The model coefficients, keyed by their TIR file parameter names. */
    Map<String, Double> getParameters();

    /** Replaces the model coefficients. Returns false if the structure does not match. */
    boolean setParameters(Map<String, Double> params);
}
