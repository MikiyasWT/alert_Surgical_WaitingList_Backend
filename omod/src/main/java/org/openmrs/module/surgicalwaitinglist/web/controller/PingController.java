package org.openmrs.module.surgicalwaitinglist.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Test endpoint to check the module is running:
 * https://<bahmni-host>/openmrs/ws/rest/v1/surgicalwaitinglist/ping
 * (log in to Bahmni first in the same browser).
 */
@Controller
@RequestMapping("/rest/v1/surgicalwaitinglist")
public class PingController {

    @RequestMapping(value = "/ping", method = RequestMethod.GET)
    @ResponseBody
    public String ping() {
        return "{\"module\":\"surgicalwaitinglist\",\"status\":\"running\"}";
    }
}
