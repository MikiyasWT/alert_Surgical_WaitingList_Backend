package org.openmrs.module.surgicalwaitinglist.api.validator;

import org.openmrs.annotation.Handler;
import org.openmrs.module.surgicalwaitinglist.api.model.Reason;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Handler(supports = { Reason.class }, order = 50)
public class ReasonValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return Reason.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Reason r = (Reason) target;
        boolean nameOk = SetupValidatorSupport.checkName(r, errors);
        if (r.getReasonType() == null) {
            errors.rejectValue("reasonType", "error.null",
                    "Reason type is required (PRIORITY, NOT_READY, POSTPONEMENT, CANCELLATION or REMOVAL)");
        }
        if (nameOk && r.getReasonType() != null) {
            SetupValidatorSupport.checkDuplicate(r,
                    SetupValidatorSupport.service().getReasonByName(r.getName(), r.getReasonType()),
                    "This reason already exists in the " + r.getReasonType() + " list", errors);
        }
    }
}
