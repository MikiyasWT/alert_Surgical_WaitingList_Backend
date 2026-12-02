package org.openmrs.module.surgicalwaitinglist.api.db;

import java.util.Date;
import java.util.List;

import org.openmrs.Patient;
import org.openmrs.module.surgicalwaitinglist.api.model.Entry;
import org.openmrs.module.surgicalwaitinglist.api.model.EntryStatus;
import org.openmrs.module.surgicalwaitinglist.api.model.EntryStatusHistory;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.Side;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;

public interface EntryDAO {

    Entry save(Entry entry);

    EntryStatusHistory saveHistory(EntryStatusHistory history);

    Entry getByUuid(String uuid);

    /**
     * An entry for this patient, procedure and side that is not Operated, Removed, or voided.
     */
    Entry findOpenDuplicate(Patient patient, Procedure procedure, Side side);

    /**
     * Page of entries. startIndex/limit are applied in SQL. Closed statuses can be excluded for backlog.
     */
    List<Entry> getEntries(Patient patient, SurgeryType surgeryType, EntryStatus status, Boolean vip,
            Date appointmentBefore, Date appointmentFrom, Date appointmentTo, boolean excludeClosed,
            boolean includeVoided, int startIndex, int limit);

    long countEntries(Patient patient, SurgeryType surgeryType, EntryStatus status, Boolean vip,
            Date appointmentBefore, Date appointmentFrom, Date appointmentTo, boolean excludeClosed,
            boolean includeVoided);
}
