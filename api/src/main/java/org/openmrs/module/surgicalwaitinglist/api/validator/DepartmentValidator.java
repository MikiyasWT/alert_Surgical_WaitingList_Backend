package org.openmrs.module.surgicalwaitinglist.api.validator;

import org.openmrs.annotation.Handler;
import org.openmrs.module.surgicalwaitinglist.api.model.Department;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Handler(supports = { Department.class }, order = 50)
public class DepartmentValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return Department.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Department d = (Department) target;
        if (SetupValidatorSupport.checkName(d, errors)) {
            SetupValidatorSupport.checkDuplicate(d, SetupValidatorSupport.service().getDepartmentByName(d.getName()),
                    "A department with this name already exists", errors);
        }
    }
}
