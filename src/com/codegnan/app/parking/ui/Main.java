package com.codegnan.app.parking.ui;

import com.codegnan.app.parking.entity.ParkingEntry;
import com.codegnan.app.parking.service.ParkingService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

import static java.lang.System.in;
import static java.lang.System.out;

public class Main {

    private Scanner scanner = new Scanner(System.in);
    private ParkingService parkingService = new ParkingService();

    public Main() {
        boolean isLoaded = true;

        try {
            parkingService.loadData();
        } catch (IOException e) {
            out.println("Cannot load data: " + e.getMessage());
            out.println("Fix the file and start the program again.");
            isLoaded = false;
        }

        if (isLoaded) {
            boolean isRunning = true;

            while (isRunning) {
                showMenu();
                int choice = readNumber("Choice: ");

                if (choice == 1) {
                    recordEntry();
                } else if (choice == 2) {
                    viewSlots();
                } else if (choice == 3) {
                    recordExit();
                } else if (choice == 4) {
                    viewHistory();
                } else if (choice == 5) {
                    viewReports();
                } else if (choice == 0) {
                    isRunning = false;
                } else {
                    out.println("Invalid choice. Enter 0 to 5.");
                }
            }
            out.println("Goodbye.");
        }
    }

    private void showMenu() {
        out.println();
        out.println("PARKING MENU");
        out.println("1. Record vehicle entry");
        out.println("2. View five slots");
        out.println("3. Record vehicle exit");
        out.println("4. View entry history");
        out.println("5. View reports");
        out.println("0. Exit");
    }

    // Asks again until the user types a whole number.
    private int readNumber(String message) {
        int number = 0;
        boolean isValid = false;

        while (!isValid) {
            out.print(message);
            String text = scanner.nextLine().trim();

            if (parkingService.isNumber(text)) {
                number = Integer.parseInt(text);
                isValid = true;
            } else {
                out.println("Please enter a number.");
            }
        }
        return number;
    }

    private void recordEntry() {
        out.println();
        out.println("ENTRY DETAILS");
        out.print("Vehicle number: ");
        String enteredNumber = scanner.nextLine();

        if (!parkingService.isValidVehicleNumber(enteredNumber)) {
            out.println("Vehicle number is required and cannot contain | or line breaks.");
        } else {
            out.println("Vehicle type: 1 TwoWheeler or 2 FourWheeler");
            int typeChoice = readNumber("Type choice: ");

            if (typeChoice != 1 && typeChoice != 2) {
                out.println("Invalid vehicle type. Entry not saved.");
            } else {
                String vehicleNumber = parkingService.formatVehicleNumber(enteredNumber);

                if (parkingService.isVehicleParked(vehicleNumber)) {
                    out.println("Vehicle is already parked.");
                } else {
                    try {
                        ParkingEntry newEntry = parkingService.parkVehicle(vehicleNumber, typeChoice);

                        if (newEntry == null) {
                            out.println("Parking full.");
                        } else {
                            out.println("Entry " + newEntry.getId() + " saved. Slot: " + newEntry.getSlotNumber()
                                    + " | Status: " + newEntry.getStatus());
                        }
                    } catch (IOException e) {
                        out.println("Could not save: " + e.getMessage() + " (entry cancelled)");
                    }
                }
            }
        }
    }

    private void viewSlots() {
        out.println();
        out.println(Arrays.toString(parkingService.buildSlots()));
        out.println("(each number is the entry ID in that slot, 0 means the slot is free)");
    }

    private void recordExit() {
        out.println();
        out.println("EXIT DETAILS");
        boolean isDone = false;

        while (!isDone) {
            int entryId = readNumber("Entry ID (0 to go back): ");

            if (entryId == 0) {
                isDone = true;
            } else {
                ParkingEntry entry = parkingService.findEntryById(entryId);

                if (entry == null) {
                    out.println("Invalid entry ID. Try again.");
                } else {
                    isDone = true;

                    try {
                        boolean isExited = parkingService.recordExit(entry);

                        if (isExited) {
                            out.println("Exit saved. Status: " + entry.getStatus());
                            out.println("Slots: " + Arrays.toString(parkingService.buildSlots()));
                        } else {
                            out.println("Entry " + entryId + " has already exited.");
                        }
                    } catch (IOException e) {
                        out.println("Could not save: " + e.getMessage() + " (exit cancelled)");
                    }
                }
            }
        }
    }

    private void viewHistory() {
        ArrayList<ParkingEntry> entries = parkingService.getEntries();
        out.println();

        if (entries.size() == 0) {
            out.println("No records found");
        } else {
            out.println("ENTRY HISTORY");
            for (int index = 0; index < entries.size(); index++) {
                ParkingEntry entry = entries.get(index);

                // getVehicleType() runs the TwoWheeler or FourWheeler version (polymorphism)
                out.println("ID " + entry.getId() + " | " + entry.getVehicleNumber() + " | "
                        + entry.getVehicleType() + " | Slot " + entry.getSlotNumber() + " | " + entry.getStatus());
            }
        }
    }

    private void viewReports() {
        ArrayList<String> reportLines = parkingService.showReport();
        out.println();

        for (int index = 0; index < reportLines.size(); index++) {
            out.println(reportLines.get(index));
        }

        boolean isDone = false;
        while (!isDone) {
            int choice = readNumber("1. Save report  0. Back: ");

            if (choice == 1) {
                try {
                    parkingService.saveReport();
                    out.println("Report saved to data/report.txt");
                } catch (IOException e) {
                    out.println("Could not save report: " + e.getMessage());
                }
                isDone = true;
            } else if (choice == 0) {
                isDone = true;
            } else {
                out.println("Invalid choice. Enter 1 or 0.");
            }
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
