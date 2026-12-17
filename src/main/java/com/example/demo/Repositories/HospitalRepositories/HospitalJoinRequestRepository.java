package com.example.demo.Repositories.HospitalRepositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.Models.Hospitals.HospitalJoinRequest;

@Repository
public interface HospitalJoinRequestRepository extends JpaRepository<HospitalJoinRequest, String> {

	@Query("SELECT h FROM hospital_join_request h WHERE LOWER(h.hospitalName) = LOWER(:hospitalName)")
	public HospitalJoinRequest findByHospitalNameIgnoreCase(@Param("hospitalName") String hospitalName);

	@Query("SELECT h FROM hospital_join_request h WHERE LOWER(h.hospitalName) LIKE LOWER(CONCAT('%', :hospitalName, '%'))")
	public List<HospitalJoinRequest> findByHospitalNameContainingIgnoreCase(@Param("hospitalName") String hospitalName);

	@Query("SELECT h FROM hospital_join_request h WHERE h.contactEmail = :contactEmail")
	public HospitalJoinRequest findByContactEmail(@Param("contactEmail") String contactEmail);

	@Query("SELECT h FROM hospital_join_request h WHERE h.contactPhone = :contactPhone")
	public HospitalJoinRequest findByContactPhone(@Param("contactPhone") String contactPhone);

	@Query("SELECT h FROM hospital_join_request h WHERE h.ownerId = :ownerId")
	public List<HospitalJoinRequest> findByOwnerId(@Param("ownerId") String ownerId);

	@Query(value = "SELECT * FROM \"hospital_join_request\" h "
			+ "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctors, '%')))", nativeQuery = true)
	public List<HospitalJoinRequest> findByDoctorsContainingIgnoreCase(@Param("doctors") String doctors);

	@Query(value = "SELECT * FROM \"hospital_join_request\" h "
			+ "WHERE EXISTS (SELECT 1 FROM unnest(h.speciality) as d where lower(d) like lower(concat('%', :speciality, '%')))", nativeQuery = true)
	public List<HospitalJoinRequest> findBySpecialityContainingIgnoreCase(@Param("speciality") String speciality);

	@Query(value = "SELECT * FROM \"hospital_join_request\" h "
			+ "WHERE EXISTS (SELECT 1 FROM unnest(h.documents) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :documents, '%')))", nativeQuery = true)
	public List<HospitalJoinRequest> findByDocumentsContainingIgnoreCase(@Param("documents") String documents);

	@Query(value = "SELECT * FROM \"hospital_join_request\" h "
			+ "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors_via_application) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctorsViaApplication, '%')))", nativeQuery = true)
	public List<HospitalJoinRequest> findByDoctorsViaApplicationContainingIgnoreCase(
			@Param("doctorsViaApplication") String doctorsViaApplication);

	@Query("SELECT h FROM hospital_join_request h WHERE LOWER(h.hospitalName) LIKE LOWER(CONCAT('%', :hospitalName, '%'))")
	public Page<HospitalJoinRequest> findByHospitalNameContainingIgnoreCase(@Param("hospitalName") String hospitalName,
			Pageable pageable);

	@Query(value = "SELECT * FROM \"hospital_join_request\" h "
			+ "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctors, '%')))", countQuery = "SELECT count(*) FROM \"hospital_join_request\" h "
					+ "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctors, '%')))", nativeQuery = true)
	public Page<HospitalJoinRequest> findByDoctorsContainingIgnoreCase(@Param("doctors") String doctors,
			Pageable pageable);

	@Query(value = "SELECT * FROM \"hospital_join_request\" h "
			+ "WHERE EXISTS (SELECT 1 FROM unnest(h.documents) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :documents, '%')))", countQuery = "SELECT count(*) FROM \"hospital_join_request\" h "
					+ "WHERE EXISTS (SELECT 1 FROM unnest(h.documents) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :documents, '%')))", nativeQuery = true)
	public Page<HospitalJoinRequest> findByDocumentsContainingIgnoreCase(@Param("documents") String documents,
			Pageable pageable);

	@Query(value = "SELECT * FROM \"hospital_join_request\" h "
			+ "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors_via_application) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctorsViaApplication, '%')))", countQuery = "SELECT count(*) FROM \"hospital_join_request\" h "
					+ "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors_via_application) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctorsViaApplication, '%')))", nativeQuery = true)
	public Page<HospitalJoinRequest> findByDoctorsViaApplicationContainingIgnoreCase(
			@Param("doctorsViaApplication") String doctorsViaApplication, Pageable pageable);

	@Override
	@Query("SELECT h FROM hospital_join_request h")
	public Page<HospitalJoinRequest> findAll(Pageable pageable);

}
