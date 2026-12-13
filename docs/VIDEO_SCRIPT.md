# Video Recording & Explanation Script
**Project:** Vehicle Parking Management System (Core Java Console Application)  
**Target Duration:** ~4 to 5 minutes  
**Recommended Tools:** Loom, OBS Studio, Clipchamp, or PowerPoint Screen Recording

---

## Pre-Recording Checklist (30 seconds before hitting Record)
1. Open the project in **IntelliJ IDEA** (or have a terminal ready inside `vehicle-parking-management`).
2. Delete or clear `data/entries.txt` (optional, if you want a clean live demo starting from Entry ID `1`), or keep 1–2 sample entries to show persistence.
3. Have **2 windows ready** to switch cleanly:
   - Your **Presentation (`Vehicle_Parking_Management_Presentation.pptx`)** for the intro/architecture overview (first ~60–90 seconds), OR start directly in IntelliJ showing `README.md`.
   - **IntelliJ IDEA** with `Main.java`, `ParkingService.java`, `FileManager.java`, and `ParkingEntry.java` open in tabs, plus the **Run Console** at the bottom.
4. Close unrelated notifications/tabs and speak clearly at a steady pace.

---

## Section 1: Introduction & Problem Statement (0:00 – 0:45)

**[On Screen: Title slide of PPT or `README.md` in IntelliJ]**

> "Hello everyone, my name is Guntur Amarnadh, and today I am presenting my Java project: the **Vehicle Parking Management System**.
>
> In small parking lots, tracking which slots are free, preventing duplicate vehicle entries, and maintaining an accurate record of parked versus exited vehicles manually can easily lead to confusion.
>
> To solve this, I built a Core Java console application that manages a **5-slot parking area**. A parking attendant can record vehicle entries for Two-Wheelers and Four-Wheelers, view real-time slot occupancy, process vehicle exits, inspect full entry history, and generate summary reports—all backed by persistent text-file storage so data is never lost when the program restarts."

---

## Section 2: Project Architecture & OOP Concepts (0:45 – 2:00)

**[On Screen: Architecture slide OR Project Explorer showing `entity`, `service`, `ui` packages]**

> "Let's look at the project structure. I designed the application using a clean **three-layer architecture** under `com.codegnan.app.parking`:
>
> 1. **First is the `entity` package**, which models the domain data:
>    - **[Click `ParkingStatus.java`]** `ParkingStatus` is an enum with two states: `PARKED` and `EXITED`.
>    - **[Click `ParkingEntry.java`]** `ParkingEntry` is an **abstract class** demonstrating **encapsulation** and **abstraction**. It keeps `id`, `vehicleNumber`, `slotNumber`, and `status` private, and controls status changes through `exit()` and `undoExit()`.
>    - **[Click `TwoWheelerEntry.java` & `FourWheelerEntry.java`]** `TwoWheelerEntry` and `FourWheelerEntry` extend `ParkingEntry` using **inheritance** and override `getVehicleType()`, demonstrating **polymorphism** when displaying or saving entries.
>
> 2. **Second is the `service` package**, where all business logic and file handling live:
>    - **[Click `ParkingService.java`]** `ParkingService` manages an `ArrayList<ParkingEntry>` for all historical records, a `HashSet<String>` for fast O(1) duplicate active-vehicle checking, and dynamically builds an `int[5]` array in `buildSlots()` where each element holds the active Entry ID or `0` if free.
>    - When `parkVehicle()` runs, it scans for the first `0` in `slots` to assign the **first free slot**. Both `parkVehicle()` and `recordExit()` also include **rollback safety**—if writing to disk fails, the in-memory change is undone so memory and disk never go out of sync.
>    - **[Click `FileManager.java`]** `FileManager` handles reading and writing `data/entries.txt` and `data/report.txt` using UTF-8 `BufferedReader` and `BufferedWriter` with try-with-resources. Notice that writes go to a `.tmp` file first and then atomically replace the target file with `Files.move()`. On startup, `loadEntries()` strictly validates every line—checking field counts, IDs, slots `1` to `5`, duplicate IDs, and duplicate parked slots or vehicles—and reports the exact line number if anything is invalid.
>
> 3. **Third is the `ui` package**:
>    - **[Click `Main.java`]** `Main` runs the console menu loop using `Scanner` and delegates all validation and business operations to `ParkingService`."

