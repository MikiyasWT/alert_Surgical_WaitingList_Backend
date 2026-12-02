package org.openmrs.module.surgicalwaitinglist.api.impl;

import java.util.List;

import org.openmrs.api.impl.BaseOpenmrsService;
import org.openmrs.module.surgicalwaitinglist.api.SetupService;
import org.openmrs.module.surgicalwaitinglist.api.db.SetupDAO;
import org.openmrs.module.surgicalwaitinglist.api.model.Category;
import org.openmrs.module.surgicalwaitinglist.api.model.Department;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.Reason;
import org.openmrs.module.surgicalwaitinglist.api.model.ReasonType;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;

/**
 * Note: creator/dateCreated/uuid and retiredBy/dateRetired are filled in automatically by OpenMRS
 * (RequiredDataAdvice) when a save... method is called, and the validators run before saving.
 */
public class SetupServiceImpl extends BaseOpenmrsService implements SetupService {

    private SetupDAO dao;

    public void setDao(SetupDAO dao) {
        this.dao = dao;
    }

    // ---- Departments ----
    @Override
    public Department getDepartmentByUuid(String uuid) {
        return dao.getByUuid(Department.class, uuid);
    }

    @Override
    public List<Department> getDepartments(boolean includeRetired) {
        return dao.getDepartments(includeRetired);
    }

    @Override
    public Department saveDepartment(Department department) {
        return dao.save(department);
    }

    @Override
    public void purgeDepartment(Department department) {
        dao.delete(department);
    }

    // ---- Categories ----
    @Override
    public Category getCategoryByUuid(String uuid) {
        return dao.getByUuid(Category.class, uuid);
    }

    @Override
    public List<Category> getCategories(SurgeryType surgeryType, boolean includeRetired) {
        return dao.getCategories(surgeryType, includeRetired);
    }

    @Override
    public Category saveCategory(Category category) {
        return dao.save(category);
    }

    @Override
    public void purgeCategory(Category category) {
        dao.delete(category);
    }

    // ---- Procedures ----
    @Override
    public Procedure getProcedureByUuid(String uuid) {
        return dao.getByUuid(Procedure.class, uuid);
    }

    @Override
    public List<Procedure> getProcedures(Department department, String nameContains, SurgeryType surgeryType,
                                         boolean includeRetired) {
        return dao.getProcedures(department, nameContains, surgeryType, includeRetired);
    }

    @Override
    public Procedure saveProcedure(Procedure procedure) {
        return dao.save(procedure);
    }

    @Override
    public void purgeProcedure(Procedure procedure) {
        dao.delete(procedure);
    }

    // ---- Reasons ----
    @Override
    public Reason getReasonByUuid(String uuid) {
        return dao.getByUuid(Reason.class, uuid);
    }

    @Override
    public List<Reason> getReasons(ReasonType reasonType, boolean includeRetired) {
        return dao.getReasons(reasonType, includeRetired);
    }

    @Override
    public Reason saveReason(Reason reason) {
        return dao.save(reason);
    }

    @Override
    public void purgeReason(Reason reason) {
        dao.delete(reason);
    }

    // ---- Duplicate checks ----
    @Override
    public Department getDepartmentByName(String name) {
        return dao.getDepartmentByName(name);
    }

    @Override
    public Category getCategoryByName(String name, SurgeryType surgeryType) {
        return dao.getCategoryByName(name, surgeryType);
    }

    @Override
    public Procedure getProcedureByName(String name, Department department) {
        return dao.getProcedureByName(name, department);
    }

    @Override
    public Reason getReasonByName(String name, ReasonType reasonType) {
        return dao.getReasonByName(name, reasonType);
    }
}
