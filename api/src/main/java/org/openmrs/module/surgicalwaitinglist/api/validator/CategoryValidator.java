package org.openmrs.module.surgicalwaitinglist.api.validator;

import org.openmrs.annotation.Handler;
import org.openmrs.module.surgicalwaitinglist.api.model.Category;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Handler(supports = { Category.class }, order = 50)
public class CategoryValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return Category.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Category c = (Category) target;
        boolean nameOk = SetupValidatorSupport.checkName(c, errors);
        if (c.getSurgeryType() == null) {
            errors.rejectValue("surgeryType", "error.null", "Surgery type is required (ELECTIVE or DAYCARE)");
        }
        if (c.getTargetDays() == null || c.getTargetDays() < 1) {
            errors.rejectValue("targetDays", "error.null", "Target days is required and must be 1 or more");
        }
        if (c.getSortOrder() != null && c.getSortOrder() < 1) {
            errors.rejectValue("sortOrder", "error.invalid", "Sort order must be 1 or more (1 = most urgent)");
        }
        if (nameOk && c.getSurgeryType() != null) {
            SetupValidatorSupport.checkDuplicate(c,
                    SetupValidatorSupport.service().getCategoryByName(c.getName(), c.getSurgeryType()),
                    "A category with this name already exists for " + c.getSurgeryType(), errors);
        }
    }
}
