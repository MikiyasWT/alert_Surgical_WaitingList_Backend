package org.openmrs.module.surgicalwaitinglist.api;

import java.util.List;

import org.openmrs.annotation.Authorized;
import org.openmrs.api.OpenmrsService;
import org.openmrs.module.surgicalwaitinglist.SwlConstants;
import org.openmrs.module.surgicalwaitinglist.api.model.Category;
import org.openmrs.module.surgicalwaitinglist.api.model.Department;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.Reason;
import org.openmrs.module.surgicalwaitinglist.api.model.ReasonType;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;
import org.springframework.transaction.annotation.Transactional;

/**
 * Setup lists: departments, categories, procedures and coded reasons.
 * Reading needs "View Surgical Waiting List"; changing needs "Manage Surgical Waiting List Setup".
 * Use: Context.getService(SetupService.class)
 */
@Transactional
public interface SetupService extends OpenmrsService {

    // ---- Departments ----
    @Transactional(readOnly = true)
    @Authorized({ SwlConstants.PRIV_VIEW, SwlConstants.PRIV_REQUEST })
    Department getDepartmentByUuid(String uuid);

    @Transactional(readOnly = true)
    @Authorized({ SwlConstants.PRIV_VIEW, SwlConstants.PRIV_REQUEST })
    List<Department> getDepartments(boolean includeRetired);

    @Authorized(SwlConstants.PRIV_MANAGE_SETUP)
    Department saveDepartment(Department department);

    @Authorized(SwlConstants.PRIV_MANAGE_SETUP)
    void purgeDepartment(Department department);

    // ---- Categories ----
    @Transactional(readOnly = true)
    @Authorized({ SwlConstants.PRIV_VIEW, SwlConstants.PRIV_REQUEST })
    Category getCategoryByUuid(String uuid);

    @Transactional(readOnly = true)
    @Authorized({ SwlConstants.PRIV_VIEW, SwlConstants.PRIV_REQUEST })
    List<Category> getCategories(SurgeryType surgeryType, boolean includeRetired);

    @Authorized(SwlConstants.PRIV_MANAGE_SETUP)
    Category saveCategory(Category category);

    @Authorized(SwlConstants.PRIV_MANAGE_SETUP)
    void purgeCategory(Category category);

    // ---- Procedures ----
    @Transactional(readOnly = true)
    @Authorized({ SwlConstants.PRIV_VIEW, SwlConstants.PRIV_REQUEST })
    Procedure getProcedureByUuid(String uuid);

    @Transactional(readOnly = true)
    @Authorized({ SwlConstants.PRIV_VIEW, SwlConstants.PRIV_REQUEST })
    List<Procedure> getProcedures(Department department, String nameContains, SurgeryType surgeryType,
                                  boolean includeRetired);

    @Authorized(SwlConstants.PRIV_MANAGE_SETUP)
    Procedure saveProcedure(Procedure procedure);

    @Authorized(SwlConstants.PRIV_MANAGE_SETUP)
    void purgeProcedure(Procedure procedure);

    // ---- Reasons ----
    @Transactional(readOnly = true)
    @Authorized({ SwlConstants.PRIV_VIEW, SwlConstants.PRIV_REQUEST })
    Reason getReasonByUuid(String uuid);

    @Transactional(readOnly = true)
    @Authorized({ SwlConstants.PRIV_VIEW, SwlConstants.PRIV_REQUEST })
    List<Reason> getReasons(ReasonType reasonType, boolean includeRetired);

    @Authorized(SwlConstants.PRIV_MANAGE_SETUP)
    Reason saveReason(Reason reason);

    @Authorized(SwlConstants.PRIV_MANAGE_SETUP)
    void purgeReason(Reason reason);

    // ---- Duplicate checks (used by the validators) ----
    @Transactional(readOnly = true)
    Department getDepartmentByName(String name);

    @Transactional(readOnly = true)
    Category getCategoryByName(String name, SurgeryType surgeryType);

    @Transactional(readOnly = true)
    Procedure getProcedureByName(String name, Department department);

    @Transactional(readOnly = true)
    Reason getReasonByName(String name, ReasonType reasonType);
}
