# Vehicle Parking Management System

A layered Java **console application** that manages a 5-slot vehicle parking area with persistent file storage, automatic first-free-slot allocation, duplicate active-vehicle prevention, and summary reporting.

Built using core Java OOP principles and clean 3-layer separation (`entity`, `service`, `ui`) without external runtime dependencies.

---

## Table of Contents
- [Features](#features)
- [Architecture & Package Structure](#architecture--package-structure)
- [Java & OOP Concepts Used](#java--oop-concepts-used)
- [Data Persistence & Validation](#data-persistence--validation)
- [Console Menu](#console-menu)
- [How to Run](#how-to-run)
- [Sample Session](#sample-session)
- [Documentation & Presentation](#documentation--presentation)

---

## Features
- **Vehicle Entry & Slot Allocation**: Records `TwoWheeler` or `FourWheeler` entries and automatically assigns the **first available slot** (slots `1` to `5`).
- **Duplicate Active Parking Prevention**: Normalizes vehicle numbers (`ka01ab1234` → `KA01AB1234`) and rejects vehicles that are currently `PARKED`.
- **Capacity Handling**: Displays `Parking full.` when all 5 slots are occupied.
- **Safe Vehicle Exit**: Marks a parked entry as `EXITED` by entry ID, frees the slot immediately, and prevents exiting the same entry twice.
- **Live Slot View**: Displays the 5 parking slots as an `int[5]` array (e.g., `[1, 2, 0, 0, 0]`, where each number is the parked entry ID and `0` indicates a free slot).
- **Entry History**: Lists all historical and active entries (`ID`, vehicle number, vehicle type, slot, and status).
- **Reports & Export**: Summarizes total, occupied, and free slots alongside total, exited, and active entry counts, with an option to export to `data/report.txt`.
- **Crash-Safe File Persistence**: Saves records to `data/entries.txt` and reloads them automatically on startup.

---

## Architecture & Package Structure

The codebase follows a three-layer architecture:
- **`ui`** (`Main`) — Handles console menus, user prompts, and input validation.
- **`service`** (`ParkingService`, `FileManager`) — Manages slot allocation, active vehicle tracking, rollback on save failure, reporting, and UTF-8 file I/O.
- **`entity`** (`ParkingEntry`, `TwoWheelerEntry`, `FourWheelerEntry`, `ParkingStatus`) — Models domain objects, status transitions, and serialization lines.

```text
vehicle-parking-management
├── src/com/codegnan/app/parking
│   ├── entity
│   │   ├── ParkingStatus.java        # Enum: PARKED, EXITED
│   │   ├── ParkingEntry.java         # Abstract base class (id, vehicleNumber, slotNumber, status)
│   │   ├── TwoWheelerEntry.java      # Subclass returning "TwoWheeler"
│   │   └── FourWheelerEntry.java     # Subclass returning "FourWheeler"
│   ├── service
│   │   ├── ParkingService.java       # Core business logic: parkVehicle(), buildSlots(), recordExit(), showReport()
│   │   └── FileManager.java          # Atomic UTF-8 text persistence for entries.txt and report.txt
│   └── ui
│       └── Main.java                 # Console menu and Scanner-based interaction loop
├── docs
│   ├── Vehicle_Parking_Management_Presentation.pptx   # Project presentation slides
│   └── VIDEO_SCRIPT.md                                # Video walkthrough & explanation script
├── data
│   └── .gitkeep                      # Runtime data/entries.txt and data/report.txt are stored here
├── .gitignore
└── README.md
```

---

## Java & OOP Concepts Used

| Concept | Implementation |
| --- | --- |
| **Encapsulation** | Private fields with controlled getters and state-transition methods (`exit()`, `undoExit()`) in `ParkingEntry` |
| **Abstraction & Inheritance** | `ParkingEntry` is `abstract`; `TwoWheelerEntry` and `FourWheelerEntry` extend it |
| **Polymorphism** | `entry.getVehicleType()` resolves dynamically to `TwoWheeler` or `FourWheeler` at runtime |
| **Composition** | `ParkingService` composes `FileManager`, `ArrayList<ParkingEntry>`, and `HashSet<String>` |
| **Arrays** | Fixed `int[5]` array built dynamically from active `PARKED` entries via `buildSlots()` |
| **Collections** | `ArrayList<ParkingEntry>` for full history; `HashSet<String>` for O(1) duplicate active-vehicle lookup |
| **File Handling & Safety** | `BufferedReader` / `BufferedWriter` (`UTF-8`) with try-with-resources, `.tmp` staging + `Files.move(..., REPLACE_EXISTING)`, and in-memory rollback on `IOException` |

---

## Data Persistence & Validation

Records in `data/entries.txt` use a pipe-delimited format (`id|vehicleNumber|type|slotNumber|status`):

```text
1|KA01AB1234|TwoWheeler|1|PARKED
2|KA02CD5678|FourWheeler|2|PARKED
3|KA03EF9012|TwoWheeler|3|EXITED
```

On startup, `FileManager.loadEntries()` strictly validates:
- UTF-8 encoding and 5-field structure per line
- Positive numeric IDs (`1`–`9` digits) and slot numbers (`1`–`5`)
- Valid vehicle types (`TwoWheeler` / `FourWheeler`) and statuses (`PARKED` / `EXITED`)
- No duplicate IDs, no two `PARKED` entries sharing a slot, and no duplicate `PARKED` vehicle numbers

If an invalid line is found, the application reports the exact file name and line number and stops safely before corrupting state.

---

## Console Menu

```text
PARKING MENU
1. Record vehicle entry
2. View five slots
3. Record vehicle exit
4. View entry history
5. View reports
0. Exit
```

---

## How to Run

### Option 1: IntelliJ IDEA (JDK 21+)
1. Open the project folder in IntelliJ IDEA (`File` > `Open`).
2. Ensure `src` is marked as **Sources Root** (right-click `src` > `Mark Directory as` > `Sources Root`) and a JDK 21+ SDK is configured.
3. Open `Main.java` in `com.codegnan.app.parking.ui` and click **Run**.
4. Data files (`data/entries.txt` and `data/report.txt`) are automatically created in the working directory's `data/` folder.

### Option 2: Command Line (JDK 21 or newer)
Run these commands from inside the `vehicle-parking-management` project root:

**Windows (PowerShell):**
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
javac -d out src/com/codegnan/app/parking/entity/*.java src/com/codegnan/app/parking/service/*.java src/com/codegnan/app/parking/ui/*.java
java -cp out com.codegnan.app.parking.ui.Main
```

**macOS / Linux:**
```bash
mkdir -p out
javac -d out src/com/codegnan/app/parking/entity/*.java src/com/codegnan/app/parking/service/*.java src/com/codegnan/app/parking/ui/*.java
java -cp out com.codegnan.app.parking.ui.Main
```

---

## Sample Session

```text
ENTRY DETAILS
Vehicle number: ka01ab1234
Vehicle type: 1 TwoWheeler or 2 FourWheeler
Type choice: 1
Entry 1 saved. Slot: 1 | Status: PARKED

Choice: 2
[1, 0, 0, 0, 0]
(each number is the entry ID in that slot, 0 means the slot is free)

ENTRY DETAILS
Vehicle number: KA01AB1234
Vehicle type: 1 TwoWheeler or 2 FourWheeler
Type choice: 1
Vehicle is already parked.

EXIT DETAILS
Entry ID (0 to go back): 1
Exit saved. Status: EXITED
Slots: [0, 0, 0, 0, 0]
```

---

## Documentation & Presentation
- **Presentation**: [`docs/Vehicle_Parking_Management_Presentation.pptx`](docs/Vehicle_Parking_Management_Presentation.pptx)
- **Video Walkthrough Script**: [`docs/VIDEO_SCRIPT.md`](docs/VIDEO_SCRIPT.md)
