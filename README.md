# Itinerary Prettifier

This Java program processes an itinerary file and formats it by replacing specific patterns (dates, times, airport codes) with more readable formats. It performs the following transformations:

1. Converts date/time strings into user-friendly formats.
2. Resolves airport codes into full airport names.
3. Handles special whitespace characters and ensures consistent spacing.

## Features
- **Date Formatting**: Converts ISO 8601 formatted date into a more readable format (e.g., `2024-11-27T14:30Z` becomes `27 Nov 2024`).
- **Time Formatting**: Converts ISO 8601 time into either 12-hour or 24-hour formats (e.g., `14:30Z` becomes `02:30PM +00:00` for 12-hour format).
- **Airport Lookup**: Resolves ICAO/IATA codes into full airport names (e.g., `*#JFK` becomes `John F. Kennedy International Airport`).
- **Whitespace Management**: Converts any excess whitespace or vertical whitespace into standard spaces or newlines.

## Requirements
- Java 8 or later

## Input
The program processes three input files:
1. **Input File**: The file containing the itinerary data to be formatted.
2. **Output File**: The file where the formatted itinerary will be saved.
3. **Lookup File**: A CSV file containing airport codes and their corresponding names. The lookup file must have columns for `name`, `icao_code`, and `iata_code` in that order.

## How to Use

### Command Line
To run the program, use the following command:

```bash
java itinerary.Prettifier_file <input_file> <output_file> <lookup_file>
