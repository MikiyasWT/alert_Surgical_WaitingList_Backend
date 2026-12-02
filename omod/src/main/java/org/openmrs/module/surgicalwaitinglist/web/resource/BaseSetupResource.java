package org.openmrs.module.surgicalwaitinglist.web.resource;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.openmrs.BaseOpenmrsMetadata;
import org.openmrs.api.context.Context;
import org.openmrs.module.surgicalwaitinglist.api.SetupService;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.PropertySetter;
import org.openmrs.module.webservices.rest.web.representation.DefaultRepresentation;
import org.openmrs.module.webservices.rest.web.representation.FullRepresentation;
import org.openmrs.module.webservices.rest.web.representation.Representation;
import org.openmrs.module.webservices.rest.web.resource.api.PageableResult;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingResourceDescription;
import org.openmrs.module.webservices.rest.web.resource.impl.MetadataDelegatingCrudResource;
import org.openmrs.module.webservices.rest.web.resource.impl.NeedsPaging;
import org.openmrs.module.webservices.rest.web.response.IllegalRequestException;
import org.openmrs.module.webservices.rest.web.response.ResponseException;

/**
 * Shared REST behaviour for the setup lists. Each list gets, under /ws/rest/v1/surgicalwaitinglist/...:
 *   GET    list            (?includeAll=true also shows retired; extra filters per list)
 *   GET    list/{uuid}     (?v=full adds audit info)
 *   POST   list            create
 *   POST   list/{uuid}     update (send only the fields to change; {"retired": false} un-retires)
 *   DELETE list/{uuid}     retire (?reason=...)   |   ?purge=true deletes for good
 */
public abstract class BaseSetupResource<T extends BaseOpenmrsMetadata> extends MetadataDelegatingCrudResource<T> {

    /** Name of the list's own fields (besides name/description), in the order they appear. */
    protected abstract String[] extraProperties();

    /** Fetch the list, applying this resource's filters from the request. */
    protected abstract List<T> list(RequestContext context);

    protected SetupService service() {
        return Context.getService(SetupService.class);
    }

    @Override
    protected PageableResult doGetAll(RequestContext context) throws ResponseException {
        return new NeedsPaging<T>(list(context), context);
    }

    @Override
    protected PageableResult doSearch(RequestContext context) {
        return new NeedsPaging<T>(list(context), context);
    }

    @Override
    public DelegatingResourceDescription getRepresentationDescription(Representation rep) {
        boolean full = rep instanceof FullRepresentation;
        if (!full && !(rep instanceof DefaultRepresentation)) {
            return null; // "ref" and custom representations are handled by the base class
        }
        DelegatingResourceDescription d = new DelegatingResourceDescription();
        d.addProperty("uuid");
        d.addProperty("display");
        d.addProperty("name");
        d.addProperty("description");
        for (String p : extraProperties()) {
            d.addProperty(p, Representation.REF);
        }
        d.addProperty("retired");
        if (full) {
            d.addProperty("auditInfo");
        } else {
            d.addLink("full", ".?v=" + RestConstants.REPRESENTATION_FULL);
        }
        d.addSelfLink();
        return d;
    }

    @Override
    public DelegatingResourceDescription getCreatableProperties() {
        DelegatingResourceDescription d = new DelegatingResourceDescription();
        d.addRequiredProperty("name");
        d.addProperty("description");
        for (String p : extraProperties()) {
            d.addProperty(p);
        }
        return d;
    }

    @Override
    public DelegatingResourceDescription getUpdatableProperties() {
        DelegatingResourceDescription d = getCreatableProperties();
        d.addProperty("retired");
        return d;
    }

    /** Allows un-retiring with {"retired": false}. Retiring is done with DELETE. */
    @PropertySetter("retired")
    public void setRetired(T delegate, Boolean retired) {
        if (Boolean.TRUE.equals(retired) && !Boolean.TRUE.equals(delegate.getRetired())) {
            throw new IllegalRequestException("To retire, use DELETE with ?reason=...");
        }
        if (Boolean.FALSE.equals(retired)) {
            delegate.setRetired(false);
            delegate.setRetiredBy(null);
            delegate.setDateRetired(null);
            delegate.setRetireReason(null);
        }
    }

    // ---- helpers for reading filters from the URL ----

    protected static <E extends Enum<E>> E enumParam(RequestContext context, String param, Class<E> type) {
        String value = context.getParameter(param);
        if (StringUtils.isBlank(value)) {
            return null;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase());
        }
        catch (IllegalArgumentException e) {
            throw new IllegalRequestException("Unknown " + param + " '" + value + "'. Allowed: "
                    + java.util.Arrays.toString(type.getEnumConstants()));
        }
    }
}
