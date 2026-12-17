package com.example.demo.Models.Hospitals;

import java.io.Serializable;
import java.util.Arrays;
import java.util.UUID;

import org.hibernate.annotations.Type;

import io.hypersistence.utils.hibernate.type.array.StringArrayType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity(name = "hospital")
@Table(name = "\"hospital\"")
public class Hospital implements Serializable {

	private static final long serialVersionUID = 10L;

	@Id
	@Column(name = "id", updatable = false, nullable = false)
	private String id;

	@Column(name = "\"hospital_name\"", updatable = true, nullable = false, unique = true)
	private String hospitalName;

	@Column(name = "\"contact_email\"", updatable = true, nullable = false, unique = true)
	private String contactEmail;

	@Column(name = "\"contact_phone\"", updatable = true, nullable = false, unique = true)
	private String contactPhone;

	@Column(name = "\"owner_id\"", updatable = true, nullable = false)
	private String ownerId;

	@Type(StringArrayType.class)
	@Column(name = "doctors", updatable = true, columnDefinition = "text[]")
	private String[] doctors = new String[0];

	@Type(StringArrayType.class)
	@Column(name = "\"doctors_via_application\"", updatable = true, nullable = true, columnDefinition = "text[]")
	private String[] doctorsViaApplication = new String[0];

	@Type(StringArrayType.class)
	@Column(name = "speciality", updatable = true, nullable = false, columnDefinition = "text[]")
	private String[] speciality = new String[0];

	@Type(StringArrayType.class)
	@Column(name = "documents", updatable = true, columnDefinition = "text[]")
	private String[] documents = new String[0];

	@Column(name = "\"accepted_by\"", updatable = true, nullable = false)
	private String acceptedBy;

	@PrePersist
	private void generateId() {
		if (this.id == null || this.id.isBlank()) {
			this.id = UUID.randomUUID().toString();
		}
		if (this.doctors == null) {
			this.doctors = new String[0];
		}
		if (this.doctorsViaApplication == null) {
			this.doctorsViaApplication = new String[0];
		}
		if (this.speciality == null) {
			this.speciality = new String[0];
		}
		if (this.documents == null) {
			this.documents = new String[0];
		}
	}

	public Hospital(String hospitalName, String contactEmail, String contactPhone, String ownerId, String[] doctors,
			String[] doctorsViaApplication, String[] speciality, String[] documents, String acceptedBy) {
		super();
		this.hospitalName = hospitalName;
		this.contactEmail = contactEmail;
		this.contactPhone = contactPhone;
		this.ownerId = ownerId;
		this.doctors = doctors;
		this.doctorsViaApplication = doctorsViaApplication;
		this.speciality = speciality;
		this.documents = documents;
		this.acceptedBy = acceptedBy;
	}

	public Hospital() {
		super();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getHospitalName() {
		return hospitalName;
	}

	public void setHospitalName(String hospitalName) {
		this.hospitalName = hospitalName;
	}

	public String getContactEmail() {
		return contactEmail;
	}

	public void setContactEmail(String contactEmail) {
		this.contactEmail = contactEmail;
	}

	public String getContactPhone() {
		return contactPhone;
	}

	public void setContactPhone(String contactPhone) {
		this.contactPhone = contactPhone;
	}

	public String getOwnerId() {
		return ownerId;
	}

	public void setOwnerId(String ownerId) {
		this.ownerId = ownerId;
	}

	public String[] getDoctors() {
		return doctors;
	}

	public void setDoctors(String[] doctors) {
		this.doctors = doctors;
	}

	public String[] getDocuments() {
		return documents;
	}

	public void setDocuments(String[] documents) {
		this.documents = documents;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	public String[] getDoctorsViaApplication() {
		return doctorsViaApplication;
	}

	public void setDoctorsViaApplication(String[] doctorsViaApplication) {
		this.doctorsViaApplication = doctorsViaApplication;
	}

	public String[] getSpeciality() {
		return speciality;
	}

	public void setSpeciality(String[] speciality) {
		this.speciality = speciality;
	}

	public String getAcceptedBy() {
		return acceptedBy;
	}

	public void setAcceptedBy(String acceptedBy) {
		this.acceptedBy = acceptedBy;
	}

	@Override
	public String toString() {
		return "Hospital [id=" + id + ", hospitalName=" + hospitalName + ", contactEmail=" + contactEmail
				+ ", contactPhone=" + contactPhone + ", ownerId=" + ownerId + ", doctors=" + Arrays.toString(doctors)
				+ ", doctorsViaApplication=" + Arrays.toString(doctorsViaApplication) + ", speciality="
				+ Arrays.toString(speciality) + ", documents=" + Arrays.toString(documents) + ", acceptedBy="
				+ acceptedBy + "]";
	}

}
