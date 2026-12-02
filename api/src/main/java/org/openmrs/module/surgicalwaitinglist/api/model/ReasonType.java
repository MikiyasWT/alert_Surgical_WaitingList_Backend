package org.openmrs.module.surgicalwaitinglist.api.model;

/** Which coded list a Reason belongs to. */
public enum ReasonType {
    PRIORITY,
    NOT_READY,
    POSTPONEMENT,
    CANCELLATION,
    REMOVAL
}
