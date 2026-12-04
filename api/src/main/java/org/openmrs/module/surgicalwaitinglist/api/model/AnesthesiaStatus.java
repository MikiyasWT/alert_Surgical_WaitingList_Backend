package org.openmrs.module.surgicalwaitinglist.api.model;

/**
 * Latest pre-anaesthesia result on the waiting-list entry.
 * A patient can be checked more than once: keep one SWL entry, and store each check
 * as its own anaesthesia assessment (piece 4). This field always mirrors the newest check.
 * Fit is valid for 7 days; after that (or if unfit) a new assessment is recorded.
 */
public enum AnesthesiaStatus {
    PENDING,
    FIT,
    UNFIT
}
