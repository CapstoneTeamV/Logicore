package com.logicore.model;

public class LDepositor {
    private int dptId;
    private String dptCode;

    public LDepositor() {
    }

    public LDepositor(int dptId) {
        this.dptId = dptId;
    }

    public LDepositor(int dptId, String dptCode) {
        this.dptId = dptId;
        this.dptCode = dptCode;
    }

    /** Συμψηφισμός από Customer (ομάδας) σε LDepositor (πίνακας l_depositors). */
    public static LDepositor fromCustomer(Customer customer) {
        if (customer == null) {
            return null;
        }
        int id = customer.getCustomerId() != null ? customer.getCustomerId() : 0;
        String code = customer.getName() != null ? customer.getName() : customer.getCustomerCode();
        return new LDepositor(id, code);
    }

    public int getDptId() {
        return dptId;
    }

    public void setDptId(int dptId) {
        this.dptId = dptId;
    }

    public String getDptCode() {
        return dptCode;
    }

    public void setDptCode(String dptCode) {
        this.dptCode = dptCode;
    }

    @Override
    public String toString() {
        return "LDepositor{dptId=" + dptId
                + ", dptCode='" + dptCode + "'}";
    }
}