---

## Section 3: Live Console Demo (2:00 – 4:15)

**[On Screen: Click the green Run button in `Main.java` and expand the Console pane]**

> "Now let's run the application and walk through all features live."

**[Step 1 — Record First Entry]**
> "On startup, the menu shows options 1 through 5, and 0 to exit. Let's choose **1** to record a vehicle entry.
> I'll enter the vehicle number in lowercase—`ka01ab1234`—and choose type **1** for `TwoWheeler`.
> Notice the program automatically formats it to uppercase (`KA01AB1234`) and assigns **Slot 1** as `Entry 1 saved. Slot: 1 | Status: PARKED`."

**[Step 2 — Record Second Entry & Duplicate Check]**
> "Let's enter a Four-Wheeler now: option **1**, vehicle number `KA02CD5678`, type **2**. It gets **Slot 2**.
> What happens if the attendant tries to park `KA01AB1234` again while it's still inside? Let's choose **1**, type `KA01AB1234`, type **1**. The system immediately blocks it with: `Vehicle is already parked.`"

**[Step 3 — View Five Slots]**
> "Next, let's choose **2** to view the five slots. We see `[1, 2, 0, 0, 0]`, meaning Entry ID 1 is in Slot 1, Entry ID 2 is in Slot 2, and Slots 3, 4, and 5 are free."

**[Step 4 — Record Vehicle Exit & Re-exit Prevention]**
> "Now let's record an exit using option **3** and enter Entry ID **1**.
> It outputs `Exit saved. Status: EXITED` and immediately updates the slots to `[0, 2, 0, 0, 0]`.
> If someone tries to exit Entry ID **1** again, option **3** -> **1** cleanly handles it with: `Entry 1 has already exited.`"

**[Step 5 — View Entry History & Reports]**
> "Let's select **4** to view Entry History. Both records appear, showing Entry 1 as `EXITED` and Entry 2 as `PARKED`.
> Now let's select **5** to view Reports. It displays total slots (`5`), occupied slots (`1`), free slots (`4`), total recorded entries (`2`), exited entries (`1`), and active vehicle count (`1`). I'll press **1** to save this report to `data/report.txt`."

**[Step 6 — Persistence Across Restarts]**
> "Finally, let's press **0** to exit, and run `Main` one more time to verify persistence.
> **[Re-run `Main.java` and press `2`]**
> When I press **2**, `[0, 2, 0, 0, 0]` is restored right from `data/entries.txt`! Let's also open `data/entries.txt` and `data/report.txt` briefly to show the saved pipe-delimited records and report."

---

## Section 4: Conclusion & Future Scope (4:15 – 4:45)

**[On Screen: Closing slide of PPT or `README.md`]**

> "To wrap up, this project demonstrates clean object-oriented design in Java—encapsulation, inheritance, polymorphism, collections, input validation, and atomic file persistence—wrapped in a reliable console workflow.
>
> In the future, this architecture can easily be extended to add hourly fee calculation, configurable lot capacity, search/filter by vehicle number, or a database and web interface without changing the core service design.
>
> The complete source code and README are available in my GitHub repository. Thank you for watching!"

---

## How to Get Your Submission Links After Recording
1. **Video Explanation URL**: Upload your recorded `.mp4` to **Google Drive** (set sharing to *"Anyone with the link can view"*), **Loom**, or **YouTube** (Unlisted), and copy that link.
2. **PPT Link**: Upload `docs/Vehicle_Parking_Management_Presentation.pptx` to **Google Drive** / **Google Slides** (or **OneDrive**), set sharing to *"Anyone with the link can view"*, and copy the link.
3. **GitHub Repository Link**: Copy your GitHub repo URL (e.g., `https://github.com/<username>/vehicle-parking-management`).
