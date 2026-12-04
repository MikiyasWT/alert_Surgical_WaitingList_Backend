package org.openmrs.module.surgicalwaitinglist.web.resource;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.openmrs.Patient;
import org.openmrs.Provider;
import org.openmrs.User;
import org.openmrs.Visit;
import org.openmrs.api.context.Context;
import org.openmrs.module.surgicalwaitinglist.api.EntryService;
import org.openmrs.module.surgicalwaitinglist.api.SetupService;
import org.openmrs.module.surgicalwaitinglist.api.model.Entry;
import org.openmrs.module.surgicalwaitinglist.api.model.EntryStatus;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.PropertyGetter;
import org.openmrs.module.webservices.rest.web.annotation.PropertySetter;
import org.openmrs.module.webservices.rest.web.annotation.Resource;
import org.openmrs.module.webservices.rest.web.representation.DefaultRepresentation;
import org.openmrs.module.webservices.rest.web.representation.FullRepresentation;
import org.openmrs.module.webservices.rest.web.representation.Representation;
import org.openmrs.module.webservices.rest.web.resource.api.PageableResult;
import org.openmrs.module.webservices.rest.web.resource.impl.AlreadyPaged;
import org.openmrs.module.webservices.rest.web.resource.impl.DataDelegatingCrudResource;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingResourceDescription;
import org.openmrs.module.webservices.rest.web.response.IllegalRequestException;
import org.openmrs.module.webservices.rest.web.response.ObjectNotFoundException;
import org.openmrs.module.webservices.rest.web.response.ResourceDoesNotSupportOperationException;

/**
 * The doctor's request from the consultation disposition.
 * POST /ws/rest/v1/surgicalwaitinglist/entry
 * The doctor sends the patient, the visit, the procedure and a note.
 * Department, category and appointment date are filled from the procedure.
 */
@Resource(name = RestConstants.VERSION_1 + "/surgicalwaitinglist/entry", supportedClass = Entry.class,
        supportedOpenmrsVersions = { "2.0.*", "2.1.*" })
public class EntryResource extends DataDelegatingCrudResource<Entry> {

    private EntryService service() {
        return Context.getService(EntryService.class);
    }

    @Override
    public Entry newDelegate() {
        Entry entry = new Entry();
        entry.setProvider(currentProvider());
        return entry;
    }

    @Override
    public Entry save(Entry delegate) {
        return service().saveEntry(delegate);
    }

    @Override
    public Entry getByUniqueId(String uuid) {
        return service().getEntryByUuid(uuid);
    }

    @Override
    protected PageableResult doGetAll(RequestContext context) {
        return page(context);
    }

    @Override
    protected PageableResult doSearch(RequestContext context) {
        return page(context);
    }

    private PageableResult page(RequestContext context) {
        Patient patient = null;
        String patientUuid = context.getParameter("patient");
        if (StringUtils.isNotBlank(patientUuid)) {
            patient = Context.getPatientService().getPatientByUuid(patientUuid.trim());
            if (patient == null) {
                throw new ObjectNotFoundException();
            }
        }

        SurgeryType surgeryType = enumParam(context, "surgeryType", SurgeryType.class);
        EntryStatus status = enumParam(context, "status", EntryStatus.class);
        Boolean vip = booleanParam(context, "vip");
        Date appointmentBefore = dateParam(context, "appointmentBefore");
        Date appointmentFrom = dateParam(context, "appointmentFrom");
        Date appointmentTo = dateParam(context, "appointmentTo");
        boolean excludeClosed = "true".equalsIgnoreCase(StringUtils.trimToEmpty(context.getParameter("excludeClosed")));
        boolean includeVoided = Boolean.TRUE.equals(context.getIncludeAll());

        int startIndex = context.getStartIndex() == null ? 0 : Math.max(0, context.getStartIndex());
        int limit = context.getLimit() == null ? 50 : Math.max(1, Math.min(context.getLimit(), 100));

        // Fetch one extra row to know if a next page exists, without COUNT(*) every time.
        List<Entry> fetched = service().getEntries(patient, surgeryType, status, vip, appointmentBefore,
                appointmentFrom, appointmentTo, excludeClosed, includeVoided, startIndex, limit + 1);
        boolean hasMore = fetched.size() > limit;
        List<Entry> results = hasMore ? fetched.subList(0, limit) : fetched;

        boolean wantTotal = "true".equalsIgnoreCase(StringUtils.trimToEmpty(context.getParameter("totalCount")));
        if (wantTotal) {
            long total = service().countEntries(patient, surgeryType, status, vip, appointmentBefore, appointmentFrom,
                    appointmentTo, excludeClosed, includeVoided);
            return new AlreadyPaged<Entry>(context, results, hasMore, total);
        }
        return new AlreadyPaged<Entry>(context, results, hasMore);
    }

