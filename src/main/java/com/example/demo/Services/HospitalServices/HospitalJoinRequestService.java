package com.example.demo.Services.HospitalServices;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.DTOFiles.HospitalJoinRequestDTO;
import com.example.demo.Models.Hospitals.Hospital;
import com.example.demo.Models.Hospitals.HospitalJoinRequest;

public interface HospitalJoinRequestService {

	public HospitalJoinRequest sendRequest(HospitalJoinRequest request, String userId, MultipartFile files[]);

	public HospitalJoinRequest updateRequest(HospitalJoinRequest request, String id, String userId, MultipartFile files[]);

	public HospitalJoinRequestDTO findById(String id);

	public List<HospitalJoinRequestDTO> findAll();

	public HospitalJoinRequestDTO findByHospitalNameIgnoreCase(String hospitalName);

	public List<HospitalJoinRequestDTO> findByHospitalNameContainingIgnoreCase(String hospitalName);

	public HospitalJoinRequestDTO findByContactEmail(String contactEmail);

	public HospitalJoinRequestDTO findByContactPhone(String contactPhone);
	
	public List<HospitalJoinRequestDTO> findByOwnerId(String ownerId);

	public List<HospitalJoinRequestDTO> findByDoctorsContainingIgnoreCase(String doctors);

	public List<HospitalJoinRequestDTO> findByDocumentsContainingIgnoreCase(String documents);

	public List<HospitalJoinRequestDTO> findByDoctorsViaApplicationContainingIgnoreCase(String doctorsViaApplication);

	public Hospital handleRequest(String id, String userId);
	
	public List<HospitalJoinRequestDTO> findBySpecialityContainingIgnoreCase(@Param("speciality")String speciality);
	
	public boolean removeRequest(String id, String userId);
	
	public Page<HospitalJoinRequestDTO> findByHospitalNameContainingIgnoreCase(String hospitalName,
			Pageable pageable);
	
	public Page<HospitalJoinRequestDTO> findByDoctorsContainingIgnoreCase(String doctors,
			Pageable pageable);
	
	public Page<HospitalJoinRequestDTO> findByDocumentsContainingIgnoreCase(String documents,
			Pageable pageable);
	
	public Page<HospitalJoinRequestDTO> findByDoctorsViaApplicationContainingIgnoreCase(
			 String doctorsViaApplication, Pageable pageable);

	public Page<HospitalJoinRequestDTO> findAll(Pageable pageable);
	
}
