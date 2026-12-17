package com.example.demo.Repositories.HospitalRepositories;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.Models.Hospitals.DoctorsHospitalJoinRequest;

@Repository
public interface DoctorsHospitalJoinRequestRepository extends JpaRepository<DoctorsHospitalJoinRequest, String> {

	@Query("SELECT d FROM DoctorsHospitalJoinRequest d WHERE d.doctorsId = :doctorsId")
	public List<DoctorsHospitalJoinRequest> findByDoctorsId(@Param("doctorsId") String doctorsId);

	@Query("SELECT d FROM DoctorsHospitalJoinRequest d WHERE d.doctorsId = :doctorsId")
	public Page<DoctorsHospitalJoinRequest> findByDoctorsId(@Param("doctorsId") String doctorsId, Pageable page);

	@Query("SELECT d FROM DoctorsHospitalJoinRequest d WHERE d.hospitalId = :hospitalId")
	public List<DoctorsHospitalJoinRequest> findByHospitalId(@Param("hospitalId") String hospitalId);

	@Query("SELECT d FROM DoctorsHospitalJoinRequest d WHERE d.hospitalId = :hospitalId")
	public Page<DoctorsHospitalJoinRequest> findByHospitalId(@Param("hospitalId") String hospitalId, Pageable page);

	@Query("SELECT d FROM DoctorsHospitalJoinRequest d WHERE d.requestedDate >= :requestedDate")
	public List<DoctorsHospitalJoinRequest> findByRequestedDateAfter(@Param("requestedDate") Instant requestedDate);

	@Query("SELECT d FROM DoctorsHospitalJoinRequest d WHERE d.requestedDate >= :requestedDate")
	public Page<DoctorsHospitalJoinRequest> findByRequestedDateAfter(@Param("requestedDate") Instant requestedDate,
			Pageable page);

	@Query("SELECT d FROM DoctorsHospitalJoinRequest d WHERE d.requestedDate <= :requestedDate")
	public List<DoctorsHospitalJoinRequest> findByRequestedDateBefore(@Param("requestedDate") Instant requestedDate);

	@Query("SELECT d FROM DoctorsHospitalJoinRequest d WHERE d.requestedDate <= :requestedDate")
	public Page<DoctorsHospitalJoinRequest> findByRequestedDateBefore(@Param("requestedDate") Instant requestedDate,
			Pageable page);

}