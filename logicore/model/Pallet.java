package com.logicore.model;

import java.time.LocalDate;

/**
 * Παλέτα αποθήκης — υποκλάση της LItem (πίνακας l_items).
 * Συνδέεται με LDepositor (από LItem), LReceipt (είσοδος) και LOrder (έξοδος).
 */
public class Pallet extends LItem {
    private LReceipt receipt; // περιέχει status (LReceiptStatus) και rctInputDate
    private LOrder order;     // περιέχει ordOutputDate (ημερομηνία εξόδου)

    public Pallet() {
    }

    public Pallet(String palletId, LDepositor depositor,
                  String palletType, LReceipt receipt, LOrder order) {
        super(0, requirePalletId(palletId), palletType, null, depositor);
        this.receipt = receipt;
        this.order = order;
    }

    // --- Σύνδεση με τα πεδία της LItem ---

    public String getPalletId() {
        return getItemSscc();
    }

    public void setPalletId(String palletId) {
        setItemSscc(requirePalletId(palletId));
    }

    public String getPalletType() {
        return getItemPackTypeCode();
    }

    public void setPalletType(String palletType) {
        setItemPackTypeCode(palletType);
    }

    // Αντιστοίχιση customerCode απευθείας στο depositor της LItem
    public LDepositor getCustomerCode() {
        return getDepositor();
    }

    public void setCustomerCode(LDepositor depositor) {
        setDepositor(depositor);
    }

    // --- Σύνδεση με LReceipt (Κατάσταση & Ημ/νία Εισόδου) ---

    public LReceipt getReceipt() {
        return receipt;
    }

    public void setReceipt(LReceipt receipt) {
        this.receipt = receipt;
    }

    public LReceiptStatus getStatus() {
        return receipt != null ? receipt.getStatus() : null;
    }

    public LocalDate getEntryDate() {
        return receipt != null ? receipt.getRctInputDate() : null;
    }

    // --- Σύνδεση με LOrder (Ημ/νία Εξόδου) ---

    public LOrder getOrder() {
        return order;
    }

    public void setOrder(LOrder order) {
        this.order = order;
    }

    public LocalDate getExitDate() {
        return order != null ? order.getOrdOutputDate() : null;
    }

    private static String requirePalletId(String palletId) {
        if (palletId == null || palletId.trim().isEmpty()) {
            throw new IllegalArgumentException("Ο κωδικός της παλέτας (SSCC) δεν μπορεί να είναι κενός.");
        }
        return palletId.trim();
    }

    @Override
    public String toString() {
        return "Pallet{palletId='" + getPalletId()
                + "', palletType='" + getPalletType()
                + "', depositor=" + getDepositor()
                + ", status=" + getStatus()
                + ", entryDate=" + getEntryDate()
                + ", exitDate=" + getExitDate() + "}";
    }
}