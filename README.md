# Itinerary Prettifier

This command-line tool is designed to prettify flight itineraries by converting raw data into a more human-readable format. The tool processes text-based itinerary files, replacing airport codes with airport names, formatting dates and times, and cleaning up the text to make it more user-friendly.

## Problem Overview

The tool is built for "Anywhere Holidays," a new online travel agency that requires a short-term solution for converting administrator-friendly flight itineraries into customer-friendly formats. The tool will help back-office administrators save time by converting raw flight itineraries into a more readable format before sharing them with customers.

## Features

1. **Airport Code Lookup:**
   - Converts IATA (`#LAX`) and ICAO (`##EGLL`) airport codes into airport names.
   - Supports lookup using a CSV file with columns: `name`, `iso_country`, `municipality`, `icao_code`, `iata_code`, and `coordinates`.

2. **Date and Time Formatting:**
   - Converts ISO 8601 date/time to a customer-friendly format:
     - `D(2007-04-05T12:30−02:00)` → `05 Apr 2007`
     - `T12(2007-04-05T12:30−02:00)` → `12:30PM (-02:00)`
     - `T24(2007-04-05T12:30−02:00)` → `12:30 (-02:00)`
   - Handles time zone offsets, including converting "Z" to "(+00:00)".

3. **Whitespace Cleanup:**
   - Replaces vertical whitespace characters (`\v`, `\f`, `\r`) with newline characters (`\n`).
   - Ensures there are no consecutive blank lines in the output.

4. **Error Handling:**
   - Validates input arguments and ensures proper handling of file errors (e.g., missing files or malformed data).

### Command Line Arguments

The tool accepts three arguments:
1. **Input File**: A text file containing raw itinerary data.
2. **Output File**: The file where the prettified output will be saved.
3. **Airport Lookup File**: A CSV file containing airport information, used for converting airport codes to names.

## Usage

**Step 1**: Compile using "javac Prettifier_file.java"
**Step 2**: java Prettifier_file.java ./input.txt ./output.txt ./airport-lookup.csv
