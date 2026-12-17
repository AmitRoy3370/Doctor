package com.example.demo.Controllers.HospitalControllers;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import com.example.demo.DTOFiles.DoctorsHospitalJoinRequestDTO;
import com.example.demo.DTOFiles.HospitalDTO;
import com.example.demo.Models.Hospitals.DoctorsHospitalJoinRequest;
import com.example.demo.Models.Hospitals.Hospital;
import com.example.demo.Models.UserModels.User;
import com.example.demo.Services.HospitalServices.HospitalService;
import org.springframework.web.bind.annotation.RequestPart;

@RestController
@RequestMapping("/api/hospitals")
public class HospitalController {

	@Autowired
	private HospitalService hospitalService;

	// ==================== UPDATE HOSPITAL ====================
	@PutMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> updateHospital(@RequestPart("hospital") Hospital hospital,
			@RequestParam(value = "files", required = false) MultipartFile[] files,
			@AuthenticationPrincipal User user) {
		try {
			if (user == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized: No user found in token.");
			}
			Hospital updated = hospitalService.updateHospital(hospital, user.getId(), files);
			return ResponseEntity.ok(updated);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (ArithmeticException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== SEND DOCTOR JOIN REQUEST ====================
	@PostMapping("/join-request/{hospitalId}")
	public ResponseEntity<?> sendDoctorJoinRequest(@PathVariable("hospitalId") String hospitalId,
			@AuthenticationPrincipal User user) {
		try {
			if (user == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized: No user found in token.");
			}
			DoctorsHospitalJoinRequest request = hospitalService.sendDoctorJoinRequest(user.getId(), hospitalId);
			return ResponseEntity.status(HttpStatus.CREATED).body(request);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (ArithmeticException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== HANDLE DOCTOR REQUEST ====================
	@PutMapping("/handle-request/{requestId}")
	public ResponseEntity<?> handleDoctorRequest(@PathVariable("requestId") String requestId,
			@RequestParam("status") boolean status, @AuthenticationPrincipal User user) {
		try {
			if (user == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized: No user found in token.");
			}
			Hospital hospital = hospitalService.handleDoctorRequest(user.getId(), requestId, status);
			return ResponseEntity.ok(hospital);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (ArithmeticException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY ID ====================
	@GetMapping("/{id}")
	public ResponseEntity<?> findById(@PathVariable("id") String id) {
		try {
			HospitalDTO dto = hospitalService.findById(id);
			return ResponseEntity.ok(dto);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND ALL ====================
	@GetMapping("/all")
	public ResponseEntity<?> findAll() {
		try {
			List<HospitalDTO> list = hospitalService.findAll();
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY HOSPITAL NAME (EXACT) ====================
	@GetMapping("/by-name")
	public ResponseEntity<?> findByHospitalName(@RequestParam("name") String name) {
		try {
			HospitalDTO dto = hospitalService.findByHospitalNameIgnoreCase(name);
			return ResponseEntity.ok(dto);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY HOSPITAL NAME CONTAINING (LIST)
	// ====================
	@GetMapping("/by-name-contains")
	public ResponseEntity<?> findByHospitalNameContaining(@RequestParam("name") String name) {
		try {
			List<HospitalDTO> list = hospitalService.findByHospitalNameContainingIgnoreCase(name);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY HOSPITAL NAME CONTAINING (PAGINATED)
	// ====================
	@GetMapping("/by-name-contains-paginated")
	public ResponseEntity<?> findByHospitalNameContainingPaginated(@RequestParam("name") String name, Pageable page) {
		try {
			Page<HospitalDTO> result = hospitalService.findByHospitalNameContainingIgnoreCase(name, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY CONTACT EMAIL ====================
	@GetMapping("/by-email")
	public ResponseEntity<?> findByContactEmail(@RequestParam("email") String email) {
		try {
			HospitalDTO dto = hospitalService.findByContactEmail(email);
			return ResponseEntity.ok(dto);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY CONTACT PHONE ====================
	@GetMapping("/by-phone")
	public ResponseEntity<?> findByContactPhone(@RequestParam("phone") String phone) {
		try {
			HospitalDTO dto = hospitalService.findByContactPhone(phone);
			return ResponseEntity.ok(dto);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY OWNER ID ====================
	@GetMapping("/by-owner/{ownerId}")
	public ResponseEntity<?> findByOwnerId(@PathVariable("ownerId") String ownerId) {
		try {
			List<HospitalDTO> list = hospitalService.findByOwnerId(ownerId);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY OWNER ID (PAGINATED) ====================
	@GetMapping("/by-owner-paginated/{ownerId}")
	public ResponseEntity<?> findByOwnerIdPaginated(@PathVariable("ownerId") String ownerId, Pageable page) {
		try {
			Page<HospitalDTO> result = hospitalService.findByOwnerId(ownerId, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY ACCEPTED BY ====================
	@GetMapping("/by-accepted/{acceptedBy}")
	public ResponseEntity<?> findByAcceptedBy(@PathVariable("acceptedBy") String acceptedBy) {
		try {
			List<HospitalDTO> list = hospitalService.findByAcceptedBy(acceptedBy);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY ACCEPTED BY (PAGINATED) ====================
	@GetMapping("/by-accepted-paginated/{acceptedBy}")
	public ResponseEntity<?> findByAcceptedByPaginated(@PathVariable("acceptedBy") String acceptedBy, Pageable page) {
		try {
			Page<HospitalDTO> result = hospitalService.findByAcceptedBy(acceptedBy, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY DOCTORS CONTAINING ====================
	@GetMapping("/by-doctors")
	public ResponseEntity<?> findByDoctorsContaining(@RequestParam("doctors") String doctors) {
		try {
			List<HospitalDTO> list = hospitalService.findByDoctorsContainingIgnoreCase(doctors);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY DOCTORS CONTAINING (PAGINATED)
	// ====================
	@GetMapping("/by-doctors-paginated")
	public ResponseEntity<?> findByDoctorsContainingPaginated(@RequestParam("doctors") String doctors, Pageable page) {
		try {
			Page<HospitalDTO> result = hospitalService.findByDoctorsContainingIgnoreCase(doctors, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY DOCUMENTS CONTAINING ====================
	@GetMapping("/by-documents")
	public ResponseEntity<?> findByDocumentsContaining(@RequestParam("documents") String documents) {
		try {
			List<HospitalDTO> list = hospitalService.findByDocumentsContainingIgnoreCase(documents);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY DOCUMENTS CONTAINING (PAGINATED)
	// ====================
	@GetMapping("/by-documents-paginated")
	public ResponseEntity<?> findByDocumentsContainingPaginated(@RequestParam("documents") String documents,
			Pageable page) {
		try {
			Page<HospitalDTO> result = hospitalService.findByDocumentsContainingIgnoreCase(documents, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY DOCTORS VIA APPLICATION CONTAINING
	// ====================
	@GetMapping("/by-doctors-via-application")
	public ResponseEntity<?> findByDoctorsViaApplicationContaining(
			@RequestParam("doctorsViaApplication") String doctorsViaApplication) {
		try {
			List<HospitalDTO> list = hospitalService
					.findByDoctorsViaApplicationContainingIgnoreCase(doctorsViaApplication);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND BY DOCTORS VIA APPLICATION CONTAINING (PAGINATED)
	// ====================
	@GetMapping("/by-doctors-via-application-paginated")
	public ResponseEntity<?> findByDoctorsViaApplicationContainingPaginated(
			@RequestParam("doctorsViaApplication") String doctorsViaApplication, Pageable page) {
		try {
			Page<HospitalDTO> result = hospitalService
					.findByDoctorsViaApplicationContainingIgnoreCase(doctorsViaApplication, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND REQUESTS BY DOCTORS ID ====================
	@GetMapping("/requests/by-doctor/{doctorsId}")
	public ResponseEntity<?> findRequestsByDoctorsId(@PathVariable("doctorsId") String doctorsId) {
		try {
			List<DoctorsHospitalJoinRequestDTO> list = hospitalService.findByDoctorsId(doctorsId);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND REQUESTS BY DOCTORS ID (PAGINATED)
	// ====================
	@GetMapping("/requests/by-doctor-paginated/{doctorsId}")
	public ResponseEntity<?> findRequestsByDoctorsIdPaginated(@PathVariable("doctorsId") String doctorsId,
			Pageable page) {
		try {
			Page<DoctorsHospitalJoinRequestDTO> result = hospitalService.findByDoctorsId(doctorsId, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND REQUESTS BY HOSPITAL ID ====================
	@GetMapping("/requests/by-hospital/{hospitalId}")
	public ResponseEntity<?> findRequestsByHospitalId(@PathVariable("hospitalId") String hospitalId) {
		try {
			List<DoctorsHospitalJoinRequestDTO> list = hospitalService.findByHospitalId(hospitalId);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND REQUESTS BY HOSPITAL ID (PAGINATED)
	// ====================
	@GetMapping("/requests/by-hospital-paginated/{hospitalId}")
	public ResponseEntity<?> findRequestsByHospitalIdPaginated(@PathVariable("hospitalId") String hospitalId,
			Pageable page) {
		try {
			Page<DoctorsHospitalJoinRequestDTO> result = hospitalService.findByHospitalId(hospitalId, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND REQUESTS BY REQUESTED DATE AFTER
	// ====================
	@GetMapping("/requests/after")
	public ResponseEntity<?> findRequestsByRequestedDateAfter(
			@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant date) {
		try {
			List<DoctorsHospitalJoinRequestDTO> list = hospitalService.findByRequestedDateAfter(date);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND REQUESTS BY REQUESTED DATE AFTER (PAGINATED)
	// ====================
	@GetMapping("/requests/after-paginated")
	public ResponseEntity<?> findRequestsByRequestedDateAfterPaginated(
			@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant date, Pageable page) {
		try {
			Page<DoctorsHospitalJoinRequestDTO> result = hospitalService.findByRequestedDateAfter(date, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND REQUESTS BY REQUESTED DATE BEFORE
	// ====================
	@GetMapping("/requests/before")
	public ResponseEntity<?> findRequestsByRequestedDateBefore(
			@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant date) {
		try {
			List<DoctorsHospitalJoinRequestDTO> list = hospitalService.findByRequestedDateBefore(date);
			return ResponseEntity.ok(list);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== FIND REQUESTS BY REQUESTED DATE BEFORE (PAGINATED)
	// ====================
	@GetMapping("/requests/before-paginated")
	public ResponseEntity<?> findRequestsByRequestedDateBeforePaginated(
			@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant date, Pageable page) {
		try {
			Page<DoctorsHospitalJoinRequestDTO> result = hospitalService.findByRequestedDateBefore(date, page);
			return ResponseEntity.ok(result);
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	// ==================== REMOVE HOSPITAL ====================
	@DeleteMapping("/remove/{id}")
	public ResponseEntity<?> removeHospital(@PathVariable("id") String id, @AuthenticationPrincipal User user) {
		try {
			if (user == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized: No user found in token.");
			}
			boolean removed = hospitalService.removeHospital(id, user.getId());
			if (removed) {
				return ResponseEntity.ok("Hospital removed successfully.");
			} else {
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to remove hospital.");
			}
		} catch (NullPointerException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		} catch (ArithmeticException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
}
