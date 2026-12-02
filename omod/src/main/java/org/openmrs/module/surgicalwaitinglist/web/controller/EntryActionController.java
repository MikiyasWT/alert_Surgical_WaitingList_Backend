package org.openmrs.module.surgicalwaitinglist.web.controller;

import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.openmrs.api.APIException;
import org.openmrs.api.ValidationException;
import org.openmrs.api.context.Context;
import org.openmrs.module.surgicalwaitinglist.api.EntryService;
import org.openmrs.module.surgicalwaitinglist.api.model.ConsentMethod;
import org.openmrs.module.surgicalwaitinglist.api.model.Entry;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Officer actions on a request. The entry resource itself does not accept edits.
 *
 * POST .../entry/{uuid}/accept   { "consentMethod": "FINGERPRINT" | "SIGNATURE" }
 * POST .../entry/{uuid}/return   { "note": "..." }
 * POST .../entry/{uuid}/remove   { "reason": "<removal reason uuid>" }
 */
@Controller
@RequestMapping("/rest/" + RestConstants.VERSION_1 + "/surgicalwaitinglist/entry")
public class EntryActionController {

    @RequestMapping(value = "/{uuid}/accept", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> accept(@PathVariable("uuid") String uuid,
            @RequestBody(required = false) Map<String, String> body) {
        return summary(service().acceptEntry(uuid, consentMethod(body)));
    }

    @RequestMapping(value = "/{uuid}/return", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> returnToDoctor(@PathVariable("uuid") String uuid,
            @RequestBody(required = false) Map<String, String> body) {
        return summary(service().returnEntry(uuid, body == null ? null : body.get("note")));
    }

    @RequestMapping(value = "/{uuid}/remove", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> remove(@PathVariable("uuid") String uuid,
            @RequestBody(required = false) Map<String, String> body) {
        return summary(service().removeEntry(uuid, body == null ? null : body.get("reason")));
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> invalid(ValidationException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(APIException.class)
    @ResponseBody
    public ResponseEntity<Map<String, Object>> forbidden(APIException exception) {
        return error(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    private static ConsentMethod consentMethod(Map<String, String> body) {
        String value = body == null ? null : body.get("consentMethod");
        if (StringUtils.isBlank(value)) {
            throw new ValidationException("Say whether consent was a fingerprint or a signature");
        }
        try {
            return ConsentMethod.valueOf(value.trim().toUpperCase());
        }
        catch (IllegalArgumentException e) {
            throw new ValidationException("Consent is fingerprint or signature");
        }
    }

    private static EntryService service() {
        return Context.getService(EntryService.class);
    }

    private static Map<String, Object> summary(Entry entry) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("uuid", entry.getUuid());
        body.put("status", entry.getStatus().name());
        return body;
    }

    private static ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<String, Object>();
        Map<String, String> error = new HashMap<String, String>();
        error.put("message", message);
        body.put("error", error);
        return new ResponseEntity<Map<String, Object>>(body, status);
    }
}
