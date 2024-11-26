package itinerary;

import java.io.*;
import java.text.*;
import java.util.*;
import java.util.regex.*;
import java.util.function.Function;

public class Prettifier_file {

    public static void main(String[] args) {
        if (args.length != 3) {
            if (args.length == 1 && args[0].equals("-h")) {
                System.out.println("Usage: java itinerary.Prettifier_file <input_file> <output_file> <lookup_file>");
            } else {
                System.out.println("Usage: java itinerary.Prettifier_file <input_file> <output_file> <lookup_file>");
            }
            return;
        }

        String inputFile = args[0];
        String outputFile = args[1];
        String lookupFile = args[2];

        Map<String, String> airportLookup = loadAirportLookup(lookupFile);
        if (airportLookup == null) return;

        List<String> inputLines = readFile(inputFile);
        if (inputLines == null) return;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            for (String line : inputLines) {
                String output = processLine(line, airportLookup);
                if (output != null) {
                    writer.write(output);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error writing to output file.");
        }
    }

    private static Map<String, String> loadAirportLookup(String fileName) {
        Map<String, String> lookup = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                System.out.println("Airport lookup malformed");
                return null;
            }

            String[] headers = headerLine.split(",");
            Map<String, Integer> headerIndex = new HashMap<>();
            
            for (int i = 0; i < headers.length; i++) {
                headerIndex.put(headers[i].trim(), i);
            }

            if (!headerIndex.containsKey("name") || !headerIndex.containsKey("icao_code") ||
                !headerIndex.containsKey("iata_code") || !headerIndex.containsKey("iso_country") ||
                !headerIndex.containsKey("municipality") || !headerIndex.containsKey("coordinates")) {
                System.out.println("Airport lookup malformed");
                return null;
            }

            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",");
                if (columns.length < headers.length) {
                    System.out.println("Airport lookup malformed");
                    return null;
                }

                String name = columns[headerIndex.get("name")].trim();
                String icaoCode = columns[headerIndex.get("icao_code")].trim();
                String iataCode = columns[headerIndex.get("iata_code")].trim();
                String isoCountry = columns[headerIndex.get("iso_country")].trim();
                String municipality = columns[headerIndex.get("municipality")].trim();
                String coordinates = columns[headerIndex.get("coordinates")].trim();

                if (name.isEmpty() || icaoCode.isEmpty() || iataCode.isEmpty() || isoCountry.isEmpty() ||
                    municipality.isEmpty() || coordinates.isEmpty()) {
                    System.out.println("Airport lookup malformed");
                    return null;
                }

                lookup.put(icaoCode, name);
                lookup.put(iataCode, name);
            }
        } catch (IOException e) {
            System.out.println("Airport lookup not found");
            return null;
        }
        return lookup;
    }

    private static List<String> readFile(String fileName) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("Input not found");
            return null;
        }
        return lines;
    }

    private static String processLine(String line, Map<String, String> airportLookup) {
        line = replacePatternWithFunction(line, "D\\((.*?)\\)", match -> formatDate(match.group(1)));
        line = replacePatternWithFunction(line, "T12\\((.*?)\\)", match -> formatTime(match.group(1), true));
        line = replacePatternWithFunction(line, "T24\\((.*?)\\)", match -> formatTime(match.group(1), false));
        line = replacePatternWithFunction(line, "\\*#([A-Za-z]+)", match -> airportLookup.getOrDefault(match.group(1), "Airport lookup not found"));
        line = replacePatternWithFunction(line, "#([A-Za-z]+)", match -> airportLookup.getOrDefault(match.group(1), match.group(1)));
        line = line.replace("\\n", "\n");
        line = line.replace("\\v", "\n").replace("\\f", "\n").replace("\\r", "\n");
        return line.replaceAll("\\s{2,}", " ").trim();
    }

    private static String replacePatternWithFunction(String line, String regex, Function<Matcher, String> replacementFunction) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(line);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String replacement = replacementFunction.apply(matcher);
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String formatDate(String date) {
        try {
            date = date.replace("−", "-").replace("Z", "+00:00");
            Date parsedDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mmXXX").parse(date);
            return new SimpleDateFormat("dd MMM yyyy").format(parsedDate);
        } catch (ParseException e) {
            return "Invalid Date";
        }
    }

    private static String formatTime(String time, boolean is12Hour) {
        try {
            time = time.replace("−", "-").replace("Z", "+00:00");
            Date parsedTime = new SimpleDateFormat("yyyy-MM-dd'T'HH:mmXXX").parse(time);
            String formattedTime = is12Hour
                    ? new SimpleDateFormat("hh:mma").format(parsedTime)
                    : new SimpleDateFormat("HH:mm").format(parsedTime);

            String offset = time.substring(time.length() - 6);
            if (offset.equals("+00:00")) {
                offset = "(+00:00)";
            }

            return formattedTime + " " + offset;
        } catch (ParseException e) {
            return "Invalid Time";
        }
    }    
}
