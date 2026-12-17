package com.example.demo.DTOFiles;

import java.io.Serializable;
import java.time.Instant;

public class DoctorsHospitalJoinRequestDTO implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 14L;

	private String id;

	private String hospitalId, hospitalName;

	private String doctorsId, doctorsName;

	private Instant requestedDate = Instant.now();

	public DoctorsHospitalJoinRequestDTO(String id, String hospitalId, String hospitalName, String doctorsId,
			String doctorsName, Instant requestedDate) {
		super();
		this.id = id;
		this.hospitalId = hospitalId;
		this.hospitalName = hospitalName;
		this.doctorsId = doctorsId;
		this.doctorsName = doctorsName;
		this.requestedDate = requestedDate;
	}

	public DoctorsHospitalJoinRequestDTO() {
		super();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getHospitalId() {
		return hospitalId;
	}

	public void setHospitalId(String hospitalId) {
		this.hospitalId = hospitalId;
	}

	public String getHospitalName() {
		return hospitalName;
	}

	public void setHospitalName(String hospitalName) {
		this.hospitalName = hospitalName;
	}

	public String getDoctorsId() {
		return doctorsId;
	}

	public void setDoctorsId(String doctorsId) {
		this.doctorsId = doctorsId;
	}

	public String getDoctorsName() {
		return doctorsName;
	}

	public void setDoctorsName(String doctorsName) {
		this.doctorsName = doctorsName;
	}

	public Instant getRequestedDate() {
		return requestedDate;
	}

	public void setRequestedDate(Instant requestedDate) {
		this.requestedDate = requestedDate;
	}

	public static long getSerialversionuid() {
		return serialVersionUID;
	}

	@Override
	public String toString() {
		return "DoctorsHospitalJoinRequestDTO [id=" + id + ", hospitalId=" + hospitalId + ", hospitalName="
				+ hospitalName + ", doctorsId=" + doctorsId + ", doctorsName=" + doctorsName + ", requestedDate="
				+ requestedDate + "]";
	}

}
