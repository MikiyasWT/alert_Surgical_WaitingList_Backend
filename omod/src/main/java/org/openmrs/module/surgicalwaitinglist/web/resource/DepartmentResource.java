package org.openmrs.module.surgicalwaitinglist.web.resource;

import java.util.List;

import org.openmrs.module.surgicalwaitinglist.api.model.Department;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.Resource;

/** /ws/rest/v1/surgicalwaitinglist/department */
@Resource(name = RestConstants.VERSION_1 + "/surgicalwaitinglist/department", supportedClass = Department.class,
        supportedOpenmrsVersions = { "2.0.*", "2.1.*" })
public class DepartmentResource extends BaseSetupResource<Department> {

    @Override
    protected String[] extraProperties() {
        return new String[0];
    }

    @Override
    protected List<Department> list(RequestContext context) {
        return service().getDepartments(context.getIncludeAll());
    }

    @Override
    public Department newDelegate() {
        return new Department();
    }

    @Override
    public Department save(Department delegate) {
        return service().saveDepartment(delegate);
    }

    @Override
    public Department getByUniqueId(String uuid) {
        return service().getDepartmentByUuid(uuid);
    }

    @Override
    public void purge(Department delegate, RequestContext context) {
        service().purgeDepartment(delegate);
    }
}
