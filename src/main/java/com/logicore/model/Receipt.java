package com.logicore.model;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Scanner;

// κλάση παραλάβής παραγγελίας

public class Receipt {

    // temporary, must be replaced by database
    private static int id_counter = 0;

    // NOT FINAL!
    private int receiptID;
    private String receiptCode;

    // customer_id
    private Customer customer;

    // created_by
    private User creator;

    // reveived_by
    // private User receiver;
    // will be moved to orders class

    private ReceiptStatus.Status status;

    // NOT FINAL!
    private ZonedDateTime announcedAt;
    private ZonedDateTime receivedAt;

    private ArrayList<Pallet> pallets;

    // constructor

    public Receipt(User creator, Customer customer) {
        this.receiptID = ++Receipt.id_counter;

        this.creator = creator;
        this.customer = customer;

        this.announcedAt = ZonedDateTime.now();
        setStatus(ReceiptStatus.Status.ANNOUNCED);
    }

    public void addPallet(Pallet pallet) {
    pallets.add(pallet);
    }

    // Βοηθητικές συναρτήσεις για επικύρωση string & int (να μπουν σε βοηθητική
    // κλάση για να τις έχουν πρόσβαση εύκολα όλοι)

    public static int readInteger(String prompt, int minimum, int maximum) {
        Scanner in = new Scanner(System.in);
        int integer;
        while (true) {
            System.out.println(prompt);
            integer = in.nextInt();
            if (minimum != 0 && integer < minimum) {
                System.out.println("Minimum: " + minimum);
                continue;
            }
            if (maximum != 0 && integer > maximum) {
                System.out.println("Maximum: " + maximum);
                continue;
            }
            break;
        }

        in.close();
        return integer;
    }

    public static String readString(String prompt, int minLength) {
        Scanner in = new Scanner(System.in);
        String string;
        while (true) {
            System.out.println(prompt);
            string = in.nextLine().trim();
            if (string.length() > minLength)
                break;
            System.out.println("Minimum: " + minLength + "characters!");
        }

        in.close();
        return string;
    }

    public static boolean readBoolean(String prompt) {
        Scanner in = new Scanner(System.in);
        System.out.println(prompt);
        in.close();
        return in.nextBoolean();
    }

    // παραλαβή παραγγελίας

    public void ReceiveReceipt() {
        receivedAt = ZonedDateTime.now();
        setStatus(ReceiptStatus.Status.RECEIVED);

    }

    public void CancellReceipt() {
        setStatus(ReceiptStatus.Status.CANCELLED);
    }

    
    // Σε αναμονή για δημιουργεία createNewPallet
    public static Receipt createNewReceipt(User creator, Customer customer) {
        Receipt receipt = new Receipt(creator, customer);
        receipt.setReceiptCode(readString("Εισάγετε κωδικό παραλαβής: ", 3));
        // while (readBoolean("Θέλετε να εισάγετε παλλέτα;")) {
        // Pallet pallet = new Pallet(null, null, null, null, null, null)allet;
       // receipt.addPallet(pallet);
        // }
        return receipt;
    }

   
    // // Getters

    public int getReceiptId() {
        return receiptID;
    }

    public String getReceiptCode() {
        return receiptCode;
    }

    public Customer getCustomer() {
        return customer;
    }

    public User getCreator() {
        return creator;
    }



    public ZonedDateTime getAnnouncedAt() {
        return announcedAt;
    }

    public ZonedDateTime getReceivedAt() {
        return receivedAt;
    }

    public ArrayList<Pallet> getPallets() {
        return pallets;
    }

    // Setters

    // public void setReceiptID(int receiptID) {
    // this.receiptID = receiptID;
    // }

    public void setReceiptCode(String receiptCode) {
        this.receiptCode = receiptCode;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }



    public final void setStatus(ReceiptStatus.Status status) {
        // keep a record on database
        this.status = status;
    }

    public void setReceivedAt(ZonedDateTime receivedAt) {
        this.receivedAt = receivedAt;
    }

    // public void setPallets(ArrayList<Pallet> pallets) {
    // this.pallets = pallets;
    // }

}
