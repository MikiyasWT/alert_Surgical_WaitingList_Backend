package org.openmrs.module.surgicalwaitinglist.api.db;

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

    List<Entry> getEntries(Patient patient, SurgeryType surgeryType, EntryStatus status, boolean includeVoided);
}
