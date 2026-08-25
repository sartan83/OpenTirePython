package org.opentire.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentire.tiremodel.TireModelBase;

class TIRFileTest {

    private static Path sampleFile() throws URISyntaxException {
        return Paths.get(TIRFileTest.class.getResource("/sample.tir").toURI());
    }

    @Test
    void processParameterLineSplitsNameValueAndDescription() {
        TIRFile.ParameterLine line = new TIRFile()
                .processParameterLine("PCY1                     = 1.5    $Shape factor Cfy");

        assertEquals("PCY1", line.name());
        assertEquals("1.5", line.value());
        assertEquals("Shape factor Cfy", line.description());
    }

    @Test
    void processParameterLineWithoutDescription() {
        TIRFile.ParameterLine line = new TIRFile().processParameterLine("FNOMIN = 4000");

        assertEquals("FNOMIN", line.name());
        assertEquals("4000", line.value());
        assertEquals("No Description Available", line.description());
    }

    @Test
    void loadReturnsModelWithOverriddenCoefficients() throws URISyntaxException {
        TIRFile tirFile = new TIRFile();

        TireModelBase tm = tirFile.load(sampleFile());

        assertNotNull(tm);
        assertEquals("PAC2002", tm.getModelInfo().get("Name"));
        assertEquals("PAC2002", tirFile.getCoefficients().get("PROPERTY_FILE_FORMAT"));
        assertEquals(0.3, tm.getParameters().get("UNLOADED_RADIUS"));
        assertEquals(4000.0, tm.getParameters().get("FNOMIN"));
        assertEquals(1.5, tm.getParameters().get("PCY1"));
        assertNull(tm.getParameters().get("NOT_A_MODEL_PARAMETER"));
        assertTrue(tirFile.getComments().contains("Minimal TIR file"));
    }

    @Test
    void saveWritesTextUsingTemplateAndPlatformIndependentPaths(@TempDir Path tempDir)
            throws IOException, URISyntaxException {
        Path templateDirectory = tempDir.resolve("Templates");
        Files.createDirectories(templateDirectory);
        Files.copy(sampleFile(), templateDirectory.resolve("PAC2002.tir"));

        TIRFile tirFile = new TIRFile();
        tirFile.setTemplateDirectory(templateDirectory);
        TireModelBase tm = tirFile.load(sampleFile());
        assertNotNull(tm);
        tm.getParameters().put("PCY1", 1.234);

        Path output = tempDir.resolve("out.tir");
        tirFile.save(tm, output);

        List<String> lines = Files.readAllLines(output, StandardCharsets.UTF_8);
        assertTrue(lines.stream().anyMatch(l -> l.startsWith("PCY1") && l.contains("= 1.234")));
        assertTrue(lines.stream().anyMatch(l -> l.contains("NOT_A_MODEL_PARAMETER")));
        assertEquals("[MDI_HEADER]", lines.get(1));
    }
}
