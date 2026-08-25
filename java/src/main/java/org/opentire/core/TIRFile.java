package org.opentire.core;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.opentire.OpenTire;
import org.opentire.tiremodel.TireModelBase;

/** Reader and writer for the industry standard .tir property file format. */
public class TIRFile {

    /** A single parsed parameter line. */
    public record ParameterLine(String name, String value, String description) {}

    private static final String DEFAULT_TEMPLATE_DIRECTORY = "Templates";

    private final Map<String, String> coefficients = new LinkedHashMap<>();
    private final Map<String, String> descriptions = new LinkedHashMap<>();
    private String comments = "";
    private Path templateDirectory = Paths.get(DEFAULT_TEMPLATE_DIRECTORY);

    public Map<String, String> getCoefficients() {
        return coefficients;
    }

    public Map<String, String> getDescriptions() {
        return descriptions;
    }

    public String getComments() {
        return comments;
    }

    /** Directory holding the per-model .tir templates used when saving with overwrite enabled. */
    public Path getTemplateDirectory() {
        return templateDirectory;
    }

    public void setTemplateDirectory(Path templateDirectory) {
        this.templateDirectory = templateDirectory;
    }

    public TireModelBase load(Path file) {
        return load(file, false);
    }

    /** Loads a .tir file, builds the parameter dictionary and returns the parameterized model. */
    public TireModelBase load(Path file, boolean output) {
        List<String> tirData = readLines(file);

        for (String line : tirData) {
            if (line.contains("=")) {  // This means we have a parameter on the line
                ParameterLine parameter = processParameterLine(line);
                coefficients.put(parameter.name(), parameter.value());
                descriptions.put(parameter.name(), parameter.description());
            } else if (line.contains("!")) {  // This means we have a comment
                comments += line;
            }
        }

        if (output) {
            System.out.println(comments);
            System.out.println(coefficients);
        }

        // Create the model based on the type declared in the TIR file
        String format = coefficients.get("PROPERTY_FILE_FORMAT");
        if (format == null) {
            System.out.println("Model could not be recognized");
            return null;
        }

        format = format.replace("'", "");
        coefficients.put("PROPERTY_FILE_FORMAT", format);

        TireModelBase tm = new OpenTire().createModel(format);

        if (tm == null) {
            System.out.println("Model could not be recognized");
            return null;
        }

        // Assign parameters to the model
        Map<String, Double> modelCoefficients = tm.getParameters();
        for (Map.Entry<String, String> entry : coefficients.entrySet()) {  // Loop over the parameters we found
            String name = entry.getKey();

            if (modelCoefficients.containsKey(name)) {  // See if it exists in the tire model
                modelCoefficients.put(name, Double.parseDouble(entry.getValue()));  // Assign the value
            } else if (output) {
                System.out.println("Could not map parameter: " + name);
            }
        }

        return tm;
    }

    /** Splits a parameter line into its name, value and inline description. */
    public ParameterLine processParameterLine(String lineData) {
        String parameterDescription = "No Description Available";

        // We need to extract the parameter name, the value and the description
        int separator = lineData.indexOf('=');
        String parameterName = lineData.substring(0, separator);
        String remainder = lineData.substring(separator + 1);

        String parameterValue;
        if (remainder.contains("$")) {  // Means we have a comment
            int comment = remainder.indexOf('$');
            parameterValue = remainder.substring(0, comment);
            parameterDescription = remainder.substring(comment + 1);
        } else {
            parameterValue = remainder;
        }

        return new ParameterLine(parameterName.strip(), parameterValue.strip(), parameterDescription.strip());
    }

    public void save(TireModelBase tireModel, Path file) {
        save(tireModel, file, true);
    }

    /** Writes the model coefficients to a .tir file, starting either from a template or from the file itself. */
    public void save(TireModelBase tireModel, Path file, boolean overwriteFile) {
        Path templateFile;

        if (overwriteFile) {  // This means we need to start from a template
            String modelType = tireModel.getModelInfo().get("Name");
            templateFile = templateDirectory.resolve(modelType + ".tir");
        } else {  // Load the resulting file
            // TODO: check if it is a real TIR file
            templateFile = file;
        }

        List<String> tirData = readLines(templateFile);
        Map<String, Double> modelCoefficients = tireModel.getParameters();

        List<String> output = new ArrayList<>(tirData.size());
        for (String line : tirData) {
            if (line.contains("=")) {  // This means we have a parameter on the line
                ParameterLine parameter = processParameterLine(line);

                if (modelCoefficients.containsKey(parameter.name())) {
                    Double value = modelCoefficients.get(parameter.name());

                    // Then we have to re-create the line, using a somewhat standard TIR layout
                    String newLine = pad(parameter.name(), 25) + "= " + value;
                    newLine = pad(newLine, 50) + "$" + parameter.description();

                    output.add(newLine);
                } else {  // We keep the line as-is when we don't have this coefficient
                    output.add(line);
                }
            } else {  // This means it is a normal line, we will write it
                output.add(line);
            }
        }

        try {
            Files.write(file, output, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write TIR file: " + file, e);
        }
    }

    private static String pad(String value, int width) {
        if (value.length() >= width) {
            return value;
        }
        return value + " ".repeat(width - value.length());
    }

    private static List<String> readLines(Path file) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read TIR file: " + file, e);
        }
    }
}
