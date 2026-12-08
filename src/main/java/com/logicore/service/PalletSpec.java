package com.logicore.service;

import com.logicore.model.PalletType;

/**
 * Τα στοιχεία μιας παλέτας όπως τα δίνει ο Αποθηκάριος στην παραλαβή.
 * Ο κωδικός δεν δίνεται: τον αναθέτει το σύστημα (Τ7).
 *
 * @param type    Standard ή Half
 * @param adr     σημαία ADR
 * @param fragile σημαία Εύθραυστο
 */
public record PalletSpec(PalletType type, boolean adr, boolean fragile) {
}
