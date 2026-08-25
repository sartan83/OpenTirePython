package org.opentire;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.opentire.core.TireState;
import org.opentire.tiremodel.SolverMode;
import org.opentire.tiremodel.TireModelBase;
import org.opentire.tiremodel.pac2002.PAC2002;

class OpenTireTest {

    @Test
    void createsPac2002Model() {
        TireModelBase tm = new OpenTire().createModel("PAC2002");

        assertInstanceOf(PAC2002.class, tm);
        assertNotNull(tm);
        assertEquals("PAC2002", tm.getModelInfo().get("Name"));
        assertEquals(4850.0, tm.getParameters().get("FNOMIN"));
    }

    @Test
    void returnsNullForUnknownAndUnimplementedModels() {
        OpenTire openTire = new OpenTire();

        assertNull(openTire.createModel("Harty"));
        assertNull(openTire.createModel("Fiala"));
        assertNull(openTire.createModel("does-not-exist"));
    }

    @Test
    void exposesModelList() {
        assertEquals("Pacejka 2002", new OpenTire().getModelList().get("PAC2002"));
        assertEquals("Fiala Tire Model Implementation", new OpenTire().getModelList().get("Fiala"));
    }

    @Test
    void tireStateSeedsChannelsWithZero() {
        TireState state = new TireState();

        for (String channel : new String[] {"FX", "FY", "FZ", "MX", "MY", "MZ", "SA", "SR", "IA"}) {
            assertEquals(0.0, state.get(channel), channel);
        }
        assertEquals(9, state.channels().size());
    }

    @Test
    void solverModeCodesMatchPythonValues() {
        assertEquals(0, SolverMode.All.code());
        assertEquals(1, SolverMode.Fy.code());
        assertEquals(2, SolverMode.Fx.code());
        assertEquals(3, SolverMode.Mz.code());
        assertEquals(4, SolverMode.Mx.code());
        assertEquals(5, SolverMode.Radius.code());
        assertEquals(6, SolverMode.Relaxation.code());
        assertEquals(7, SolverMode.PureFy.code());
        assertEquals(8, SolverMode.PureFx.code());
        assertEquals(9, SolverMode.PureMx.code());
        assertEquals(10, SolverMode.PureMz.code());
        assertEquals(SolverMode.PureMz, SolverMode.fromCode(10));
    }
}
