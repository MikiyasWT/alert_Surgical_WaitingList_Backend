package org.openmrs.module.surgicalwaitinglist.api.impl;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.apache.commons.lang.StringUtils;
import org.openmrs.Patient;
import org.openmrs.PersonAddress;
import org.openmrs.PersonAttribute;
import org.openmrs.api.APIException;
import org.openmrs.api.ValidationException;
import org.openmrs.api.context.Context;
import org.openmrs.api.impl.BaseOpenmrsService;
import org.openmrs.module.surgicalwaitinglist.SwlConstants;
import org.openmrs.module.surgicalwaitinglist.api.EntryService;
import org.openmrs.module.surgicalwaitinglist.api.SetupService;
import org.openmrs.module.surgicalwaitinglist.api.db.EntryDAO;
import org.openmrs.module.surgicalwaitinglist.api.model.AnesthesiaStatus;
import org.openmrs.module.surgicalwaitinglist.api.model.Category;
import org.openmrs.module.surgicalwaitinglist.api.model.ConsentMethod;
import org.openmrs.module.surgicalwaitinglist.api.model.Entry;
import org.openmrs.module.surgicalwaitinglist.api.model.EntryStatus;
import org.openmrs.module.surgicalwaitinglist.api.model.EntryStatusHistory;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.Reason;
import org.openmrs.module.surgicalwaitinglist.api.model.ReasonType;
import org.openmrs.module.surgicalwaitinglist.api.model.Side;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;

public class EntryServiceImpl extends BaseOpenmrsService implements EntryService {

    private EntryDAO dao;

    public void setDao(EntryDAO dao) {
        this.dao = dao;
    }

    @Override
    public Entry getEntryByUuid(String uuid) {
        return dao.getByUuid(uuid);
    }

    @Override
    public List<Entry> getEntries(Patient patient, SurgeryType surgeryType, EntryStatus status, Boolean vip,
            Date appointmentBefore, Date appointmentFrom, Date appointmentTo, boolean excludeClosed,
            boolean includeVoided, int startIndex, int limit) {
        return dao.getEntries(patient, surgeryType, status, vip, appointmentBefore, appointmentFrom, appointmentTo,
                excludeClosed, includeVoided, startIndex, limit);
    }

    @Override
    public long countEntries(Patient patient, SurgeryType surgeryType, EntryStatus status, Boolean vip,
            Date appointmentBefore, Date appointmentFrom, Date appointmentTo, boolean excludeClosed,
            boolean includeVoided) {
        return dao.countEntries(patient, surgeryType, status, vip, appointmentBefore, appointmentFrom, appointmentTo,
                excludeClosed, includeVoided);
    }

    @Override
    public Entry saveEntry(Entry entry) {
        boolean isNew = entry.getId() == null;
        if (isNew) {
            prepareNewRequest(entry);
        } else {
            requireOfficer(entry);
            if (entry.getAppointmentDate() != null) {
                entry.setTargetDate(dateOnly(entry.getAppointmentDate()));
            }
        }
        Entry saved = dao.save(entry);
        if (isNew) {
            writeRequestedHistory(saved);
        }
        return saved;
    }

    @Override
    public Entry acceptEntry(String uuid, ConsentMethod consentMethod) {
        Entry entry = openForReview(uuid);
        if (consentMethod == null) {
            throw new ValidationException("Say whether consent was a fingerprint or a signature");
        }
        requireContactsBeforeAccept(entry);
        entry.setConsentMethod(consentMethod);
        entry.setConsentOn(new Date());
        entry.setConsentBy(Context.getAuthenticatedUser());
        return changeStatus(entry, EntryStatus.ACTIVE, "Accepted (" + consentMethod.name().toLowerCase() + ")");
    }

