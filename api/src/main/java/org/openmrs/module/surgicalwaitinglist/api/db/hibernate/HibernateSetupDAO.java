package org.openmrs.module.surgicalwaitinglist.api.db.hibernate;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.FlushMode;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.openmrs.OpenmrsMetadata;
import org.openmrs.api.db.hibernate.DbSessionFactory;
import org.openmrs.module.surgicalwaitinglist.api.db.SetupDAO;
import org.openmrs.module.surgicalwaitinglist.api.model.Category;
import org.openmrs.module.surgicalwaitinglist.api.model.Department;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.Reason;
import org.openmrs.module.surgicalwaitinglist.api.model.ReasonType;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;

public class HibernateSetupDAO implements SetupDAO {

    private DbSessionFactory sessionFactory;

    public void setSessionFactory(DbSessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Criteria criteria(Class<?> type) {
        return sessionFactory.getCurrentSession().createCriteria(type);
    }

    /**
     * For duplicate checks: do not flush pending changes first, otherwise an edit that breaks a
     * unique rule would hit the database (error 500) before the validator can report it nicely (error 400).
     */
    private Criteria lookup(Class<?> type, String name) {
        Criteria c = criteria(type);
        c.setFlushMode(FlushMode.MANUAL);
        c.add(Restrictions.eq("name", name.trim()).ignoreCase());
        return c;
    }

    private static void retiredFilter(Criteria c, boolean includeRetired) {
        if (!includeRetired) {
            c.add(Restrictions.eq("retired", false));
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends OpenmrsMetadata> T getByUuid(Class<T> type, String uuid) {
        return (T) criteria(type).add(Restrictions.eq("uuid", uuid)).uniqueResult();
    }

    @Override
    public <T extends OpenmrsMetadata> T save(T object) {
        sessionFactory.getCurrentSession().saveOrUpdate(object);
        return object;
    }

    @Override
    public void delete(OpenmrsMetadata object) {
        sessionFactory.getCurrentSession().delete(object);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Department> getDepartments(boolean includeRetired) {
        Criteria c = criteria(Department.class);
        retiredFilter(c, includeRetired);
        return c.addOrder(Order.asc("name")).list();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Category> getCategories(SurgeryType surgeryType, boolean includeRetired) {
        Criteria c = criteria(Category.class);
        if (surgeryType != null) {
            c.add(Restrictions.eq("surgeryType", surgeryType));
        }
        retiredFilter(c, includeRetired);
        return c.addOrder(Order.asc("surgeryType")).addOrder(Order.asc("sortOrder"))
                .addOrder(Order.asc("targetDays")).addOrder(Order.asc("name")).list();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Procedure> getProcedures(Department department, String nameContains, SurgeryType surgeryType,
                                         boolean includeRetired) {
        Criteria c = criteria(Procedure.class);
        if (department != null) {
            c.add(Restrictions.eq("department", department));
        }
        if (nameContains != null && !nameContains.trim().isEmpty()) {
            c.add(Restrictions.ilike("name", nameContains.trim(), MatchMode.ANYWHERE));
        }
        if (surgeryType != null) {
            c.add(Restrictions.eq("defaultSurgeryType", surgeryType));
        }
        retiredFilter(c, includeRetired);
        return c.addOrder(Order.asc("name")).list();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Reason> getReasons(ReasonType reasonType, boolean includeRetired) {
        Criteria c = criteria(Reason.class);
        if (reasonType != null) {
            c.add(Restrictions.eq("reasonType", reasonType));
        }
        retiredFilter(c, includeRetired);
        return c.addOrder(Order.asc("reasonType")).addOrder(Order.asc("name")).list();
    }

    @Override
    public Department getDepartmentByName(String name) {
        return (Department) lookup(Department.class, name).setMaxResults(1).uniqueResult();
    }

    @Override
    public Category getCategoryByName(String name, SurgeryType surgeryType) {
        return (Category) lookup(Category.class, name).add(Restrictions.eq("surgeryType", surgeryType))
                .setMaxResults(1).uniqueResult();
    }

    @Override
    public Procedure getProcedureByName(String name, Department department) {
        return (Procedure) lookup(Procedure.class, name).add(Restrictions.eq("department", department))
                .setMaxResults(1).uniqueResult();
    }

    @Override
    public Reason getReasonByName(String name, ReasonType reasonType) {
        return (Reason) lookup(Reason.class, name).add(Restrictions.eq("reasonType", reasonType))
                .setMaxResults(1).uniqueResult();
    }
}
