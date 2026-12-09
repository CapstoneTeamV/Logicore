package com.logicore.model;

import java.time.LocalDate;

public class LReceipt {
    private int rctId;
    private String rctCode;
    private LocalDate rctInputDate = LocalDate.now();
    private int rctQuantity;
    private LReceiptStatus status;
    private LItem item;
    private LTruck truck;
    private LLocation location;
    private LEmployee employee;

    public LReceipt() {
    }

    public LReceipt(int rctId, String rctCode, LocalDate rctInputDate, int rctQuantity,
                    LReceiptStatus status, LItem item, LTruck truck,
                    LLocation location, LEmployee employee) {
        this.rctId = rctId;
        setRctCode(rctCode);
        setRctInputDate(rctInputDate);
        this.rctQuantity = rctQuantity;
        this.status = status;
        this.item = item;
        this.truck = truck;
        this.location = location;
        this.employee = employee;
    }

    public int getRctId() {
        return rctId;
    }

    public void setRctId(int rctId) {
        this.rctId = rctId;
    }

    public String getRctCode() {
        return rctCode;
    }

    public void setRctCode(String rctCode) {
        if (rctCode == null || rctCode.trim().isEmpty()) {
            this.rctCode = "RCT" + System.currentTimeMillis();
        } else {
            this.rctCode = rctCode;
        }
    }

    public LocalDate getRctInputDate() {
        return rctInputDate;
    }

    public void setRctInputDate(LocalDate rctInputDate) {
        if (rctInputDate == null) {
            this.rctInputDate = LocalDate.now();
        } else {
            this.rctInputDate = rctInputDate;
        }
    }

    public int getRctQuantity() {
        return rctQuantity;
    }

    public void setRctQuantity(int rctQuantity) {
        this.rctQuantity = rctQuantity;
    }

    public LReceiptStatus getStatus() {
        return status;
    }

    public void setStatus(LReceiptStatus status) {
        this.status = status;
    }

    public LItem getItem() {
        return item;
    }

    public void setItem(LItem item) {
        this.item = item;
    }

    public LTruck getTruck() {
        return truck;
    }

    public void setTruck(LTruck truck) {
        this.truck = truck;
    }

    public LLocation getLocation() {
        return location;
    }

    public void setLocation(LLocation location) {
        this.location = location;
    }

    public LEmployee getEmployee() {
        return employee;
    }

    public void setEmployee(LEmployee employee) {
        this.employee = employee;
    }

    /** Δέχεται απευθείας και User (συμψηφισμός με LEmployee). */
    public void setUser(User user) {
        this.employee = LEmployee.fromUser(user);
    }

    public int getRctStatusId() {
        return status != null ? status.getRStatusId() : 0;
    }

    public int getRctItemId() {
        return item != null ? item.getItemId() : 0;
    }

    public int getRctTruckId() {
        return truck != null ? truck.getTrkId() : 0;
    }

    public int getRctLocId() {
        return location != null ? location.getLocId() : 0;
    }

    public int getRctEmpId() {
        return employee != null ? employee.getEmpId() : 0;
    }

    @Override
    public String toString() {
        return "LReceipt{rctId=" + rctId
                + ", rctCode='" + rctCode + "'"
                + ", rctInputDate=" + rctInputDate
                + ", rctQuantity=" + rctQuantity
                + ", status=" + status
                + ", item=" + item
                + ", truck=" + truck
                + ", location=" + location
                + ", employee=" + employee + '}';
    }
}
