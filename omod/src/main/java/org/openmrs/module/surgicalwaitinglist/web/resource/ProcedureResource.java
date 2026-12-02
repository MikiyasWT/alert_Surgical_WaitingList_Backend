package org.openmrs.module.surgicalwaitinglist.web.resource;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.openmrs.module.surgicalwaitinglist.api.model.Department;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.Resource;
import org.openmrs.module.webservices.rest.web.response.ObjectNotFoundException;

/**
 * /ws/rest/v1/surgicalwaitinglist/procedure
 * filters: ?department={uuid}  ?q={part of name}  ?surgeryType=ELECTIVE|DAYCARE
 * create/update: "department" and "defaultCategory" are uuids.
 */
@Resource(name = RestConstants.VERSION_1 + "/surgicalwaitinglist/procedure", supportedClass = Procedure.class,
        supportedOpenmrsVersions = { "2.0.*", "2.1.*" })
public class ProcedureResource extends BaseSetupResource<Procedure> {

    @Override
    protected String[] extraProperties() {
        return new String[] { "department", "defaultSurgeryType", "defaultCategory" };
    }

    @Override
    protected List<Procedure> list(RequestContext context) {
        Department department = null;
        String departmentUuid = context.getParameter("department");
        if (StringUtils.isNotBlank(departmentUuid)) {
            department = service().getDepartmentByUuid(departmentUuid.trim());
            if (department == null) {
                throw new ObjectNotFoundException();
            }
        }
        return service().getProcedures(department, context.getParameter("q"),
                enumParam(context, "surgeryType", SurgeryType.class), context.getIncludeAll());
    }

    @Override
    public Procedure newDelegate() {
        return new Procedure();
    }

    @Override
    public Procedure save(Procedure delegate) {
        return service().saveProcedure(delegate);
    }

    @Override
    public Procedure getByUniqueId(String uuid) {
        return service().getProcedureByUuid(uuid);
    }

    @Override
    public void purge(Procedure delegate, RequestContext context) {
        service().purgeProcedure(delegate);
    }
}
