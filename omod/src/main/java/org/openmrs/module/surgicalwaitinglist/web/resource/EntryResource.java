package org.openmrs.module.surgicalwaitinglist.web.resource;

import java.util.Collection;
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
import org.openmrs.module.webservices.rest.web.resource.impl.DataDelegatingCrudResource;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingResourceDescription;
import org.openmrs.module.webservices.rest.web.resource.impl.NeedsPaging;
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
        return new NeedsPaging<Entry>(list(context), context);
    }

    @Override
    protected PageableResult doSearch(RequestContext context) {
        return new NeedsPaging<Entry>(list(context), context);
    }

    private List<Entry> list(RequestContext context) {
        Patient patient = null;
        String patientUuid = context.getParameter("patient");
        if (StringUtils.isNotBlank(patientUuid)) {
            patient = Context.getPatientService().getPatientByUuid(patientUuid.trim());
            if (patient == null) {
                throw new ObjectNotFoundException();
            }
        }
        return service().getEntries(patient, enumParam(context, "surgeryType", SurgeryType.class),
                enumParam(context, "status", EntryStatus.class), context.getIncludeAll());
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
        d.addProperty("display");
        d.addProperty("patient", Representation.REF);
        d.addProperty("visit", Representation.REF);
        d.addProperty("visitType");
        d.addProperty("inpatient");
        d.addProperty("procedure", Representation.REF);
        d.addProperty("department", Representation.REF);
        d.addProperty("category", Representation.REF);
        d.addProperty("surgeryType");
        d.addProperty("side");
        d.addProperty("diagnosis");
        d.addProperty("note");
        d.addProperty("provider", Representation.REF);
        d.addProperty("sentFrom");
        d.addProperty("appointmentDate");
        d.addProperty("requestedOn");
        d.addProperty("listingDate");
        d.addProperty("targetDate");
        d.addProperty("phone");
        d.addProperty("paymentType");
        d.addProperty("vip");
        d.addProperty("status");
        d.addProperty("anesthesiaStatus");
        d.addProperty("voided");
        if (rep instanceof FullRepresentation) {
            d.addProperty("alternativePhone");
            d.addProperty("emergencyContactName");
            d.addProperty("emergencyContactPhone");
            d.addProperty("region");
            d.addProperty("zone");
            d.addProperty("woreda");
            d.addProperty("kebele");
            d.addProperty("houseNumber");
            d.addProperty("vipNote");
            d.addProperty("priority");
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
    public DelegatingResourceDescription getUpdatableProperties() throws ResourceDoesNotSupportOperationException {
        throw new ResourceDoesNotSupportOperationException("Changing a request is not available yet");
    }

    @PropertyGetter("display")
    public String getDisplayString(Entry entry) {
        if (entry.getProcedure() == null || entry.getProcedure().getName() == null) {
            return "Surgery request";
        }
        return entry.getProcedure().getName();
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
}
