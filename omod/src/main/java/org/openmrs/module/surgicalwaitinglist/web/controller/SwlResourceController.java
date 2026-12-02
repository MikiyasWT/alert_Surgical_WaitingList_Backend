package org.openmrs.module.surgicalwaitinglist.web.controller;

import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.v1_0.controller.MainResourceController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Routes /ws/rest/v1/surgicalwaitinglist/{resource} to this module's resources.
 * REST 2.24 matches only one path segment, so without this controller a call to
 * .../surgicalwaitinglist/department is read as resource "surgicalwaitinglist"
 * and uuid "department".
 */
@Controller
@RequestMapping("/rest/" + RestConstants.VERSION_1 + "/surgicalwaitinglist")
public class SwlResourceController extends MainResourceController {

    @Override
    public String getNamespace() {
        return RestConstants.VERSION_1 + "/surgicalwaitinglist";
    }
}
