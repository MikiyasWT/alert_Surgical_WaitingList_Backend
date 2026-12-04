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

import org.openmrs.BaseOpenmrsData;
import org.openmrs.Patient;
import org.openmrs.Provider;
import org.openmrs.User;
import org.openmrs.Visit;

/**
 * One surgery request. Patient link stays on OpenMRS; sex/birthdate/phone/address are
 * snapshotted onto this row when the doctor requests, and are not edited later.
 * Appointment date is today plus the category's target days.
 */
@Entity(name = "SwlEntry")
@Table(name = "swl_entry")
public class Entry extends BaseOpenmrsData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "entry_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "visit_id")
    private Visit visit;

    @Column(name = "visit_type", length = 50)
    private String visitType;

    @Column(name = "is_inpatient", nullable = false)
    private boolean inpatient;

    @ManyToOne(optional = false)
    @JoinColumn(name = "procedure_id", nullable = false)
    private Procedure procedure;

    @ManyToOne(optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne
    @JoinColumn(name = "previous_category_id")
    private Category previousCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "surgery_type", nullable = false, length = 20)
    private SurgeryType surgeryType;

    @Enumerated(EnumType.STRING)
    @Column(name = "side", nullable = false, length = 10)
    private Side side;

    @Column(name = "diagnosis", nullable = false, length = 256)
    private String diagnosis;

    @Column(name = "note", length = 300)
    private String note;

    @ManyToOne(optional = false)
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;

    @Column(name = "sent_from", length = 255)
    private String sentFrom;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "appointment_date", nullable = false)
    private Date appointmentDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "requested_on", nullable = false)
    private Date requestedOn;

    @Temporal(TemporalType.DATE)
    @Column(name = "listing_date", nullable = false)
    private Date listingDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "target_date", nullable = false)
    private Date targetDate;

    @Column(name = "phone", length = 20)
    private String phone;

    /** M/F (and OpenMRS gender codes) copied from the patient at request time. */
    @Column(name = "patient_sex", length = 10)
    private String patientSex;

    /** Birth date copied from the patient at request time. Age is calculated from this. */
    @Temporal(TemporalType.DATE)
    @Column(name = "patient_birthdate")
    private Date patientBirthdate;

    @Column(name = "alternative_phone", length = 20)
    private String alternativePhone;

    @Column(name = "emergency_contact_name", length = 120)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Column(name = "region", length = 48)
    private String region;

    @Column(name = "zone", length = 48)
    private String zone;

    @Column(name = "woreda", length = 48)
    private String woreda;

    @Column(name = "kebele", length = 48)
    private String kebele;

    @Column(name = "house_number", length = 48)
    private String houseNumber;

    @Column(name = "is_vip", nullable = false)
    private boolean vip;

    @Column(name = "vip_note", length = 300)
    private String vipNote;

    @Column(name = "payment_type", length = 50)
    private String paymentType;

    @Column(name = "priority", nullable = false)
    private boolean priority;

    @ManyToOne
    @JoinColumn(name = "priority_reason_id")
    private Reason priorityReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "anesthesia_status", nullable = false, length = 20)
    private AnesthesiaStatus anesthesiaStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 40)
    private EntryStatus status;

    @Column(name = "return_note", length = 300)
    private String returnNote;

    @ManyToOne
    @JoinColumn(name = "removal_reason_id")
    private Reason removalReason;

    @ManyToOne
    @JoinColumn(name = "not_ready_reason_id")
    private Reason notReadyReason;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "consent_on")
    private Date consentOn;

    @ManyToOne
    @JoinColumn(name = "consent_by")
    private User consentBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "consent_method", length = 20)
    private ConsentMethod consentMethod;

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Visit getVisit() {
        return visit;
    }

    public void setVisit(Visit visit) {
        this.visit = visit;
    }

    public String getVisitType() {
        return visitType;
    }

    public void setVisitType(String visitType) {
        this.visitType = visitType;
    }

    public boolean isInpatient() {
        return inpatient;
    }

    public void setInpatient(boolean inpatient) {
        this.inpatient = inpatient;
    }

    public Procedure getProcedure() {
        return procedure;
    }

    public void setProcedure(Procedure procedure) {
        this.procedure = procedure;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Category getPreviousCategory() {
        return previousCategory;
    }

    public void setPreviousCategory(Category previousCategory) {
        this.previousCategory = previousCategory;
    }

    public SurgeryType getSurgeryType() {
        return surgeryType;
    }

    public void setSurgeryType(SurgeryType surgeryType) {
        this.surgeryType = surgeryType;
    }

    public Side getSide() {
        return side;
    }

    public void setSide(Side side) {
        this.side = side;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Provider getProvider() {
        return provider;
    }

    public void setProvider(Provider provider) {
        this.provider = provider;
    }

    public String getSentFrom() {
        return sentFrom;
    }

    public void setSentFrom(String sentFrom) {
        this.sentFrom = sentFrom;
    }

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(Date appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public Date getRequestedOn() {
        return requestedOn;
    }

    public void setRequestedOn(Date requestedOn) {
        this.requestedOn = requestedOn;
    }

    public Date getListingDate() {
        return listingDate;
    }

    public void setListingDate(Date listingDate) {
        this.listingDate = listingDate;
    }

    public Date getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(Date targetDate) {
        this.targetDate = targetDate;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPatientSex() {
        return patientSex;
    }

    public void setPatientSex(String patientSex) {
        this.patientSex = patientSex;
    }

    public Date getPatientBirthdate() {
        return patientBirthdate;
    }

    public void setPatientBirthdate(Date patientBirthdate) {
        this.patientBirthdate = patientBirthdate;
    }

    public String getAlternativePhone() {
        return alternativePhone;
    }

    public void setAlternativePhone(String alternativePhone) {
        this.alternativePhone = alternativePhone;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public void setEmergencyContactName(String emergencyContactName) {
        this.emergencyContactName = emergencyContactName;
    }

    public String getEmergencyContactPhone() {
        return emergencyContactPhone;
    }

    public void setEmergencyContactPhone(String emergencyContactPhone) {
        this.emergencyContactPhone = emergencyContactPhone;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getWoreda() {
        return woreda;
    }

    public void setWoreda(String woreda) {
        this.woreda = woreda;
    }

    public String getKebele() {
        return kebele;
    }

    public void setKebele(String kebele) {
        this.kebele = kebele;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public void setHouseNumber(String houseNumber) {
        this.houseNumber = houseNumber;
    }

    public boolean isVip() {
        return vip;
    }

    public void setVip(boolean vip) {
        this.vip = vip;
    }

    public String getVipNote() {
        return vipNote;
    }

    public void setVipNote(String vipNote) {
        this.vipNote = vipNote;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public boolean isPriority() {
        return priority;
    }

    public void setPriority(boolean priority) {
        this.priority = priority;
    }

    public Reason getPriorityReason() {
        return priorityReason;
    }

    public void setPriorityReason(Reason priorityReason) {
        this.priorityReason = priorityReason;
    }

    public AnesthesiaStatus getAnesthesiaStatus() {
        return anesthesiaStatus;
    }

    public void setAnesthesiaStatus(AnesthesiaStatus anesthesiaStatus) {
        this.anesthesiaStatus = anesthesiaStatus;
    }

    public EntryStatus getStatus() {
        return status;
    }

    public void setStatus(EntryStatus status) {
        this.status = status;
    }

    public String getReturnNote() {
        return returnNote;
    }

    public void setReturnNote(String returnNote) {
        this.returnNote = returnNote;
    }

    public Reason getRemovalReason() {
        return removalReason;
    }

    public void setRemovalReason(Reason removalReason) {
        this.removalReason = removalReason;
    }

    public Reason getNotReadyReason() {
        return notReadyReason;
    }

    public void setNotReadyReason(Reason notReadyReason) {
        this.notReadyReason = notReadyReason;
    }

    public Date getConsentOn() {
        return consentOn;
    }

    public void setConsentOn(Date consentOn) {
        this.consentOn = consentOn;
    }

    public User getConsentBy() {
        return consentBy;
    }

    public void setConsentBy(User consentBy) {
        this.consentBy = consentBy;
    }

    public ConsentMethod getConsentMethod() {
        return consentMethod;
    }

    public void setConsentMethod(ConsentMethod consentMethod) {
        this.consentMethod = consentMethod;
    }
}
