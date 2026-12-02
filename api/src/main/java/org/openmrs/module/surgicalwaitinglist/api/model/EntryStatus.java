package org.openmrs.module.surgicalwaitinglist.api.model;

/** Status of one waiting-list request. Backlog is not a status: it is an Active entry past its appointment date. */
public enum EntryStatus {
    REQUESTED,
    RETURNED,
    ACTIVE,
    NOT_READY,
    READY,
    UNFIT,
    FIT,
    HANDED_TO_OT,
    CANCELLED,
    OPERATED,
    REMOVED
}
