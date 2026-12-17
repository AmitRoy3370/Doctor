package com.example.demo.Models.Hospitals;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Table(name = "\"doctors_hospital_join_request\"")
@Entity
public class DoctorsHospitalJoinRequest implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = 13L;

	@Id
	@Column(name = "id", updatable = false, nullable = false)
	private String id;

	@Column(name = "\"hospital_id\"", updatable = true, nullable = false)
	private String hospitalId;

	@Column(name = "\"doctors_id\"", updatable = true, nullable = false)
	private String doctorsId;

	@Column(name = "\"requested_date\"", updatable = true, nullable = false)
	private Instant requestedDate = Instant.now();

	public DoctorsHospitalJoinRequest(String hospitalId, String doctorsId, Instant requestedDate) {
		super();
		this.hospitalId = hospitalId;
		this.doctorsId = doctorsId;
		this.requestedDate = requestedDate;
	}

	public DoctorsHospitalJoinRequest() {
		super();
	}

	@PrePersist
	public void generateId() {

		setId(UUID.randomUUID().toString());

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

	public String getDoctorsId() {
		return doctorsId;
	}

	public void setDoctorsId(String doctorsId) {
		this.doctorsId = doctorsId;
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
		return "DoctorsHospitalJoinRequest [id=" + id + ", hospitalId=" + hospitalId + ", doctorsId=" + doctorsId
				+ ", requestedDate=" + requestedDate + "]";
	}

}