    /** Officer must capture contacts on the request before it can become Active. */
    private void requireContactsBeforeAccept(Entry entry) {
        if (StringUtils.isBlank(entry.getAlternativePhone())) {
            throw new ValidationException("Save an alternative phone before accepting");
        }
        if (StringUtils.isBlank(entry.getEmergencyContactName())) {
            throw new ValidationException("Save the emergency contact name before accepting");
        }
        if (StringUtils.isBlank(entry.getEmergencyContactPhone())) {
            throw new ValidationException("Save the emergency contact phone before accepting");
        }
    }

    @Override
    public Entry returnEntry(String uuid, String note) {
        Entry entry = openForReview(uuid);
        if (StringUtils.isBlank(note)) {
            throw new ValidationException("A return needs a note for the doctor");
        }
        String trimmed = note.trim();
        if (trimmed.length() > 300) {
            throw new ValidationException("The note cannot be longer than 300 characters");
        }
        entry.setReturnNote(trimmed);
        return changeStatus(entry, EntryStatus.RETURNED, trimmed);
    }

    @Override
    public Entry removeEntry(String uuid, String removalReasonUuid) {
        Entry entry = requiredEntry(uuid);
        requireOfficer(entry);
        if (entry.getStatus() == EntryStatus.OPERATED || entry.getStatus() == EntryStatus.REMOVED
                || entry.getStatus() == EntryStatus.CANCELLED) {
            throw new ValidationException("This request is already closed");
        }
        if (StringUtils.isBlank(removalReasonUuid)) {
            throw new ValidationException("Pick a removal reason");
        }
        Reason reason = Context.getService(SetupService.class).getReasonByUuid(removalReasonUuid.trim());
        if (reason == null || Boolean.TRUE.equals(reason.getRetired())
                || reason.getReasonType() != ReasonType.REMOVAL) {
            throw new ValidationException("Pick a removal reason");
        }
        entry.setRemovalReason(reason);
        return changeStatus(entry, EntryStatus.REMOVED, reason.getName());
    }

    private Entry openForReview(String uuid) {
        Entry entry = requiredEntry(uuid);
        requireOfficer(entry);
        if (entry.getStatus() != EntryStatus.REQUESTED) {
            throw new ValidationException("Only a requested patient can be accepted or returned");
        }
        return entry;
    }

    private Entry requiredEntry(String uuid) {
        Entry entry = StringUtils.isBlank(uuid) ? null : dao.getByUuid(uuid.trim());
        if (entry == null || Boolean.TRUE.equals(entry.getVoided())) {
            throw new ValidationException("No request found");
        }
        return entry;
    }

    private void requireOfficer(Entry entry) {
        String privilege = entry.getSurgeryType() == SurgeryType.DAYCARE
                ? SwlConstants.PRIV_MANAGE_DAYCARE : SwlConstants.PRIV_MANAGE_ELECTIVE;
        if (!Context.hasPrivilege(privilege)) {
            throw new APIException("You need the privilege: " + privilege);
        }
    }

    private Entry changeStatus(Entry entry, EntryStatus next, String reason) {
        EntryStatus previous = entry.getStatus();
        entry.setStatus(next);
        Entry saved = dao.save(entry);
        EntryStatusHistory history = new EntryStatusHistory();
        history.setEntry(saved);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setReason(reason);
        history.setChangedBy(Context.getAuthenticatedUser());
        history.setChangedAt(new Date());
        history.setUuid(UUID.randomUUID().toString());
        dao.saveHistory(history);
        return saved;
    }

