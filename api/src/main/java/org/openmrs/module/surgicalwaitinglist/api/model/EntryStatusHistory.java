package org.openmrs.module.surgicalwaitinglist.api.model;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.openmrs.BaseOpenmrsObject;
import org.openmrs.User;

/** One status change on an entry. The first row has no previous status: the doctor just requested it. */
@Entity(name = "SwlEntryStatusHistory")
@Table(name = "swl_entry_status_history")
public class EntryStatusHistory extends BaseOpenmrsObject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "entry_id", nullable = false)
    private Entry entry;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 40)
    private EntryStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 40)
    private EntryStatus newStatus;

    @Column(name = "reason", length = 300)
    private String reason;

    @ManyToOne(optional = false)
    @JoinColumn(name = "changed_by", nullable = false)
    private User changedBy;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "changed_at", nullable = false)
    private Date changedAt;

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public Entry getEntry() {
        return entry;
    }

    public void setEntry(Entry entry) {
        this.entry = entry;
    }

    public EntryStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(EntryStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public EntryStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(EntryStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public User getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(User changedBy) {
        this.changedBy = changedBy;
    }

    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }
}
