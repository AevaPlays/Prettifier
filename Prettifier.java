package itinerary;

import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.regex.*;

public class Prettifier {
    public static void main(String[] args) {

        String inputFilePath = args[0];
        String outputFilePath = args[1];
        String airportLookupFilePath = args[2];

        // Enables user to use -h command
        if (args.length == 1 && args[0].equals("-h")) {
            System.out.println("itinerary usage:\n$ java Prettifier.java ./input.txt ./output.txt ./airport-lookup.csv");
            return;

        } else if (args.length != 3) {
            System.out.println("Incorrect number of arguments provided.");
            System.out.println("itinerary usage:\n$ java Prettifier.java ./input.txt ./output.txt ./airport-lookup.csv");
            return;
        }

        // Input file checker
        if (!fileExists(inputFilePath)) {
            System.out.println("Input not found");
            return;
        }

        // Airport lookup file checker
        if (!fileExists(airportLookupFilePath)) {
            System.out.println("Airport lookup not found");
            return;
        }

        try {
            // Read input file and airport lookup file
            String inputContent = Files.readString(Paths.get(inputFilePath));
            Map<String, String[]> airportLookup = parseAirportLookup(airportLookupFilePath);

            // Process the itinerary content
            String outputContent = processItinerary(inputContent, airportLookup);

            // Write the result to the output file
            Files.writeString(Paths.get(outputFilePath), outputContent);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println("An error occurred while reading or writing files.");
        }
    }

    // Check if the file exists
    private static boolean fileExists(String path) {
        return Files.exists(Paths.get(path)) && Files.isRegularFile(Paths.get(path));
    }

    // Parse the airport lookup file
    private static Map<String, String[]> parseAirportLookup(String filePath) throws IOException {
        Map<String, String[]> lookup = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String header = reader.readLine();
            if (header == null) throw new IllegalArgumentException("Airport lookup malformed");

            String[] headers = header.split(",");
            int nameIndex = findColumn(headers, "name");
            int cityIndex = findColumn(headers, "municipality");
            int icaoIndex = findColumn(headers, "icao_code");
            int iataIndex = findColumn(headers, "iata_code");

            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",");
                if (columns.length < headers.length || columns[nameIndex].isEmpty() || columns[icaoIndex].isEmpty()) {
                    throw new IllegalArgumentException("Airport lookup malformed");
                }
                // Map both ICAO and IATA codes to airport name and city
                lookup.put(columns[iataIndex], new String[]{columns[nameIndex], columns[cityIndex]});
                lookup.put(columns[icaoIndex], new String[]{columns[nameIndex], columns[cityIndex]});
            }
        }
        return lookup;
    }

    private static int findColumn(String[] headers, String columnName) {
        for (int i = 0; i < headers.length; i++) {
            if (headers[i].trim().equalsIgnoreCase(columnName)) return i;
        }
        throw new IllegalArgumentException("Column " + columnName + " not found");
    }

    // Process the itinerary content
    private static String processItinerary(String input, Map<String, String[]> airportLookup) {
        input = replaceAirportCodes(input, airportLookup);
        input = replaceCityCodes(input, airportLookup);
        input = formatDatesAndTimes(input);
        input = trimBlankLines(input);
        return input;
    }

    // Replace airport codes with names
    private static String replaceAirportCodes(String input, Map<String, String[]> lookup) {
        // Handle IATA and ICAO codes for airport names
        input = input.replaceAll("#([A-Z]{3})", match -> {
            String code = match.group(1);
            return lookup.containsKey(code) ? lookup.get(code)[0] : "#" + code;
        });

        input = input.replaceAll("##([A-Z]{4})", match -> {
            String code = match.group(1);
            return lookup.containsKey(code) ? lookup.get(code)[0] : "##" + code;
        });

        return input;
    }

    // Replace airport codes with city names
    private static String replaceCityCodes(String input, Map<String, String[]> lookup) {
        // Handle IATA and ICAO codes for city names
        input = input.replaceAll("\\*#([A-Z]{3})", match -> {
            String code = match.group(1);
            return lookup.containsKey(code) ? lookup.get(code)[1] : "*#" + code;
        });

        input = input.replaceAll("\\*##([A-Z]{4})", match -> {
            String code = match.group(1);
            return lookup.containsKey(code) ? lookup.get(code)[1] : "*##" + code;
        });

        return input;
    }

    // Format dates and times
    private static String formatDatesAndTimes(String input) {
        input = input.replaceAll("D\\(([^)]+)\\)", match -> formatDate(match.group(1)));
        input = input.replaceAll("T12\\(([^)]+)\\)", match -> formatTime12(match.group(1)));
        input = input.replaceAll("T24\\(([^)]+)\\)", match -> formatTime24(match.group(1)));
        return input;
    }

    private static String formatDate(String isoDate) {
        try {
            LocalDate date = LocalDate.parse(isoDate, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        } catch (Exception e) {
            return "D(" + isoDate + ")";
        }
    }

    private static String formatTime12(String isoDateTime) {
        try {
            ZonedDateTime zdt = ZonedDateTime.parse(isoDateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return zdt.format(DateTimeFormatter.ofPattern("hh:mma (XXX)"));
        } catch (Exception e) {
            return "T12(" + isoDateTime + ")";
        }
    }

    private static String formatTime24(String isoDateTime) {
        try {
            ZonedDateTime zdt = ZonedDateTime.parse(isoDateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return zdt.format(DateTimeFormatter.ofPattern("HH:mm (XXX)"));
        } catch (Exception e) {
            return "T24(" + isoDateTime + ")";
        }
    }

    // Trim blank lines
    private static String trimBlankLines(String input) {
        return input.replaceAll("(?m)^(\\s*\\n){2,}", "\n\n");
    }
}
