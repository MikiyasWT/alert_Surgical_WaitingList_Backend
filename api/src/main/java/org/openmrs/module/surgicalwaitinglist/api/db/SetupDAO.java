package org.openmrs.module.surgicalwaitinglist.api.db;

import java.util.List;

import org.openmrs.OpenmrsMetadata;
import org.openmrs.module.surgicalwaitinglist.api.model.Category;
import org.openmrs.module.surgicalwaitinglist.api.model.Department;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.Reason;
import org.openmrs.module.surgicalwaitinglist.api.model.ReasonType;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;

/** Database access for the setup lists. Only the service calls this. */
public interface SetupDAO {

    <T extends OpenmrsMetadata> T getByUuid(Class<T> type, String uuid);

    <T extends OpenmrsMetadata> T save(T object);

    void delete(OpenmrsMetadata object);

    List<Department> getDepartments(boolean includeRetired);

    /** surgeryType null = all types. */
    List<Category> getCategories(SurgeryType surgeryType, boolean includeRetired);

    /** department / nameContains / surgeryType may be null = no filter. */
    List<Procedure> getProcedures(Department department, String nameContains, SurgeryType surgeryType,
                                  boolean includeRetired);

    /** reasonType null = all lists. */
    List<Reason> getReasons(ReasonType reasonType, boolean includeRetired);

    // Exact-name lookups (retired included), used by validators to block duplicates
    Department getDepartmentByName(String name);

    Category getCategoryByName(String name, SurgeryType surgeryType);

    Procedure getProcedureByName(String name, Department department);

    Reason getReasonByName(String name, ReasonType reasonType);
}
