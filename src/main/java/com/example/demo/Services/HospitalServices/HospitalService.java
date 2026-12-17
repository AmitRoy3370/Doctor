package com.example.demo.Services.HospitalServices;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.DTOFiles.DoctorsHospitalJoinRequestDTO;
import com.example.demo.DTOFiles.HospitalDTO;
import com.example.demo.Models.Hospitals.DoctorsHospitalJoinRequest;
import com.example.demo.Models.Hospitals.Hospital;

public interface HospitalService {

	public Hospital updateHospital(Hospital hospital, String userId, MultipartFile files[]);

	public DoctorsHospitalJoinRequest sendDoctorJoinRequest(String userId, String id);

	public Hospital handleDoctorRequest(String userId, String id, boolean status);

	public HospitalDTO findById(String id);

	public List<HospitalDTO> findAll();

	public HospitalDTO findByHospitalNameIgnoreCase(String hospitalName);

	public List<HospitalDTO> findByHospitalNameContainingIgnoreCase(String hospitalName);

	public Page<HospitalDTO> findByHospitalNameContainingIgnoreCase(String hospitalName, Pageable page);

	public HospitalDTO findByContactEmail(String contactEmail);

	public HospitalDTO findByContactPhone(String contactPhone);

	public List<HospitalDTO> findByOwnerId(String ownerId);

	public Page<HospitalDTO> findByOwnerId(String ownerId, Pageable page);

	public List<HospitalDTO> findByAcceptedBy(String acceptedBy);

	public Page<HospitalDTO> findByAcceptedBy(String acceptedBy, Pageable page);

	public List<HospitalDTO> findByDoctorsContainingIgnoreCase(String doctors);

	public Page<HospitalDTO> findByDoctorsContainingIgnoreCase(String doctors, Pageable page);

	public List<HospitalDTO> findByDocumentsContainingIgnoreCase(String documents);

	public Page<HospitalDTO> findByDocumentsContainingIgnoreCase(String documents, Pageable page);

	public List<HospitalDTO> findByDoctorsViaApplicationContainingIgnoreCase(String doctorsViaApplication);

	public Page<HospitalDTO> findByDoctorsViaApplicationContainingIgnoreCase(String doctorsViaApplication,
			Pageable page);

	public List<DoctorsHospitalJoinRequestDTO> findByDoctorsId(String doctorsId);

	public Page<DoctorsHospitalJoinRequestDTO> findByDoctorsId(String doctorsId, Pageable page);

	public List<DoctorsHospitalJoinRequestDTO> findByHospitalId(String hospitalId);

	public Page<DoctorsHospitalJoinRequestDTO> findByHospitalId(String hospitalId, Pageable page);

	public List<DoctorsHospitalJoinRequestDTO> findByRequestedDateAfter(Instant requestedDate);

	public Page<DoctorsHospitalJoinRequestDTO> findByRequestedDateAfter(Instant requestedDate, Pageable page);

	public List<DoctorsHospitalJoinRequestDTO> findByRequestedDateBefore(@Param("requestedDate") Instant requestedDate);

	public Page<DoctorsHospitalJoinRequestDTO> findByRequestedDateBefore(@Param("requestedDate") Instant requestedDate,
			Pageable page);

	public boolean removeHospital(String id, String userId);

}
