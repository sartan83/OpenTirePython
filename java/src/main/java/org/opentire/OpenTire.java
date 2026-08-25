package org.opentire;

import java.util.LinkedHashMap;
import java.util.Map;
import org.opentire.tiremodel.TireModelBase;
import org.opentire.tiremodel.pac2002.PAC2002;

/** Factory creating the tire models shipped with OpenTire. */
public class OpenTire {

    private final Map<String, String> modelTypes = new LinkedHashMap<>();

    public OpenTire() {
        modelTypes.put("PAC2002", "Pacejka 2002");
        modelTypes.put("Fiala", "Fiala Tire Model Implementation");
    }

    /** Creates a default-parameterized model, or null when the name is not recognized. */
    public TireModelBase createModel(String modelName) {
        TireModelBase tm;

        if ("Harty".equals(modelName)) {
            tm = null;
        } else if ("PAC2002".equals(modelName)) {
            tm = new PAC2002();
        } else {
            return null;
        }

        if (tm == null) {
            return null;
        }

        tm.createModel();
        return tm;
    }

    public Map<String, String> getModelList() {
        return modelTypes;
    }
}
