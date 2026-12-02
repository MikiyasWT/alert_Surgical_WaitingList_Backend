package org.openmrs.module.surgicalwaitinglist.api.validator;

import org.openmrs.annotation.Handler;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Handler(supports = { Procedure.class }, order = 50)
public class ProcedureValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return Procedure.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Procedure p = (Procedure) target;
        boolean nameOk = SetupValidatorSupport.checkName(p, errors);
        if (p.getDepartment() == null) {
            errors.rejectValue("department", "error.null", "Department is required");
        }
        if (p.getDefaultSurgeryType() == null) {
            errors.rejectValue("defaultSurgeryType", "error.null",
                    "Default surgery type is required (ELECTIVE or DAYCARE)");
        }
        if (p.getDefaultCategory() != null && p.getDefaultSurgeryType() != null
                && p.getDefaultCategory().getSurgeryType() != p.getDefaultSurgeryType()) {
            errors.rejectValue("defaultCategory", "error.invalid",
                    "Default category is for " + p.getDefaultCategory().getSurgeryType()
                            + " but the procedure's default surgery type is " + p.getDefaultSurgeryType());
        }
        if (nameOk && p.getDepartment() != null) {
            SetupValidatorSupport.checkDuplicate(p,
                    SetupValidatorSupport.service().getProcedureByName(p.getName(), p.getDepartment()),
                    "This department already has a procedure with this name", errors);
        }
    }
}
