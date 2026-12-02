package org.openmrs.module.surgicalwaitinglist.api;

import java.util.List;

import org.openmrs.Patient;
import org.openmrs.annotation.Authorized;
import org.openmrs.api.OpenmrsService;
import org.openmrs.module.surgicalwaitinglist.SwlConstants;
import org.openmrs.module.surgicalwaitinglist.api.model.ConsentMethod;
import org.openmrs.module.surgicalwaitinglist.api.model.Entry;
import org.openmrs.module.surgicalwaitinglist.api.model.EntryStatus;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;
import org.springframework.transaction.annotation.Transactional;

/**
 * Waiting-list requests. The doctor creates one from the consultation.
 * Appointment date is calculated here: today plus the procedure category's target days.
 * Officers accept, return or remove a request after that.
 */
@Transactional
public interface EntryService extends OpenmrsService {

    @Transactional(readOnly = true)
    @Authorized(SwlConstants.PRIV_VIEW)
    Entry getEntryByUuid(String uuid);

    @Transactional(readOnly = true)
    @Authorized(SwlConstants.PRIV_VIEW)
    List<Entry> getEntries(Patient patient, SurgeryType surgeryType, EntryStatus status, boolean includeVoided);

    @Authorized(SwlConstants.PRIV_REQUEST)
    Entry saveEntry(Entry entry);

    /** Requested → Active. Records how the patient consented. */
    @Authorized({ SwlConstants.PRIV_MANAGE_ELECTIVE, SwlConstants.PRIV_MANAGE_DAYCARE })
    Entry acceptEntry(String uuid, ConsentMethod consentMethod);

    /** Requested → Returned, with the note the doctor will see. */
    @Authorized({ SwlConstants.PRIV_MANAGE_ELECTIVE, SwlConstants.PRIV_MANAGE_DAYCARE })
    Entry returnEntry(String uuid, String note);

    /** Closes the request with a removal reason. */
    @Authorized({ SwlConstants.PRIV_MANAGE_ELECTIVE, SwlConstants.PRIV_MANAGE_DAYCARE })
    Entry removeEntry(String uuid, String removalReasonUuid);
}
