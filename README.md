# Science Fair Table Assignment Tool

A Java-based standalone application for automatically assigning science fair projects to table slots based on requirements and compatibility scoring.

## Features

**Smart Assignment Algorithm**: Assigns projects to table slots in numerical order by ProjectID and category from Input CSV #2, from SR-ANIM through JR-PROD, *except* when a table slot is left empty because it is:
   1. marked as reserved in Input CSV #1, OR
   2. even-numbered within its row AND the next project to assign is a team project, in order to subsequently assign that team project to a full table (in the current row, or the next row if the current row is full), OR
   3. the next project to assign will be the first in its category, except when starting a new row (table slot 1)

- **Dual Interface**: 
  - GUI mode for easy file selection
  - Command-line mode for automated processing

- **Persistent Input File Paths**: Remembers the last-used Table Slots and Projects CSV paths and **reloads them automatically** when the GUI opens (after you have chosen files once via Browse). The "Use Previous Input Files" button re-applies the same paths if you change them during a session.

- **Center aisle layout**: Optional split hall with a pivot row, auto-detect from row count, two-column HTML output, and snake flow that continues across the aisle (see below).

- **Cross-Platform**: Runs on macOS 26+, Windows, and Linux with Java 11+

## Center aisle layout

Many halls place rows on **two sides** of a **center aisle**. The main assignment GUI (`--gui`, `ScienceFairAssignmentGui`) supports this without changing the core assignment rules (reserved slots, team tables, category spacing).

### Pivot row

- **Center aisle pivot row** = the last row on the **left** side before projects cross the aisle.
- Set **`0`** to disable the aisle layout (single column, rows 1, 2, 3… downward as before).
- **Auto-detect split from row count** reads the Table Slots CSV and sets pivot to `(totalRows + 1) / 2` (left side gets the extra row when the count is odd), e.g. 6 rows → pivot **3** (3 left / 3 right), 7 rows → pivot **4** (4 left / 3 right).

### How assignment and HTML relate

