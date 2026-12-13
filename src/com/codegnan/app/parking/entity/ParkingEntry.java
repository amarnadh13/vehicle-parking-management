package com.codegnan.app.parking.entity;

public abstract class ParkingEntry {

    private int id;
    private String vehicleNumber;
    private int slotNumber;
    private ParkingStatus status;

    public ParkingEntry(int id, String vehicleNumber, int slotNumber, ParkingStatus status) {
        this.id = id;
        this.vehicleNumber = vehicleNumber;
        this.slotNumber = slotNumber;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public ParkingStatus getStatus() {
        return status;
    }

    // Only the status can change, and only from PARKED to EXITED.
    public boolean exit() {
        boolean isExited = false;

        if (status == ParkingStatus.PARKED) {
            status = ParkingStatus.EXITED;
            isExited = true;
        }
        return isExited;
    }

    // Used only when saving the file fails, to cancel the exit.
    public void undoExit() {
        status = ParkingStatus.PARKED;
    }

    public abstract String getVehicleType();

    public String toFileLine() {
        return id + "|" + vehicleNumber + "|" + getVehicleType() + "|" + slotNumber + "|" + status;
    }
}
