package org.openmrs.module.surgicalwaitinglist.web.resource;

import java.util.List;

import org.openmrs.module.surgicalwaitinglist.api.model.Category;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.Resource;

/** /ws/rest/v1/surgicalwaitinglist/category   filter: ?surgeryType=ELECTIVE|DAYCARE */
@Resource(name = RestConstants.VERSION_1 + "/surgicalwaitinglist/category", supportedClass = Category.class,
        supportedOpenmrsVersions = { "2.0.*", "2.1.*" })
public class CategoryResource extends BaseSetupResource<Category> {

    @Override
    protected String[] extraProperties() {
        return new String[] { "surgeryType", "targetDays", "sortOrder" };
    }

    @Override
    protected List<Category> list(RequestContext context) {
        return service().getCategories(enumParam(context, "surgeryType", SurgeryType.class),
                context.getIncludeAll());
    }

    @Override
    public Category newDelegate() {
        return new Category();
    }

    @Override
    public Category save(Category delegate) {
        return service().saveCategory(delegate);
    }

    @Override
    public Category getByUniqueId(String uuid) {
        return service().getCategoryByUuid(uuid);
    }

    @Override
    public void purge(Category delegate, RequestContext context) {
        service().purgeCategory(delegate);
    }
}