| Step | Behavior |
|------|----------|
| Assignment order | Left rows `1 … pivot`, then right rows `pivot+1 … max` in **ascending** row number |
| Right column on screen | Rendered **top-down** as **N, N−1, …** (e.g. 6, 5, 4), so ascending assignment fills the right stack **bottom to top** |
| Snake direction | Alternates by row on the left; after crossing the aisle, the first right-side row is **left-to-right** from the aisle so project/table numbering continues naturally (e.g. P144 at the aisle on row 4, then P157 on row 5 slot 1) |
| Table numbers (T###) | Follow the same traversal order as assignment |

```
Left column (top→bottom)     Center aisle     Right column (top→bottom on page)
  Row 1  ──snake──►            │                Row 6  ◄── (display order)
  Row 2  ◄──snake──            │                Row 5
  Row 3  ──snake──►            │                Row 4  ◄── (pivot+1 at bottom)
  … through pivot              │                (assignment fills 4,5,6 then shows 6,5,4)
```

### Output files

- **`output_normal_view.html`**: Screen layout (two-column hall when pivot &gt; 0); stats include **Row Count** with Total Projects, Team Projects, and Table Count.
- **`output_printer_friendly.html`**: Portrait print layout generated alongside the normal view. Center-aisle halls use **4 pages** (left upper/lower, right upper/lower) with per-page scaling so each side fits without manual zoom. Open in the browser and print (portrait). Single-column halls use 2 pages. Each side’s rows are split for upper/lower pages with **ceil(n/2)** rows on the upper page and the rest on the lower (e.g. 17 rows → “Rows 1–9” and “Rows 10–17”), not a fixed count of 9. Row-grouping spacing from the GUI matches the normal view.
- **`output.csv`**: Rows appear in **assignment slot order** (the order the algorithm walks table slots), not necessarily top-to-bottom visual row order on the right side.

### Row grouping

Optional **Row Grouping** tightens vertical spacing between listed rows. Grouping applies per column sequence; rows on opposite sides of the aisle cannot be grouped into one visual pair across the aisle.

## Application entry points

After `mvn package`, run from the project directory (JAR path: `target/science-fair-table-assignment.jar`).

| Mode | Command | Aisle pivot |
|------|---------|-------------|
| **Main assignment GUI** (default) | `java -jar target/science-fair-table-assignment.jar` or `… --gui` | Pivot field + auto-detect; saved in preferences |
| Interactive CLI | `java -jar target/science-fair-table-assignment.jar --cli` | Depends on CLI flow |
| HTML from existing CSV | `java -jar target/science-fair-table-assignment.jar --html` | Uses **saved** `aislePivotRow` from the last main GUI run |
| Batch file paths | `java -jar target/science-fair-table-assignment.jar tables.csv projects.csv output.csv` | **Aisle disabled** (no pivot in this mode) |
| Legacy `AssignmentGui` | Not the primary launcher | Use the JAR default / `--gui` |

Run **`mvn test`** to execute unit tests including aisle traversal and a sample boundary check (pivot 4, P144 / P157).

## Requirements

- Java 11 or higher
- CSV files with project and table data

## Installation

1. Ensure Java 11+ is installed on your system
2. Download the `science-fair-table-assignment.jar` file
3. No additional installation required

## Quick start (Windows / Linux / macOS)

```powershell
cd C:\ScienceFair
mvn package
java -jar target/science-fair-table-assignment.jar
```

The assignment GUI opens with no arguments. Output (`output.csv`, `output_normal_view.html`, `output_printer_friendly.html`) is created next to the JAR when you run an assignment.

Sample inputs: `data/SampleInputCSV1_test2.csv` (table slots), `data/SampleInputCSV2.csv` (projects).

## Usage
## macOS Tips & Optimization

### Terminal Usage
On macOS, use the built-in Terminal app (found in Applications > Utilities). The default shell is Zsh, which supports tab-completion and works well with the CLI mode:

```zsh
java -jar science-fair-table-assignment.jar --cli
```

If you prefer Bash, you can switch shells, but Zsh is recommended for best compatibility.

### GUI Experience
The GUI modes (`--gui` and `--html`) use native file dialogs and should look modern on macOS. Output files default to your Desktop for convenience.

### Running the App
- Double-clicking the JAR file will launch the GUI (if Java is installed and associated with JARs).
- For CLI mode, always use Terminal for best tab-completion and input experience.

### Troubleshooting on macOS
- If you see a security warning, right-click the JAR and choose "Open" to bypass Gatekeeper.
- If Java is not found, install it from [Oracle](https://www.oracle.com/java/technologies/downloads/) or use [Homebrew](https://brew.sh/) with `brew install --cask temurin`.
- If tab-completion does not work, make sure you are not in a "dumb" terminal (avoid running in VS Code's integrated terminal for CLI mode).

## How to Run

The executable JAR uses `ScienceFairLauncher` as its entry point. All modes below use the same JAR built by `mvn package`.

### 1. Assignment GUI (default)

```powershell
java -jar target/science-fair-table-assignment.jar
```

Same as `--gui`. Select Table Slots and Projects CSV files, set aisle pivot if needed, then **Run**. Output folder is next to the JAR.

### 2. Interactive CLI

```powershell
java -jar target/science-fair-table-assignment.jar --cli
```

Follow the prompts (tab-completion works best in a full terminal, not all IDE terminals).

### 3. HTML Generator GUI

```powershell
java -jar target/science-fair-table-assignment.jar --html
```

Pick an existing `output.csv`; writes `output_from_csv_conversion.html` beside it. Aisle layout uses the pivot saved from the last assignment GUI run.

### 4. Three file paths (no GUI)

```powershell
java -jar target/science-fair-table-assignment.jar data/SampleInputCSV1_test2.csv data/SampleInputCSV2.csv data/my_output.csv
```

Writes CSV and HTML; center aisle is **off** in this mode unless you extend the CLI.

### 5. Batch mode (not implemented)

```powershell
java -jar target/science-fair-table-assignment.jar --batch
```

## CSV File Formats

### Projects CSV Format

Required headers (in any order):
```
projectId,projectName,studentName,category,grade,requiresElectricity,requiresWater,specialRequirements,estimatedSpace
```

**Field Descriptions:**
- `projectId`: Unique identifier for the project
- `projectName`: Name of the science fair project
- `studentName`: Name of the student
- `category`: Project category (e.g., Biology, Chemistry, Physics, Engineering, Earth Science)
- `grade`: Student grade level (K, 1, 2, 3, ..., 12)
- `requiresElectricity`: true/false or yes/no or 1/0
- `requiresWater`: true/false or yes/no or 1/0
- `specialRequirements`: Any special needs (text, can be empty)
- `estimatedSpace`: Required space in square feet (number)

### Tables CSV Format

Required headers (in any order):
```
tableId,location,capacity,hasElectricity,hasWater,category,gradeRange,isAccessible,notes
```

**Field Descriptions:**
- `tableId`: Unique identifier for the table
- `location`: Physical location description
- `capacity`: Available space in square feet (number)
- `hasElectricity`: true/false or yes/no or 1/0
- `hasWater`: true/false or yes/no or 1/0
- `category`: Preferred project category (can be empty for general use)
- `gradeRange`: Preferred grade range (e.g., "K-2", "3-5", "6-8", "9-12", can be empty)
- `isAccessible`: Wheelchair accessible true/false or yes/no or 1/0
- `notes`: Additional information (text, can be empty)

### Output CSV Format

The tool generates an output CSV with these columns:
```
tableId,projectId,studentName,projectName,category,assignmentReason,compatibilityScore
```

- Tables with assigned projects will have all fields filled
- Unassigned tables will have empty project fields
- `assignmentReason` explains why the assignment was made
- `compatibilityScore` indicates the quality of the match (higher = better)

## Assignment Algorithm

The algorithm prioritizes assignments based on:

1. **Project Priority:**
   - Projects with special requirements (electricity/water) first
   - Larger space requirements next
   - Younger grades first (better table access)

2. **Table Compatibility:**
   - Must meet space requirements
   - Must provide required utilities (electricity/water)
   - Bonus points for category matching
   - Bonus points for appropriate grade range
   - Efficiency scoring for space utilization

3. **Assignment Process:**
   - Each project assigned to best available table
   - Tables marked as unavailable after assignment
   - Remaining tables marked as unassigned

## Sample Files

The project includes sample CSV files to demonstrate the format:
- `sample_projects.csv`: Example project data with 15 projects
- `sample_tables.csv`: Example table data with 20 tables

## Building from Source

If you want to build the application yourself:

```bash
# Clone or download the source code
cd ScienceFair

# Build with Maven
mvn clean package

# The executable JAR will be created in target/science-fair-table-assignment.jar
# Run: java -jar target/science-fair-table-assignment.jar
```

## Troubleshooting

### Java Not Found
- Ensure Java 11+ is installed
- Check that `java` command is in your system PATH
- On macOS, you may need to install Java from Oracle or use OpenJDK

### File Not Found Errors
- Verify CSV file paths are correct
- Ensure CSV files have the required headers
- Check file permissions

### Assignment Issues
- Verify CSV data is properly formatted
- Check that table capacities can accommodate project space needs
- Ensure tables with required utilities exist for projects that need them

### CSV Format Issues
- Use commas as separators
- Include header row with exact column names
- Use quotes around text containing commas
- Boolean fields accept: true/false, yes/no, 1/0

## License

This project is provided as-is for educational and organizational use.

## Version

1.0.0 - Initial release