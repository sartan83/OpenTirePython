package org.opentire.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TireServerTest {

    @Test
    void parsesQueryStrings() {
        Map<String, String> query = TireServer.parseQuery("FZ=1500&SA=0.05&mode=PureFy");

        assertEquals("1500", query.get("FZ"));
        assertEquals("0.05", query.get("SA"));
        assertEquals("PureFy", query.get("mode"));
        assertTrue(TireServer.parseQuery(null).isEmpty());
    }

    @Test
    void serializesStateToJson() {
        Map<String, Double> values = new LinkedHashMap<>();
        values.put("FZ", 1500.0);
        values.put("FY", -17.4);
        values.put("NAN", Double.NaN);

        assertEquals("{\"FZ\":1500.0,\"FY\":-17.4,\"NAN\":null}", TireServer.toJson(values));
    }
}
