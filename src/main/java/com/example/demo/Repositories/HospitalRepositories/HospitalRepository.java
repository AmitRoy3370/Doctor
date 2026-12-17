package com.example.demo.Repositories.HospitalRepositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.Models.Hospitals.Hospital;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, String> {

    @Query("SELECT h FROM hospital h WHERE LOWER(h.hospitalName) = LOWER(:hospitalName)")
    Hospital findByHospitalNameIgnoreCase(@Param("hospitalName") String hospitalName);

    @Query("SELECT h FROM hospital h WHERE LOWER(h.hospitalName) LIKE LOWER(CONCAT('%', :hospitalName, '%'))")
    List<Hospital> findByHospitalNameContainingIgnoreCase(@Param("hospitalName") String hospitalName);

    @Query("SELECT h FROM hospital h WHERE LOWER(h.hospitalName) LIKE LOWER(CONCAT('%', :hospitalName, '%'))")
    Page<Hospital> findByHospitalNameContainingIgnoreCase(@Param("hospitalName") String hospitalName,
            Pageable page);

    @Query("SELECT h FROM hospital h WHERE h.contactEmail = :contactEmail")
    Hospital findByContactEmail(@Param("contactEmail") String contactEmail);

    @Query("SELECT h FROM hospital h WHERE h.contactPhone = :contactPhone")
    Hospital findByContactPhone(@Param("contactPhone") String contactPhone);

    @Query("SELECT h FROM hospital h WHERE h.ownerId = :ownerId")
    List<Hospital> findByOwnerId(@Param("ownerId") String ownerId);

    @Query("SELECT h FROM hospital h WHERE h.ownerId = :ownerId")
    Page<Hospital> findByOwnerId(@Param("ownerId") String ownerId, Pageable page);

    @Query("SELECT h FROM hospital h WHERE h.acceptedBy = :acceptedBy")
    List<Hospital> findByAcceptedBy(@Param("acceptedBy") String acceptedBy);

    @Query("SELECT h FROM hospital h WHERE h.acceptedBy = :acceptedBy")
    Page<Hospital> findByAcceptedBy(@Param("acceptedBy") String acceptedBy, Pageable page);

    @Query(value = "SELECT * FROM \"hospital\" h "
            + "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctors, '%')))",
            nativeQuery = true)
    List<Hospital> findByDoctorsContainingIgnoreCase(@Param("doctors") String doctors);

    @Query(value = "SELECT * FROM \"hospital\" h "
            + "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctors, '%')))",
            countQuery = "SELECT count(*) FROM \"hospital\" h "
                    + "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctors, '%')))",
            nativeQuery = true)
    Page<Hospital> findByDoctorsContainingIgnoreCase(@Param("doctors") String doctors, Pageable page);

    @Query(value = "SELECT * FROM \"hospital\" h "
            + "WHERE EXISTS (SELECT 1 FROM unnest(h.documents) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :documents, '%')))",
            nativeQuery = true)
    List<Hospital> findByDocumentsContainingIgnoreCase(@Param("documents") String documents);

    @Query(value = "SELECT * FROM \"hospital\" h "
            + "WHERE EXISTS (SELECT 1 FROM unnest(h.documents) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :documents, '%')))",
            countQuery = "SELECT count(*) FROM \"hospital\" h "
                    + "WHERE EXISTS (SELECT 1 FROM unnest(h.documents) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :documents, '%')))",
            nativeQuery = true)
    Page<Hospital> findByDocumentsContainingIgnoreCase(@Param("documents") String documents, Pageable page);

    @Query(value = "SELECT * FROM \"hospital\" h "
            + "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors_via_application) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctorsViaApplication, '%')))",
            nativeQuery = true)
    List<Hospital> findByDoctorsViaApplicationContainingIgnoreCase(
            @Param("doctorsViaApplication") String doctorsViaApplication);

    @Query(value = "SELECT * FROM \"hospital\" h "
            + "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors_via_application) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctorsViaApplication, '%')))",
            countQuery = "SELECT count(*) FROM \"hospital\" h "
                    + "WHERE EXISTS (SELECT 1 FROM unnest(h.doctors_via_application) AS d WHERE LOWER(d) LIKE LOWER(CONCAT('%', :doctorsViaApplication, '%')))",
            nativeQuery = true)
    Page<Hospital> findByDoctorsViaApplicationContainingIgnoreCase(
            @Param("doctorsViaApplication") String doctorsViaApplication, Pageable page);
}