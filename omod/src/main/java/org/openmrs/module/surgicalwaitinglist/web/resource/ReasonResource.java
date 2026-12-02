package org.openmrs.module.surgicalwaitinglist.web.resource;

import java.util.List;

import org.openmrs.module.surgicalwaitinglist.api.model.Reason;
import org.openmrs.module.surgicalwaitinglist.api.model.ReasonType;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.Resource;

/**
 * /ws/rest/v1/surgicalwaitinglist/reason
 * filter: ?reasonType=PRIORITY|NOT_READY|POSTPONEMENT|CANCELLATION|REMOVAL
 */
@Resource(name = RestConstants.VERSION_1 + "/surgicalwaitinglist/reason", supportedClass = Reason.class,
        supportedOpenmrsVersions = { "2.0.*", "2.1.*" })
public class ReasonResource extends BaseSetupResource<Reason> {

    @Override
    protected String[] extraProperties() {
        return new String[] { "reasonType" };
    }

    @Override
    protected List<Reason> list(RequestContext context) {
        return service().getReasons(enumParam(context, "reasonType", ReasonType.class), context.getIncludeAll());
    }

    @Override
    public Reason newDelegate() {
        return new Reason();
    }

    @Override
    public Reason save(Reason delegate) {
        return service().saveReason(delegate);
    }

    @Override
    public Reason getByUniqueId(String uuid) {
        return service().getReasonByUuid(uuid);
    }

    @Override
    public void purge(Reason delegate, RequestContext context) {
        service().purgeReason(delegate);
    }
}