    @Override
    public void delete(Entry delegate, String reason, RequestContext context) {
        throw new ResourceDoesNotSupportOperationException("An entry is closed with a status, not deleted");
    }

    @Override
    public void purge(Entry delegate, RequestContext context) {
        throw new ResourceDoesNotSupportOperationException("An entry is closed with a status, not deleted");
    }

    @Override
    public DelegatingResourceDescription getRepresentationDescription(Representation rep) {
        if (!(rep instanceof DefaultRepresentation) && !(rep instanceof FullRepresentation)) {
            return null;
        }
        DelegatingResourceDescription d = new DelegatingResourceDescription();
        d.addProperty("uuid");
        d.addProperty("entryId");
        d.addProperty("requestNumber");
        d.addProperty("display");
        d.addProperty("patient", Representation.REF);
        d.addProperty("visit", Representation.REF);
        d.addProperty("visitType");
        d.addProperty("procedure", Representation.REF);
        d.addProperty("department", Representation.REF);
        d.addProperty("category", Representation.REF);
        d.addProperty("surgeryType");
        d.addProperty("diagnosis");
        d.addProperty("note");
        d.addProperty("provider", Representation.REF);
        d.addProperty("sentFrom");
        d.addProperty("appointmentDate");
        d.addProperty("requestedOn");
        d.addProperty("listingDate");
        d.addProperty("targetDate");
        d.addProperty("phone");
        d.addProperty("patientSex");
        d.addProperty("patientBirthdate");
        d.addProperty("age");
        d.addProperty("region");
        d.addProperty("zone");
        d.addProperty("woreda");
        d.addProperty("kebele");
        d.addProperty("houseNumber");
        d.addProperty("paymentType");
        d.addProperty("vip");
        d.addProperty("status");
        d.addProperty("anesthesiaStatus");
        d.addProperty("returnNote");
        d.addProperty("voided");
        if (rep instanceof FullRepresentation) {
            d.addProperty("alternativePhone");
            d.addProperty("emergencyContactName");
            d.addProperty("emergencyContactPhone");
            d.addProperty("vipNote");
            d.addProperty("priority");
            d.addProperty("consentMethod");
            d.addProperty("consentOn");
            d.addProperty("removalReason", Representation.REF);
            d.addProperty("auditInfo");
        }
        d.addSelfLink();
        return d;
    }

    @Override
    public DelegatingResourceDescription getCreatableProperties() {
        DelegatingResourceDescription d = new DelegatingResourceDescription();
        d.addRequiredProperty("patient");
        d.addProperty("visit");
        d.addRequiredProperty("procedure");
        d.addProperty("surgeryType");
        d.addProperty("side");
        d.addRequiredProperty("diagnosis");
        d.addProperty("note");
        d.addProperty("sentFrom");
        d.addProperty("visitType");
        d.addProperty("inpatient");
        d.addProperty("phone");
        d.addProperty("alternativePhone");
        d.addProperty("emergencyContactName");
        d.addProperty("emergencyContactPhone");
        d.addProperty("region");
        d.addProperty("zone");
        d.addProperty("woreda");
        d.addProperty("kebele");
        d.addProperty("houseNumber");
        d.addProperty("vip");
        d.addProperty("vipNote");
        d.addProperty("paymentType");
        return d;
    }

    @Override
    public DelegatingResourceDescription getUpdatableProperties() {
        // Request fields (diagnosis, note, sentFrom, phone, address, sex/DOB) stay as snapshotted.
        DelegatingResourceDescription d = new DelegatingResourceDescription();
        d.addProperty("appointmentDate");
        d.addProperty("alternativePhone");
        d.addProperty("emergencyContactName");
        d.addProperty("emergencyContactPhone");
        d.addProperty("vip");
        d.addProperty("vipNote");
        d.addProperty("paymentType");
        return d;
    }

    @PropertyGetter("entryId")
    public Integer getEntryId(Entry entry) {
        return entry.getId();
    }

    /** Age in whole years from the snapshotted birthdate (falls back to OpenMRS patient). */
    @PropertyGetter("age")
    public Integer getAge(Entry entry) {
        Date birth = entry.getPatientBirthdate();
        if (birth == null && entry.getPatient() != null) {
            birth = entry.getPatient().getBirthdate();
        }
        if (birth == null) {
            return null;
        }
        Calendar born = Calendar.getInstance();
        born.setTime(birth);
        Calendar today = Calendar.getInstance();
        int age = today.get(Calendar.YEAR) - born.get(Calendar.YEAR);
        if (today.get(Calendar.DAY_OF_YEAR) < born.get(Calendar.DAY_OF_YEAR)) {
            age--;
        }
        return Math.max(age, 0);
    }

