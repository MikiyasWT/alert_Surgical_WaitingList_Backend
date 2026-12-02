package org.openmrs.module.surgicalwaitinglist.api.validator;

import org.apache.commons.lang.StringUtils;
import org.openmrs.OpenmrsMetadata;
import org.openmrs.api.context.Context;
import org.openmrs.module.surgicalwaitinglist.api.SetupService;
import org.springframework.validation.Errors;

/** Shared checks for the setup-list validators. */
final class SetupValidatorSupport {

    private SetupValidatorSupport() {
    }

    static SetupService service() {
        return Context.getService(SetupService.class);
    }

    /** Name is required, at most 255 characters. Returns false if the name is unusable. */
    static boolean checkName(OpenmrsMetadata obj, Errors errors) {
        if (StringUtils.isBlank(obj.getName())) {
            errors.rejectValue("name", "error.name", "Name is required");
            return false;
        }
        obj.setName(obj.getName().trim());
        if (obj.getName().length() > 255) {
            errors.rejectValue("name", "error.name", "Name must be 255 characters or less");
            return false;
        }
        if (obj.getDescription() != null && obj.getDescription().length() > 1024) {
            errors.rejectValue("description", "error.description", "Description must be 1024 characters or less");
        }
        if (Boolean.TRUE.equals(obj.getRetired()) && StringUtils.isBlank(obj.getRetireReason())) {
            errors.rejectValue("retireReason", "error.null", "A reason is required when retiring");
        }
        return true;
    }

    /** Reject if another (different uuid) record already has this name. */
    static void checkDuplicate(OpenmrsMetadata obj, OpenmrsMetadata existing, String message, Errors errors) {
        if (existing != null && !existing.getUuid().equals(obj.getUuid())) {
            errors.rejectValue("name", "error.duplicate",
                    message + (Boolean.TRUE.equals(existing.getRetired()) ? " (it is retired; un-retire it instead)" : ""));
        }
    }
}
