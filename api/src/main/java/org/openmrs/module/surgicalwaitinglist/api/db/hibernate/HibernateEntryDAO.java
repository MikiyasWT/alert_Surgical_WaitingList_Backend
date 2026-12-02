package org.openmrs.module.surgicalwaitinglist.api.db.hibernate;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.openmrs.Patient;
import org.openmrs.api.db.hibernate.DbSessionFactory;
import org.openmrs.module.surgicalwaitinglist.api.db.EntryDAO;
import org.openmrs.module.surgicalwaitinglist.api.model.Entry;
import org.openmrs.module.surgicalwaitinglist.api.model.EntryStatus;
import org.openmrs.module.surgicalwaitinglist.api.model.EntryStatusHistory;
import org.openmrs.module.surgicalwaitinglist.api.model.Procedure;
import org.openmrs.module.surgicalwaitinglist.api.model.Side;
import org.openmrs.module.surgicalwaitinglist.api.model.SurgeryType;

public class HibernateEntryDAO implements EntryDAO {

    private DbSessionFactory sessionFactory;

    public void setSessionFactory(DbSessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    private Criteria criteria() {
        return sessionFactory.getCurrentSession().createCriteria(Entry.class);
    }

    @Override
    public Entry save(Entry entry) {
        sessionFactory.getCurrentSession().saveOrUpdate(entry);
        return entry;
    }

    @Override
    public EntryStatusHistory saveHistory(EntryStatusHistory history) {
        sessionFactory.getCurrentSession().saveOrUpdate(history);
        return history;
    }

    @Override
    public Entry getByUuid(String uuid) {
        return (Entry) criteria().add(Restrictions.eq("uuid", uuid)).uniqueResult();
    }

    @Override
    public Entry findOpenDuplicate(Patient patient, Procedure procedure, Side side) {
        Criteria c = criteria();
        c.add(Restrictions.eq("patient", patient));
        c.add(Restrictions.eq("procedure", procedure));
        c.add(Restrictions.eq("side", side));
        c.add(Restrictions.eq("voided", false));
        c.add(Restrictions.not(Restrictions.in("status", new EntryStatus[] { EntryStatus.OPERATED, EntryStatus.REMOVED })));
        c.setMaxResults(1);
        return (Entry) c.uniqueResult();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Entry> getEntries(Patient patient, SurgeryType surgeryType, EntryStatus status, boolean includeVoided) {
        Criteria c = criteria();
        if (patient != null) {
            c.add(Restrictions.eq("patient", patient));
        }
        if (surgeryType != null) {
            c.add(Restrictions.eq("surgeryType", surgeryType));
        }
        if (status != null) {
            c.add(Restrictions.eq("status", status));
        }
        if (!includeVoided) {
            c.add(Restrictions.eq("voided", false));
        }
        c.addOrder(Order.desc("requestedOn"));
        return c.list();
    }
}