    @PropertyGetter("patientSex")
    public String getPatientSex(Entry entry) {
        if (StringUtils.isNotBlank(entry.getPatientSex())) {
            return entry.getPatientSex();
        }
        if (entry.getPatient() != null) {
            return entry.getPatient().getGender();
        }
        return null;
    }

    @PropertyGetter("patientBirthdate")
    public Date getPatientBirthdate(Entry entry) {
        if (entry.getPatientBirthdate() != null) {
            return entry.getPatientBirthdate();
        }
        return entry.getPatient() != null ? entry.getPatient().getBirthdate() : null;
    }

    /** Short id officers can say out loud, e.g. SWL-42. Uuid stays for APIs. */
    @PropertyGetter("requestNumber")
    public String getRequestNumber(Entry entry) {
        if (entry.getId() == null) {
            return null;
        }
        return "SWL-" + entry.getId();
    }

    @PropertyGetter("display")
    public String getDisplayString(Entry entry) {
        String number = getRequestNumber(entry);
        String procedure = entry.getProcedure() != null ? entry.getProcedure().getName() : null;
        if (number != null && procedure != null) {
            return number + " — " + procedure;
        }
        if (number != null) {
            return number;
        }
        if (procedure != null) {
            return procedure;
        }
        return "Surgery request";
    }

    @PropertySetter("patient")
    public void setPatient(Entry entry, String uuid) {
        if (StringUtils.isBlank(uuid)) {
            throw new IllegalRequestException("Patient is required");
        }
        Patient patient = Context.getPatientService().getPatientByUuid(uuid.trim());
        if (patient == null) {
            throw new IllegalRequestException("No patient found for uuid " + uuid);
        }
        entry.setPatient(patient);
    }

    @PropertySetter("visit")
    public void setVisit(Entry entry, String uuid) {
        if (StringUtils.isBlank(uuid)) {
            return;
        }
        Visit visit = Context.getVisitService().getVisitByUuid(uuid.trim());
        if (visit == null) {
            throw new IllegalRequestException("No visit found for uuid " + uuid);
        }
        entry.setVisit(visit);
    }

    @PropertySetter("procedure")
    public void setProcedure(Entry entry, String uuid) {
        if (StringUtils.isBlank(uuid)) {
            throw new IllegalRequestException("Procedure is required");
        }
        Procedure procedure = Context.getService(SetupService.class).getProcedureByUuid(uuid.trim());
        if (procedure == null) {
            throw new IllegalRequestException("No procedure found for uuid " + uuid);
        }
        entry.setProcedure(procedure);
    }

    /**
     * REST sends java.lang.Boolean. OpenMRS cannot convert that into a primitive boolean
     * without this setter (fails when inpatient is true).
     */
    @PropertySetter("inpatient")
    public void setInpatient(Entry entry, Boolean inpatient) {
        entry.setInpatient(Boolean.TRUE.equals(inpatient));
    }

    @PropertySetter("vip")
    public void setVip(Entry entry, Boolean vip) {
        entry.setVip(Boolean.TRUE.equals(vip));
    }

    private static Provider currentProvider() {
        User user = Context.getAuthenticatedUser();
        if (user == null || user.getPerson() == null) {
            throw new IllegalRequestException("Log in as a provider before requesting surgery");
        }
        Collection<Provider> providers = Context.getProviderService().getProvidersByPerson(user.getPerson(), false);
        if (providers == null || providers.isEmpty()) {
            throw new IllegalRequestException("The logged-in user has no provider record");
        }
        return providers.iterator().next();
    }

    private static <E extends Enum<E>> E enumParam(RequestContext context, String param, Class<E> type) {
        String value = context.getParameter(param);
        if (StringUtils.isBlank(value)) {
            return null;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        }
        catch (IllegalArgumentException e) {
            throw new IllegalRequestException("Unknown " + param + " '" + value + "'");
        }
    }

    private static Boolean booleanParam(RequestContext context, String param) {
        String value = context.getParameter(param);
        if (StringUtils.isBlank(value)) {
            return null;
        }
        if ("true".equalsIgnoreCase(value.trim())) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(value.trim())) {
            return Boolean.FALSE;
        }
        throw new IllegalRequestException(param + " must be true or false");
    }

    private static Date dateParam(RequestContext context, String param) {
        String value = context.getParameter(param);
        if (StringUtils.isBlank(value)) {
            return null;
        }
        try {
            Date parsed = new SimpleDateFormat("yyyy-MM-dd").parse(value.trim());
            Calendar cal = Calendar.getInstance();
            cal.setTime(parsed);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTime();
        }
        catch (ParseException e) {
            throw new IllegalRequestException(param + " must be yyyy-MM-dd");
        }
    }
}
