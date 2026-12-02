package org.openmrs.module.surgicalwaitinglist.api.model;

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

import org.openmrs.BaseOpenmrsMetadata;

/** A surgical procedure offered by a department, with the surgery type and category it normally gets. */
@Entity(name = "SwlProcedure")
@Table(name = "swl_procedure")
public class Procedure extends BaseOpenmrsMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "procedure_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(name = "default_surgery_type", nullable = false, length = 20)
    private SurgeryType defaultSurgeryType;

    @ManyToOne
    @JoinColumn(name = "default_category_id")
    private Category defaultCategory;

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public SurgeryType getDefaultSurgeryType() {
        return defaultSurgeryType;
    }

    public void setDefaultSurgeryType(SurgeryType defaultSurgeryType) {
        this.defaultSurgeryType = defaultSurgeryType;
    }

    public Category getDefaultCategory() {
        return defaultCategory;
    }

    public void setDefaultCategory(Category defaultCategory) {
        this.defaultCategory = defaultCategory;
    }
}
