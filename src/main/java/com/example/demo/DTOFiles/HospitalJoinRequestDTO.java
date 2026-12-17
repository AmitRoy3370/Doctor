package com.example.demo.DTOFiles;

import java.io.Serializable;
import java.util.Arrays;

public class HospitalJoinRequestDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 11L;

	private String id;

	private String hospitalName;

	private String contactEmail;

	private String contactPhone;

	private String ownerId, ownerName;

	private String[] doctors;

	private String[] doctorsName, doctorsViaApplication;

	private String[] documents;

	private String[] specialist;

	public HospitalJoinRequestDTO(String id, String hospitalName, String contactEmail, String contactPhone,
			String ownerId, String ownerName, String[] doctors, String[] doctorsName, String[] doctorsViaApplication,
			String[] documents) {
		super();
		this.id = id;
		this.hospitalName = hospitalName;
		this.contactEmail = contactEmail;
		this.contactPhone = contactPhone;
		this.ownerId = ownerId;
		this.ownerName = ownerName;
		this.doctors = doctors;
		this.doctorsName = doctorsName;
		this.doctorsViaApplication = doctorsViaApplication;
		this.documents = documents;
	}

	public HospitalJoinRequestDTO() {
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

	public String[] getDoctorsViaApplication() {
		return doctorsViaApplication;
	}

	public void setDoctorsViaApplication(String[] doctorsViaApplication) {
		this.doctorsViaApplication = doctorsViaApplication;
	}

	public String[] getSpecialist() {
		return specialist;
	}

	public void setSpecialist(String[] specialist) {
		this.specialist = specialist;
	}

	@Override
	public String toString() {
		return "HospitalJoinRequestDTO [id=" + id + ", hospitalName=" + hospitalName + ", contactEmail=" + contactEmail
				+ ", contactPhone=" + contactPhone + ", ownerId=" + ownerId + ", ownerName=" + ownerName + ", doctors="
				+ Arrays.toString(doctors) + ", doctorsName=" + Arrays.toString(doctorsName)
				+ ", doctorsViaApplication=" + Arrays.toString(doctorsViaApplication) + ", documents="
				+ Arrays.toString(documents) + ", specialist=" + Arrays.toString(specialist) + "]";
	}

}
