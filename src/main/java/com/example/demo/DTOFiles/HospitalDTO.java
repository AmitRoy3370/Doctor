package com.example.demo.DTOFiles;

import java.io.Serializable;
import java.util.Arrays;

public class HospitalDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 12L;

	private String id;

	private String hospitalName;

	private String contactEmail;

	private String contactPhone;

	private String ownerId, ownerName, acceptedBy, acceptedByName;

	private String[] doctors;

	private String[] doctorsName, doctordsViaApplication;

	private String[] specialities;

	private String[] documents;

	public HospitalDTO(String id, String hospitalName, String contactEmail, String contactPhone, String ownerId,
			String ownerName, String[] doctors, String[] doctorsName, String[] documents) {
		super();
		this.id = id;
		this.hospitalName = hospitalName;
		this.contactEmail = contactEmail;
		this.contactPhone = contactPhone;
		this.ownerId = ownerId;
		this.ownerName = ownerName;
		this.doctors = doctors;
		this.doctorsName = doctorsName;
		this.documents = documents;
	}

	public HospitalDTO() {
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

	public String getOwnerName() {
		return ownerName;
	}

	public void setOwnerName(String ownerName) {
		this.ownerName = ownerName;
	}

	public String[] getDoctors() {
		return doctors;
	}

	public void setDoctors(String[] doctors) {
		this.doctors = doctors;
	}

	public String[] getDoctorsName() {
		return doctorsName;
	}

	public void setDoctorsName(String[] doctorsName) {
		this.doctorsName = doctorsName;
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

	public String[] getDoctordsViaApplication() {
		return doctordsViaApplication;
	}

	public void setDoctordsViaApplication(String[] doctordsViaApplication) {
		this.doctordsViaApplication = doctordsViaApplication;
	}

	public String[] getSpecialities() {
		return specialities;
	}

	public void setSpecialities(String[] specialities) {
		this.specialities = specialities;
	}

	public String getAcceptedBy() {
		return acceptedBy;
	}

	public void setAcceptedBy(String acceptedBy) {
		this.acceptedBy = acceptedBy;
	}

	public String getAcceptedByName() {
		return acceptedByName;
	}

	public void setAcceptedByName(String acceptedByName) {
		this.acceptedByName = acceptedByName;
	}

	@Override
	public String toString() {
		return "HospitalDTO [id=" + id + ", hospitalName=" + hospitalName + ", contactEmail=" + contactEmail
				+ ", contactPhone=" + contactPhone + ", ownerId=" + ownerId + ", ownerName=" + ownerName
				+ ", acceptedBy=" + acceptedBy + ", acceptedByName=" + acceptedByName + ", doctors="
				+ Arrays.toString(doctors) + ", doctorsName=" + Arrays.toString(doctorsName)
				+ ", doctordsViaApplication=" + Arrays.toString(doctordsViaApplication) + ", specialities="
				+ specialities + ", documents=" + Arrays.toString(documents) + "]";
	}

}
