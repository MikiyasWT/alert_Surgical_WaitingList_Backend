package org.openmrs.module.surgicalwaitinglist.api.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.openmrs.BaseOpenmrsMetadata;

/**
 * Waiting category for one surgery type, e.g. Day-care "Cat 1" with targetDays 90.
 * sortOrder: 1 = most urgent. Used later to "move up one category" for priority patients.
 */
@Entity(name = "SwlCategory")
@Table(name = "swl_category")
public class Category extends BaseOpenmrsMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "surgery_type", nullable = false, length = 20)
    private SurgeryType surgeryType;

    @Column(name = "target_days", nullable = false)
    private Integer targetDays;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public SurgeryType getSurgeryType() {
        return surgeryType;
    }

    public void setSurgeryType(SurgeryType surgeryType) {
        this.surgeryType = surgeryType;
    }

    public Integer getTargetDays() {
        return targetDays;
    }

    public void setTargetDays(Integer targetDays) {
        this.targetDays = targetDays;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
}
