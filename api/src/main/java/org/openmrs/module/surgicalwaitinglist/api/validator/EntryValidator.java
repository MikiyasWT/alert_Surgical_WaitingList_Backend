package org.openmrs.module.surgicalwaitinglist.api.validator;

import org.apache.commons.lang.StringUtils;
import org.openmrs.annotation.Handler;
import org.openmrs.module.surgicalwaitinglist.api.model.Category;
import org.openmrs.module.surgicalwaitinglist.api.model.Entry;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

/** Checks a doctor's request before it is saved. The appointment date is filled in afterwards. */
@Handler(supports = { Entry.class }, order = 50)
public class EntryValidator implements Validator {

    @Override
    public boolean supports(Class<?> clazz) {
        return Entry.class.isAssignableFrom(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Entry entry = (Entry) target;
        if (entry.getId() != null) {
            return;
        }
        if (entry.getPatient() == null) {
            errors.rejectValue("patient", "error.null", "Patient is required");
        }
        if (entry.getProvider() == null) {
            errors.rejectValue("provider", "error.null", "The logged-in user has no provider record");
        }
        Procedure procedure = entry.getProcedure();
        if (procedure == null) {
            errors.rejectValue("procedure", "error.null", "Procedure is required");
            return;
        }
        if (Boolean.TRUE.equals(procedure.getRetired())) {
            errors.rejectValue("procedure", "error.invalid", "This procedure is retired");
        }
        Category category = procedure.getDefaultCategory();
        if (category == null) {
            errors.rejectValue("procedure", "error.null",
                    "This procedure has no category, so the appointment date cannot be calculated");
        } else if (category.getTargetDays() == null || category.getTargetDays() < 1) {
            errors.rejectValue("procedure", "error.invalid", "This procedure's category has no target days");
        } else if (procedure.getDefaultSurgeryType() != null
                && category.getSurgeryType() != procedure.getDefaultSurgeryType()) {
            errors.rejectValue("procedure", "error.invalid",
                    "This procedure's category is " + category.getSurgeryType()
                            + " but the procedure is " + procedure.getDefaultSurgeryType());
        }
        if (entry.getSurgeryType() != null && procedure.getDefaultSurgeryType() != null
                && entry.getSurgeryType() != procedure.getDefaultSurgeryType()) {
            errors.rejectValue("surgeryType", "error.invalid",
                    "This procedure is " + procedure.getDefaultSurgeryType()
                            + ". Request it from that disposition, or pick another procedure.");
        }
        if (StringUtils.isBlank(entry.getDiagnosis())) {
            errors.rejectValue("diagnosis", "error.null", "Diagnosis is required");
        } else if (entry.getDiagnosis().trim().length() > 256) {
            errors.rejectValue("diagnosis", "error.invalid", "Diagnosis cannot be longer than 256 characters");
        }
        if (entry.getNote() != null && entry.getNote().length() > 300) {
            errors.rejectValue("note", "error.invalid", "The note cannot be longer than 300 characters");
        }
        if (entry.getVisit() != null && entry.getPatient() != null
                && entry.getVisit().getPatient() != null
                && !entry.getVisit().getPatient().equals(entry.getPatient())) {
            errors.rejectValue("visit", "error.invalid", "This visit is for a different patient");
        }
    }
}
