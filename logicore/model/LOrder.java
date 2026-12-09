package com.logicore.model;

import java.time.LocalDate;

public class LOrder {
    private int ordId;
    private String ordCode;
    private LocalDate ordOutputDate = LocalDate.now();
    private int ordQuantity;
    private LOrderStatus status;
    private LItem item;
    private LTruck truck;
    private LLocation location;
    private LEmployee employee;

    public LOrder() {
    }

    public LOrder(int ordId, String ordCode, LocalDate ordOutputDate, int ordQuantity,
                  LOrderStatus status, LItem item, LTruck truck,
                  LLocation location, LEmployee employee) {
        this.ordId = ordId;
        setOrdCode(ordCode);
        setOrdOutputDate(ordOutputDate);
        this.ordQuantity = ordQuantity;
        this.status = status;
        this.item = item;
        this.truck = truck;
        this.location = location;
        this.employee = employee;
    }

    public int getOrdId() {
        return ordId;
    }

    public void setOrdId(int ordId) {
        this.ordId = ordId;
    }

    public String getOrdCode() {
        return ordCode;
    }

    public void setOrdCode(String ordCode) {
        if (ordCode == null || ordCode.trim().isEmpty()) {
            this.ordCode = "ORD" + System.currentTimeMillis();
        } else {
            this.ordCode = ordCode;
        }
    }

    public LocalDate getOrdOutputDate() {
        return ordOutputDate;
    }

    public void setOrdOutputDate(LocalDate ordOutputDate) {
        if (ordOutputDate == null) {
            this.ordOutputDate = LocalDate.now();
        } else {
            this.ordOutputDate = ordOutputDate;
        }
    }

    public int getOrdQuantity() {
        return ordQuantity;
    }

    public void setOrdQuantity(int ordQuantity) {
        this.ordQuantity = ordQuantity;
    }

    public LOrderStatus getStatus() {
        return status;
    }

    public void setStatus(LOrderStatus status) {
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

    public int getOrdStatusId() {
        return status != null ? status.getOStatusId() : 0;
    }

    public int getOrdItemId() {
        return item != null ? item.getItemId() : 0;
    }

    public int getOrdTruckId() {
        return truck != null ? truck.getTrkId() : 0;
    }

    public int getOrdLocId() {
        return location != null ? location.getLocId() : 0;
    }

    public int getOrdEmpId() {
        return employee != null ? employee.getEmpId() : 0;
    }

    @Override
    public String toString() {
        return "LOrder{ordId=" + ordId
                + ", ordCode='" + ordCode + "'"
                + ", ordOutputDate=" + ordOutputDate
                + ", ordQuantity=" + ordQuantity
                + ", status=" + status
                + ", item=" + item
                + ", truck=" + truck
                + ", location=" + location
                + ", employee=" + employee + '}';
    }
}
