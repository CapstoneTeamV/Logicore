package com.logicore.model;

public class LItem {
    private int itemId;
    private String itemSscc;
    private String itemPackTypeCode;
    private LLocation location;
    private LDepositor depositor;

    public LItem() {
    }

    public LItem(int itemId, String itemSscc, String itemPackTypeCode,
                 LLocation location, LDepositor depositor) {
        this.itemId = itemId;
        this.itemSscc = itemSscc;
        this.itemPackTypeCode = itemPackTypeCode;
        this.location = location;
        this.depositor = depositor;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public String getItemSscc() {
        return itemSscc;
    }

    public void setItemSscc(String itemSscc) {
        this.itemSscc = itemSscc;
    }

    public String getItemPackTypeCode() {
        return itemPackTypeCode;
    }

    public void setItemPackTypeCode(String itemPackTypeCode) {
        this.itemPackTypeCode = itemPackTypeCode;
    }

    public LLocation getLocation() {
        return location;
    }

    public void setLocation(LLocation location) {
        this.location = location;
    }

    public LDepositor getDepositor() {
        return depositor;
    }

    public void setDepositor(LDepositor depositor) {
        this.depositor = depositor;
    }

    /** Δέχεται απευθείας και Customer (συμψηφισμός με LDepositor). */
    public void setCustomer(Customer customer) {
        this.depositor = LDepositor.fromCustomer(customer);
    }

    public int getItemLocId() {
        return location != null ? location.getLocId() : 0;
    }

    public int getItemDptId() {
        return depositor != null ? depositor.getDptId() : 0;
    }

    @Override
    public String toString() {
        return "LItem{itemId=" + itemId
                + ", itemSscc='" + itemSscc + "'"
                + ", itemPackTypeCode='" + itemPackTypeCode + "'"
                + ", location=" + location
                + ", depositor=" + depositor + '}';
    }
}
