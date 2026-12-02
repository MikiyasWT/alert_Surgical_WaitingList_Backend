package org.openmrs.module.surgicalwaitinglist;

/** Privilege names (must match config.xml) and other shared constants. */
public final class SwlConstants {

    public static final String PRIV_VIEW = "View Surgical Waiting List";
    public static final String PRIV_MANAGE_ELECTIVE = "Manage Elective Waiting List";
    public static final String PRIV_MANAGE_DAYCARE = "Manage Day-care Waiting List";
    public static final String PRIV_MANAGE_SETUP = "Manage Surgical Waiting List Setup";

    /** Doctor requests surgery from the consultation disposition. */
    public static final String PRIV_REQUEST = "Request Surgical Waiting List";

    private SwlConstants() {
    }
}
