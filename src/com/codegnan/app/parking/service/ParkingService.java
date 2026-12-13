package com.codegnan.app.parking.service;

import com.codegnan.app.parking.entity.FourWheelerEntry;
import com.codegnan.app.parking.entity.ParkingEntry;
import com.codegnan.app.parking.entity.ParkingStatus;
import com.codegnan.app.parking.entity.TwoWheelerEntry;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

public class ParkingService {

    private FileManager fileManager = new FileManager();
    private ArrayList<ParkingEntry> entries = new ArrayList<>();
    private HashSet<String> activeVehicles = new HashSet<>();
    private int nextId = 1;

    // Reads the saved records. Throws IOException when the file is invalid or unreadable.
    public void loadData() throws IOException {
        ArrayList<ParkingEntry> loadedEntries = fileManager.loadEntries();

        entries = loadedEntries;

        int largestId = 0;
        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).getId() > largestId) {
                largestId = entries.get(index).getId();
            }
        }
        nextId = largestId + 1;

        rebuildActiveVehicles();
    }

    public boolean isNumber(String text) {
        boolean isNumber = true;

        if (text.length() == 0 || text.length() > 9) {
            isNumber = false;
        }

        for (int index = 0; index < text.length(); index++) {
            if (text.charAt(index) < '0' || text.charAt(index) > '9') {
                isNumber = false;
                break;
            }
        }
        return isNumber;
    }

    public boolean isValidVehicleNumber(String text) {
        boolean isValid = true;

        if (text.trim().length() == 0) {
            isValid = false;
        } else if (text.contains("|") || text.contains("\n") || text.contains("\r")) {
            isValid = false;
        }
        return isValid;
    }

    public String formatVehicleNumber(String text) {
        return text.trim().toUpperCase(Locale.ROOT);
    }

    public boolean isVehicleParked(String vehicleNumber) {
        return activeVehicles.contains(vehicleNumber);
    }

    // int[5]: each position holds the ID of a PARKED entry, or 0 when the slot is empty.
    public int[] buildSlots() {
        int[] slots = new int[5];

        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).getStatus() == ParkingStatus.PARKED) {
                slots[entries.get(index).getSlotNumber() - 1] = entries.get(index).getId();
            }
        }
        return slots;
    }

    private void rebuildActiveVehicles() {
        activeVehicles.clear();

        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).getStatus() == ParkingStatus.PARKED) {
                activeVehicles.add(entries.get(index).getVehicleNumber());
            }
        }
    }

    // typeChoice: 1 = TwoWheeler, 2 = FourWheeler. Returns null when the parking is full.
    public ParkingEntry parkVehicle(String vehicleNumber, int typeChoice) throws IOException {
        ParkingEntry newEntry = null;

        int[] slots = buildSlots();
        int freeIndex = -1;
        for (int index = 0; index < slots.length; index++) {
            if (slots[index] == 0) {
                freeIndex = index;
                break;
            }
        }

        if (freeIndex != -1) {
            int slotNumber = freeIndex + 1;

            if (typeChoice == 1) {
                newEntry = new TwoWheelerEntry(nextId, vehicleNumber, slotNumber, ParkingStatus.PARKED);
            } else if (typeChoice == 2) {
                newEntry = new FourWheelerEntry(nextId, vehicleNumber, slotNumber, ParkingStatus.PARKED);
            }
        }

        if (newEntry != null) {
            entries.add(newEntry);

            try {
                fileManager.saveEntries(entries);
            } catch (IOException e) {
                entries.remove(newEntry);
                throw e;
            }

            nextId++;
            rebuildActiveVehicles();
        }
        return newEntry;
    }

    public ParkingEntry findEntryById(int id) {
        ParkingEntry foundEntry = null;

        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).getId() == id) {
                foundEntry = entries.get(index);
                break;
            }
        }
        return foundEntry;
    }

    // Returns false when the entry has already exited.
    public boolean recordExit(ParkingEntry entry) throws IOException {
        boolean isExited = entry.exit();

        if (isExited) {
            try {
                fileManager.saveEntries(entries);
            } catch (IOException e) {
                entry.undoExit();
                throw e;
            }
            rebuildActiveVehicles();
        }
        return isExited;
    }

    public ArrayList<ParkingEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    public ArrayList<String> showReport() {
        int[] slots = buildSlots();
        int occupiedSlots = 0;
        for (int index = 0; index < slots.length; index++) {
            if (slots[index] != 0) {
                occupiedSlots++;
            }
        }

        int exitedEntries = 0;
        for (int index = 0; index < entries.size(); index++) {
            if (entries.get(index).getStatus() == ParkingStatus.EXITED) {
                exitedEntries++;
            }
        }

        ArrayList<String> reportLines = new ArrayList<>();
        reportLines.add("PARKING REPORT");
        reportLines.add("Total slots: 5");
        reportLines.add("Occupied slots: " + occupiedSlots);
        reportLines.add("Free slots: " + (5 - occupiedSlots));
        reportLines.add("Total recorded entries: " + entries.size());
        reportLines.add("Exited entries: " + exitedEntries);
        reportLines.add("Active vehicle count: " + activeVehicles.size());
        return reportLines;
    }

    public void saveReport() throws IOException {
        fileManager.saveReport(showReport());
    }
}