    /**
     * Fills what the doctor does not type. Department and category come from the procedure.
     * Appointment date is now plus the category's target days.
     */
    private void prepareNewRequest(Entry entry) {
        Procedure procedure = entry.getProcedure();
        if (procedure == null || procedure.getDefaultCategory() == null) {
            throw new ValidationException("This procedure has no category, so the appointment date cannot be calculated");
        }
        Category category = procedure.getDefaultCategory();
        if (category.getTargetDays() == null || category.getTargetDays() < 1) {
            throw new ValidationException("This procedure's category has no target days");
        }
        entry.setDepartment(procedure.getDepartment());
        entry.setCategory(category);
        if (entry.getSurgeryType() == null) {
            entry.setSurgeryType(procedure.getDefaultSurgeryType());
        }
        if (entry.getSide() == null) {
            entry.setSide(Side.NA);
        }
        if (entry.getAnesthesiaStatus() == null) {
            entry.setAnesthesiaStatus(AnesthesiaStatus.PENDING);
        }
        entry.setStatus(EntryStatus.REQUESTED);
        if (entry.getVisit() != null && StringUtils.isBlank(entry.getVisitType()) && entry.getVisit().getVisitType() != null) {
            entry.setVisitType(entry.getVisit().getVisitType().getName());
        }

        Date now = new Date();
        entry.setRequestedOn(now);
        Calendar appointment = Calendar.getInstance();
        appointment.setTime(now);
        appointment.add(Calendar.DATE, category.getTargetDays());
        entry.setAppointmentDate(appointment.getTime());
        entry.setTargetDate(dateOnly(appointment.getTime()));
        entry.setListingDate(dateOnly(now));
        capturePatientSnapshot(entry);

        Entry existing = dao.findOpenDuplicate(entry.getPatient(), procedure, entry.getSide());
        if (existing != null) {
            throw new ValidationException("This patient already has an open request for " + procedure.getName()
                    + " (" + entry.getSide() + ")");
        }
    }

    /**
     * Copy sex, birthdate, phone and address from the OpenMRS patient onto the request.
     * Officers do not edit these later; emergency contacts are filled separately.
     */
    private void capturePatientSnapshot(Entry entry) {
        Patient patient = entry.getPatient();
        if (patient == null) {
            return;
        }
        if (StringUtils.isBlank(entry.getPatientSex()) && StringUtils.isNotBlank(patient.getGender())) {
            entry.setPatientSex(patient.getGender());
        }
        if (entry.getPatientBirthdate() == null && patient.getBirthdate() != null) {
            entry.setPatientBirthdate(dateOnly(patient.getBirthdate()));
        }
        if (StringUtils.isBlank(entry.getPhone())) {
            String phone = personPhone(patient);
            if (StringUtils.isNotBlank(phone)) {
                entry.setPhone(phone.trim());
            }
        }
        PersonAddress address = patient.getPersonAddress();
        if (address != null) {
            if (StringUtils.isBlank(entry.getRegion()) && StringUtils.isNotBlank(address.getStateProvince())) {
                entry.setRegion(address.getStateProvince());
            }
            if (StringUtils.isBlank(entry.getZone()) && StringUtils.isNotBlank(address.getCountyDistrict())) {
                entry.setZone(address.getCountyDistrict());
            }
            if (StringUtils.isBlank(entry.getWoreda()) && StringUtils.isNotBlank(address.getCityVillage())) {
                entry.setWoreda(address.getCityVillage());
            }
            if (StringUtils.isBlank(entry.getKebele()) && StringUtils.isNotBlank(address.getAddress2())) {
                entry.setKebele(address.getAddress2());
            }
            if (StringUtils.isBlank(entry.getHouseNumber()) && StringUtils.isNotBlank(address.getAddress1())) {
                entry.setHouseNumber(address.getAddress1());
            }
        }
    }

    private static String personPhone(Patient patient) {
        PersonAttribute attr = patient.getAttribute("Telephone Number");
        if (attr == null) {
            attr = patient.getAttribute("Phone Number");
        }
        if (attr == null) {
            attr = patient.getAttribute("phoneNumber");
        }
        return attr != null ? attr.getValue() : null;
    }

    private void writeRequestedHistory(Entry entry) {
        EntryStatusHistory history = new EntryStatusHistory();
        history.setEntry(entry);
        history.setPreviousStatus(null);
        history.setNewStatus(EntryStatus.REQUESTED);
        history.setReason("Requested from the consultation");
        history.setChangedBy(Context.getAuthenticatedUser());
        history.setChangedAt(entry.getDateCreated() != null ? entry.getDateCreated() : new Date());
        history.setUuid(UUID.randomUUID().toString());
        dao.saveHistory(history);
    }

    private static Date dateOnly(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}
