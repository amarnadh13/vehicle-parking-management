package com.codegnan.app.parking.service;

import com.codegnan.app.parking.entity.FourWheelerEntry;
import com.codegnan.app.parking.entity.ParkingEntry;
import com.codegnan.app.parking.entity.ParkingStatus;
import com.codegnan.app.parking.entity.TwoWheelerEntry;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

public class FileManager {

    private Path dataFolder = Path.of("data");
    private Path entriesFile = Path.of("data", "entries.txt");
    private Path entriesTempFile = Path.of("data", "entries.txt.tmp");
    private Path reportFile = Path.of("data", "report.txt");
    private Path reportTempFile = Path.of("data", "report.txt.tmp");

    // Reads data/entries.txt. The records are accepted only when every line is valid.
    public ArrayList<ParkingEntry> loadEntries() throws IOException {
        ArrayList<ParkingEntry> loadedEntries = new ArrayList<>();
        Files.createDirectories(dataFolder);

        if (Files.exists(entriesFile)) {
            HashSet<Integer> usedIds = new HashSet<>();
            HashSet<Integer> parkedSlots = new HashSet<>();
            HashSet<String> parkedNumbers = new HashSet<>();

            try (BufferedReader reader = Files.newBufferedReader(entriesFile, StandardCharsets.UTF_8)) {
                String line = reader.readLine();
                int lineNumber = 1;

                while (line != null) {
                    if (line.trim().length() > 0) {
                        ParkingEntry entry = readEntry(line, lineNumber);

                        if (!usedIds.add(entry.getId())) {
                            throw lineError(lineNumber, "duplicate ID " + entry.getId());
                        }

                        if (entry.getStatus() == ParkingStatus.PARKED) {
                            if (!parkedSlots.add(entry.getSlotNumber())) {
                                throw lineError(lineNumber, "slot " + entry.getSlotNumber() + " is used by two PARKED entries");
                            }
                            if (!parkedNumbers.add(entry.getVehicleNumber())) {
                                throw lineError(lineNumber, "vehicle " + entry.getVehicleNumber() + " is PARKED twice");
                            }
                        }
                        loadedEntries.add(entry);
                    }
                    line = reader.readLine();
                    lineNumber++;
                }
            } catch (MalformedInputException e) {
                throw new IOException("entries.txt is not valid UTF-8 text");
            }
        }
        return loadedEntries;
    }

    // Checks one line and creates the matching subclass object.
    private ParkingEntry readEntry(String line, int lineNumber) throws IOException {
        String[] fields = line.split("\\|", -1);

        if (fields.length != 5) {
            throw lineError(lineNumber, "expected 5 fields but found " + fields.length);
        }

        String idText = fields[0].trim();
        String slotText = fields[3].trim();
        if (!isNumber(idText) || !isNumber(slotText)) {
            throw lineError(lineNumber, "ID and slot must be numbers");
        }

        int id = Integer.parseInt(idText);
        int slotNumber = Integer.parseInt(slotText);
        if (id < 1) {
            throw lineError(lineNumber, "ID must be positive");
        }
        if (slotNumber < 1 || slotNumber > 5) {
            throw lineError(lineNumber, "slot must be from 1 to 5");
        }

        String vehicleNumber = fields[1].trim().toUpperCase(Locale.ROOT);
        if (vehicleNumber.length() == 0) {
            throw lineError(lineNumber, "vehicle number is required");
        }

        ParkingStatus status;
        if (fields[4].trim().equals("PARKED")) {
            status = ParkingStatus.PARKED;
        } else if (fields[4].trim().equals("EXITED")) {
            status = ParkingStatus.EXITED;
        } else {
            throw lineError(lineNumber, "status must be PARKED or EXITED");
        }

        ParkingEntry entry;
        if (fields[2].trim().equals("TwoWheeler")) {
            entry = new TwoWheelerEntry(id, vehicleNumber, slotNumber, status);
        } else if (fields[2].trim().equals("FourWheeler")) {
            entry = new FourWheelerEntry(id, vehicleNumber, slotNumber, status);
        } else {
            throw lineError(lineNumber, "type must be TwoWheeler or FourWheeler");
        }
        return entry;
    }

    // Writes a temporary file first, closes it, then replaces entries.txt.
    public void saveEntries(ArrayList<ParkingEntry> entries) throws IOException {
        Files.createDirectories(dataFolder);

        try (BufferedWriter writer = Files.newBufferedWriter(entriesTempFile, StandardCharsets.UTF_8)) {
            for (int index = 0; index < entries.size(); index++) {
                writer.write(entries.get(index).toFileLine());
                writer.newLine();
            }
        }
        Files.move(entriesTempFile, entriesFile, StandardCopyOption.REPLACE_EXISTING);
    }

    // report.txt is only written. It is never loaded as project data.
    public void saveReport(ArrayList<String> reportLines) throws IOException {
        Files.createDirectories(dataFolder);

        try (BufferedWriter writer = Files.newBufferedWriter(reportTempFile, StandardCharsets.UTF_8)) {
            for (int index = 0; index < reportLines.size(); index++) {
                writer.write(reportLines.get(index));
                writer.newLine();
            }
        }
        Files.move(reportTempFile, reportFile, StandardCopyOption.REPLACE_EXISTING);
    }

    private IOException lineError(int lineNumber, String message) {
        return new IOException("entries.txt, line " + lineNumber + ": " + message);
    }

    private boolean isNumber(String text) {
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
}
