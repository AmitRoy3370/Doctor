package com.example.demo.Controllers.HospitalControllers;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.DTOFiles.HospitalJoinRequestDTO;
import com.example.demo.Models.Hospitals.Hospital;
import com.example.demo.Models.Hospitals.HospitalJoinRequest;
import com.example.demo.Models.UserModels.User;
import com.example.demo.Services.HospitalServices.HospitalJoinRequestService;

@RestController
@RequestMapping("/api/hospital-join-requests")
public class HospitalJoinRequestController {

	@Autowired
	private HospitalJoinRequestService service;

	// ---------------------------------------------------------------------
	// Helper: build a Pageable from request params
	// ---------------------------------------------------------------------

	private Pageable buildPageable(int page, int size, String sortBy, String direction) {

		Sort sort = "desc".equalsIgnoreCase(direction) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();

		return PageRequest.of(page, size, sort);
	}

	// ---------------------------------------------------------------------
	// WRITE operations (userId comes from @AuthenticationPrincipal User)
	// ---------------------------------------------------------------------

	@PostMapping(value = "/send", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> sendRequest(@AuthenticationPrincipal User user,
			@RequestPart("request") HospitalJoinRequest request,
			@RequestPart(value = "files", required = false) MultipartFile[] files) {

		try {

			if (user == null) {

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body("Authentication required to send hospital join request...");

			}

			MultipartFile[] safeFiles = files == null ? new MultipartFile[0] : files;

			HospitalJoinRequest saved = service.sendRequest(request, user.getId(), safeFiles);

			return ResponseEntity.status(HttpStatus.CREATED).body(saved);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

		} catch (ArithmeticException e) {

			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to send request: " + e.getMessage());

		}
	}

	@PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> updateRequest(@AuthenticationPrincipal User user, @PathVariable String id,
			@RequestPart("request") HospitalJoinRequest request,
			@RequestPart(value = "files", required = false) MultipartFile[] files) {

		try {

			if (user == null) {

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body("Authentication required to update hospital join request...");

			}

			MultipartFile[] safeFiles = files == null ? new MultipartFile[0] : files;

			HospitalJoinRequest updated = service.updateRequest(request, id, user.getId(), safeFiles);

			return ResponseEntity.ok(updated);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

		} catch (ArithmeticException e) {

			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to update request: " + e.getMessage());

		}
	}

	@PostMapping("/handle/{id}")
	public ResponseEntity<?> handleRequest(@AuthenticationPrincipal User user, @PathVariable String id) {

		try {

			if (user == null) {

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body("Authentication required to handle hospital join request...");

			}

			Hospital hospital = service.handleRequest(id, user.getId());

			return ResponseEntity.status(HttpStatus.CREATED).body(hospital);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

		} catch (ArithmeticException e) {

			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to handle request: " + e.getMessage());

		}
	}

	@DeleteMapping("/remove/{id}")
	public ResponseEntity<?> removeRequest(@AuthenticationPrincipal User user, @PathVariable String id) {

		try {

			if (user == null) {

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body("Authentication required to remove hospital join request...");

			}

			boolean removed = service.removeRequest(id, user.getId());

			if (!removed) {

				return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No such hospital join request found...");

			}

			return ResponseEntity.ok("Hospital join request removed successfully...");

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

		} catch (ArithmeticException e) {

			return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to remove request: " + e.getMessage());

		}
	}

	// ---------------------------------------------------------------------
	// READ operations - NON-paginated (single / list)
	// ---------------------------------------------------------------------

	@GetMapping("/{id}")
	public ResponseEntity<?> findById(@PathVariable String id) {

		try {

			HospitalJoinRequestDTO dto = service.findById(id);

			return ResponseEntity.ok(dto);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to fetch request: " + e.getMessage());

		}
	}

	@GetMapping("/all")
	public ResponseEntity<?> findAll() {

		try {

			List<HospitalJoinRequestDTO> list = service.findAll();

			return ResponseEntity.ok(list);

		} catch (NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to fetch requests: " + e.getMessage());

		}
	}

	@GetMapping("/by-name")
	public ResponseEntity<?> findByHospitalName(@RequestParam String hospitalName) {

		try {

			HospitalJoinRequestDTO dto = service.findByHospitalNameIgnoreCase(hospitalName);

			return ResponseEntity.ok(dto);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to fetch request: " + e.getMessage());

		}
	}

	@GetMapping("/by-email")
	public ResponseEntity<?> findByContactEmail(@RequestParam String contactEmail) {

		try {

			HospitalJoinRequestDTO dto = service.findByContactEmail(contactEmail);

			return ResponseEntity.ok(dto);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to fetch request: " + e.getMessage());

		}
	}

	@GetMapping("/by-phone")
	public ResponseEntity<?> findByContactPhone(@RequestParam String contactPhone) {

		try {

			HospitalJoinRequestDTO dto = service.findByContactPhone(contactPhone);

			return ResponseEntity.ok(dto);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to fetch request: " + e.getMessage());

		}
	}

	@GetMapping("/by-owner/{ownerId}")
	public ResponseEntity<?> findByOwnerId(@PathVariable String ownerId) {

		try {

			List<HospitalJoinRequestDTO> list = service.findByOwnerId(ownerId);

			return ResponseEntity.ok(list);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to fetch requests: " + e.getMessage());

		}
	}

	// ---------------------------------------------------------------------
	// READ operations - NON-paginated search (kept for backwards-compat)
	// ---------------------------------------------------------------------

	@GetMapping("/search/by-name")
	public ResponseEntity<?> findByHospitalNameContaining(@RequestParam String hospitalName) {

		try {

			List<HospitalJoinRequestDTO> list = service.findByHospitalNameContainingIgnoreCase(hospitalName);

			return ResponseEntity.ok(list);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	@GetMapping("/search/by-doctors")
	public ResponseEntity<?> findByDoctors(@RequestParam String doctors) {

		try {

			List<HospitalJoinRequestDTO> list = service.findByDoctorsContainingIgnoreCase(doctors);

			return ResponseEntity.ok(list);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	@GetMapping("/search/by-documents")
	public ResponseEntity<?> findByDocuments(@RequestParam String documents) {

		try {

			List<HospitalJoinRequestDTO> list = service.findByDocumentsContainingIgnoreCase(documents);

			return ResponseEntity.ok(list);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	@GetMapping("/search/by-doctors-via-application")
	public ResponseEntity<?> findByDoctorsViaApplication(@RequestParam String doctorsViaApplication) {

		try {

			List<HospitalJoinRequestDTO> list = service
					.findByDoctorsViaApplicationContainingIgnoreCase(doctorsViaApplication);

			return ResponseEntity.ok(list);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	@GetMapping("/search/by-speciality")
	public ResponseEntity<?> findBySpeciality(@RequestParam String speciality) {

		try {

			List<HospitalJoinRequestDTO> list = service.findBySpecialityContainingIgnoreCase(speciality);

			return ResponseEntity.ok(list);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	// ---------------------------------------------------------------------
	// READ operations - PAGINATED
	// ---------------------------------------------------------------------

	@GetMapping("/page/all")
	public ResponseEntity<?> findAllPaginated(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, @RequestParam(defaultValue = "hospitalName") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {

		try {

			Pageable pageable = buildPageable(page, size, sortBy, direction);

			Page<HospitalJoinRequestDTO> result = service.findAll(pageable);

			return ResponseEntity.ok(result);

		} catch (NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to fetch requests: " + e.getMessage());

		}
	}

	@GetMapping("/page/search/by-name")
	public ResponseEntity<?> findByHospitalNameContainingPaginated(@RequestParam String hospitalName,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
			@RequestParam(defaultValue = "hospitalName") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {

		try {

			Pageable pageable = buildPageable(page, size, sortBy, direction);

			Page<HospitalJoinRequestDTO> result = service.findByHospitalNameContainingIgnoreCase(hospitalName,
					pageable);

			return ResponseEntity.ok(result);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	@GetMapping("/page/search/by-doctors")
	public ResponseEntity<?> findByDoctorsPaginated(@RequestParam String doctors,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
			@RequestParam(defaultValue = "hospital_name") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {

		try {

			Pageable pageable = buildPageable(page, size, sortBy, direction);

			Page<HospitalJoinRequestDTO> result = service.findByDoctorsContainingIgnoreCase(doctors, pageable);

			return ResponseEntity.ok(result);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	@GetMapping("/page/search/by-documents")
	public ResponseEntity<?> findByDocumentsPaginated(@RequestParam String documents,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
			@RequestParam(defaultValue = "hospitalName") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {

		try {

			Pageable pageable = buildPageable(page, size, sortBy, direction);

			Page<HospitalJoinRequestDTO> result = service.findByDocumentsContainingIgnoreCase(documents, pageable);

			return ResponseEntity.ok(result);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	@GetMapping("/page/search/by-doctors-via-application")
	public ResponseEntity<?> findByDoctorsViaApplicationPaginated(@RequestParam String doctorsViaApplication,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
			@RequestParam(defaultValue = "hospitalName") String sortBy,
			@RequestParam(defaultValue = "asc") String direction) {

		try {

			Pageable pageable = buildPageable(page, size, sortBy, direction);

			Page<HospitalJoinRequestDTO> result = service
					.findByDoctorsViaApplicationContainingIgnoreCase(doctorsViaApplication, pageable);

			return ResponseEntity.ok(result);

		} catch (NullPointerException | NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to search requests: " + e.getMessage());

		}
	}

	// ---------------------------------------------------------------------
	// Global fallback for anything that slips past the per-method try/catch
	// ---------------------------------------------------------------------

	@ExceptionHandler(Exception.class)
	public ResponseEntity<?> handleUncaught(Exception e) {

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unexpected error: " + e.getMessage());

	}
}
