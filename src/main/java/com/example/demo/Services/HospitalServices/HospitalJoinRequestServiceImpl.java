package com.example.demo.Services.HospitalServices;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.Configs.SupabaseProperties;
import com.example.demo.CyclicCleaner.Cleaner;
import com.example.demo.DTOFiles.HospitalJoinRequestDTO;

import com.example.demo.Models.DoctorsModels.Doctor;
import com.example.demo.Models.Hospitals.Hospital;
import com.example.demo.Models.Hospitals.HospitalJoinRequest;
import com.example.demo.Models.UserModels.User;
import com.example.demo.Models.UserModels.UserTypes;
import com.example.demo.Repositories.DoctorsRepository.DoctorRepository;
import com.example.demo.Repositories.HospitalRepositories.HospitalJoinRequestRepository;
import com.example.demo.Repositories.HospitalRepositories.HospitalRepository;
import com.example.demo.Repositories.UserRepositories.UserRepository;
import com.example.demo.Repositories.UserRepositories.UserTypeRepository;
import com.example.demo.Services.SupabaseServices.SupabaseStorageService;

import java.util.Arrays;
import java.util.HashMap;

@Service
public class HospitalJoinRequestServiceImpl implements HospitalJoinRequestService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserTypeRepository typeRepository;

	@Autowired
	private HospitalJoinRequestRepository requestRepository;

	@Autowired
	private HospitalRepository hospitalRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private SupabaseStorageService supabaseStorageService;

	@Autowired
	private SupabaseProperties supabaseProperties;

	@Autowired
	private Cleaner cleaner;

	private static final String cacheValue = "DoctorJoinRequest";

	private static final Tika TIKA = new Tika();

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public HospitalJoinRequest sendRequest(HospitalJoinRequest request, String userId, MultipartFile files[]) {

		if (request == null || userId == null || !request.getOwnerId().equals(userId)) {

			throw new NullPointerException("False request...");

		}

		User user = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		UserTypes type = null;

		try {

			type = typeRepository.findByUserId(user.getId());

			if (type == null) {

				throw new Exception();

			}

			boolean isHospitalOwner = type.getType().stream().anyMatch(e -> e.name().equals("HOSPITAL_OWNER"));

			if (!isHospitalOwner) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException(
					"You must have to take the role hospital owner to send request at here...");

		}

		try {

			HospitalJoinRequest hospitalJoinRequest = requestRepository
					.findByHospitalNameIgnoreCase(request.getHospitalName());

			if (hospitalJoinRequest != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Hospital name already exists...");

		} catch (Exception e) {

		}

		try {

			Hospital hospital = hospitalRepository.findByHospitalNameIgnoreCase(request.getHospitalName());

			if (hospital != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Hospital name already exist....");

		} catch (Exception e) {

		}

		try {

			HospitalJoinRequest hospitalJoinRequest = requestRepository.findByContactEmail(request.getContactEmail());

			if (hospitalJoinRequest != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact mail already exist....");

		} catch (Exception e) {

		}

		try {

			Hospital hospital = hospitalRepository.findByContactEmail(request.getContactEmail());

			if (hospital != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact mail already exist....");

		} catch (Exception e) {

		}

		try {

			HospitalJoinRequest hospitalJoinRequest = requestRepository.findByContactPhone(request.getContactPhone());

			if (hospitalJoinRequest != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact phone already exist....");

		} catch (Exception e) {

		}

		try {

			Hospital hospital = hospitalRepository.findByContactPhone(request.getContactPhone());

			if (hospital != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact mail already exist....");

		} catch (Exception e) {

		}

		try {

			if (request.getSpeciality() == null || request.getSpeciality().length == 0) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException(
					"Hospital must have to input the diseases type that mentioned which kind of service they provides...");

		}

		try {

			int count = request.getDoctorsViaApplication().length;

			List<Doctor> list = doctorRepository.findAllById(List.of(request.getDoctorsViaApplication()));

			if (count != list.size()) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("Given doctor info is not valid...");

		}

		List<String> attachmentUrl = new ArrayList<>();

		for (String i : request.getDocuments()) {

			try {

				if (supabaseStorageService.isValidSupabaseUrl(i)) {

					attachmentUrl.add(i);

				}

			} catch (Exception e) {

				System.out.println(e.getMessage());

			}

		}

		for (MultipartFile i : files) {

			if (i != null && !i.isEmpty()) {

				String attachmentId = uploadAttachment(i, user.getUserName());

				if (attachmentId != null) {

					attachmentUrl.add(attachmentId);

				}

			}

		}

		String attachments[] = new String[attachmentUrl.size()];

		int index = 0;

		for (String i : attachmentUrl) {

			attachments[index++] = i;

		}

		request.setDocuments(attachments);

		request = requestRepository.save(request);

		if (request == null) {

			throw new ArithmeticException("Hospital request not send....");

		}

		return request;

	}

	@Override
	@CacheEvict(value = cacheValue, allEntries = true)
	public HospitalJoinRequest updateRequest(HospitalJoinRequest request, String id, String userId,
			MultipartFile files[]) {

		if (id == null || request == null || userId == null || !request.getOwnerId().equals(userId)) {

			throw new NullPointerException("False request...");

		}

		User user = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		UserTypes type = null;

		try {

			type = typeRepository.findByUserId(user.getId());

			if (type == null) {

				throw new Exception();

			}

			boolean isHospitalOwner = type.getType().stream().anyMatch(e -> e.name().equals("HOSPITAL_OWNER"));

			if (!isHospitalOwner) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException(
					"You must have to take the role hospital owner to send request at here...");

		}

		HospitalJoinRequest joinRequest = null;

		try {

			joinRequest = requestRepository.findById(id).get();

			if (joinRequest == null) {

				throw new Exception();

			}

			if (!joinRequest.getOwnerId().equals(user.getId())) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

		try {

			HospitalJoinRequest hospitalJoinRequest = requestRepository
					.findByHospitalNameIgnoreCase(request.getHospitalName());

			if (hospitalJoinRequest != null) {

				if (!hospitalJoinRequest.getId().equals(id)) {

					throw new ArithmeticException();

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Hospital name already exists...");

		} catch (Exception e) {

		}

		try {

			Hospital hospital = hospitalRepository.findByHospitalNameIgnoreCase(request.getHospitalName());

			if (hospital != null) {

				// if (!hospital.getId().equals(id)) {

				throw new ArithmeticException();

				// }

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Hospital name already exist....");

		} catch (Exception e) {

		}

		try {

			HospitalJoinRequest hospitalJoinRequest = requestRepository.findByContactEmail(request.getContactEmail());

			if (hospitalJoinRequest != null) {

				if (!hospitalJoinRequest.getId().equals(id)) {

					throw new ArithmeticException();

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact mail already exist....");

		} catch (Exception e) {

		}

		try {

			Hospital hospital = hospitalRepository.findByContactEmail(request.getContactEmail());

			if (hospital != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact mail already exist....");

		} catch (Exception e) {

		}

		try {

			HospitalJoinRequest hospitalJoinRequest = requestRepository.findByContactPhone(request.getContactPhone());

			if (hospitalJoinRequest != null) {

				if (!hospitalJoinRequest.getId().equals(id)) {

					throw new ArithmeticException();

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact phone already exist....");

		} catch (Exception e) {

		}

		try {

			Hospital hospital = hospitalRepository.findByContactPhone(request.getContactPhone());

			if (hospital != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact mail already exist....");

		} catch (Exception e) {

		}

		try {

			if (request.getSpeciality() == null || request.getSpeciality().length == 0) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException(
					"Hospital must have to input the diseases type that mentioned which kind of service they provides...");

		}

		try {

			int count = request.getDoctorsViaApplication().length;

			List<Doctor> list = doctorRepository.findAllById(List.of(request.getDoctorsViaApplication()));

			if (count != list.size()) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("Given doctor info is not valid...");

		}

		List<String> attachmentUrl = new ArrayList<>();

		for (String i : request.getDocuments()) {

			try {

				if (supabaseStorageService.isValidSupabaseUrl(i)) {

					attachmentUrl.add(i);

				}

			} catch (Exception e) {

				System.out.println(e.getMessage());

			}

		}

		try {

			String urlPrefix = "https://uuqcmhsbjbjnsmwqagvs.supabase.co/storage/v1/object/public/doctor_join_request_attachment/";

			for (String i : joinRequest.getDocuments()) {

				String fileName = i.split(urlPrefix)[1];

				System.out.println("file name:- " + fileName);

				if (Arrays.asList(request.getDocuments()).contains(i)) {

				} else {

					supabaseStorageService.deleteFile(supabaseProperties.getBucket().getDoctorJoinRequestattachment(),
							fileName);

				}

			}

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		for (MultipartFile i : files) {

			if (i != null && !i.isEmpty()) {

				String attachmentId = uploadAttachment(i, user.getUserName());

				if (attachmentId != null) {

					attachmentUrl.add(attachmentId);

				}

			}

		}

		String attachments[] = new String[attachmentUrl.size()];

		int index = 0;

		for (String i : attachmentUrl) {

			attachments[index++] = i;

		}

		request.setDocuments(attachments);

		request.setId(id);

		request = requestRepository.save(request);

		if (request == null) {

			throw new ArithmeticException("Hospital request not send....");

		}

		return request;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findById_' + #id")
	public HospitalJoinRequestDTO findById(String id) {

		if (id == null) {

			throw new NullPointerException("False request...");

		}

		HospitalJoinRequest list = requestRepository.findById(id).get();

		if (list == null) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAll'")
	public List<HospitalJoinRequestDTO> findAll() {

		List<HospitalJoinRequest> list = requestRepository.findAll();

		if (list == null || list.isEmpty()) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByHospitalName_' + #hospitalName")
	public HospitalJoinRequestDTO findByHospitalNameIgnoreCase(String hospitalName) {

		if (hospitalName == null) {

			throw new NullPointerException("False request...");

		}

		HospitalJoinRequest list = requestRepository.findByHospitalNameIgnoreCase(hospitalName);

		if (list == null) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByHospitalNamePrefix_' + #hospitalName")
	public List<HospitalJoinRequestDTO> findByHospitalNameContainingIgnoreCase(String hospitalName) {

		if (hospitalName == null) {

			throw new NullPointerException("False request...");

		}

		List<HospitalJoinRequest> list = requestRepository.findByHospitalNameContainingIgnoreCase(hospitalName);

		if (list == null || list.isEmpty()) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByContactEmail_' + #contactEmail")
	public HospitalJoinRequestDTO findByContactEmail(String contactEmail) {

		if (contactEmail == null) {

			throw new NullPointerException("False request...");

		}

		HospitalJoinRequest list = requestRepository.findByContactEmail(contactEmail);

		if (list == null) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByOwnerId_' + #ownerId")
	public List<HospitalJoinRequestDTO> findByOwnerId(String ownerId) {

		if (ownerId == null) {

			throw new NullPointerException("False request...");

		}

		List<HospitalJoinRequest> list = requestRepository.findByOwnerId(ownerId);

		if (list == null || list.isEmpty()) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDoctorsPrefix_' + #doctors")
	public List<HospitalJoinRequestDTO> findByDoctorsContainingIgnoreCase(String doctors) {

		if (doctors == null) {

			throw new NullPointerException("False request...");

		}

		List<HospitalJoinRequest> list = requestRepository.findByDoctorsContainingIgnoreCase(doctors);

		if (list == null || list.isEmpty()) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDocuments_' + #documents")
	public List<HospitalJoinRequestDTO> findByDocumentsContainingIgnoreCase(String documents) {

		if (documents == null) {

			throw new NullPointerException("False request...");

		}

		List<HospitalJoinRequest> list = requestRepository.findByDocumentsContainingIgnoreCase(documents);

		if (list == null || list.isEmpty()) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDoctorsViaApplicationPrefix_' + #doctorsViaApplication")
	public List<HospitalJoinRequestDTO> findByDoctorsViaApplicationContainingIgnoreCase(String doctorsViaApplication) {

		if (doctorsViaApplication == null) {

			throw new NullPointerException("False request...");

		}

		List<HospitalJoinRequest> list = requestRepository
				.findByDoctorsViaApplicationContainingIgnoreCase(doctorsViaApplication);

		if (list == null || list.isEmpty()) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByContactPhone_' + #contactPhone")
	public HospitalJoinRequestDTO findByContactPhone(String contactPhone) {

		if (contactPhone == null) {

			throw new NullPointerException("False request...");

		}

		HospitalJoinRequest list = requestRepository.findByContactPhone(contactPhone);

		if (list == null) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);
	}

	@Cacheable(value = cacheValue, key = "'findBySpeciality_' + #speciality")
	public List<HospitalJoinRequestDTO> findBySpecialityContainingIgnoreCase(String speciality) {

		if (speciality == null) {

			throw new NullPointerException("False request...");

		}

		List<HospitalJoinRequest> list = requestRepository.findBySpecialityContainingIgnoreCase(speciality);

		if (list == null || list.isEmpty()) {

			throw new NoSuchElementException("No such hospital request find at here...");

		}

		return getResponse(list);

	}

	@Cacheable(value = cacheValue, key = "'findByHospitalNamePrefixPAginates_' + #hospitalName + '_' + #pageable")
	public Page<HospitalJoinRequestDTO> findByHospitalNameContainingIgnoreCase(String hospitalName, Pageable pageable) {

		if (hospitalName == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<HospitalJoinRequest> pages = requestRepository.findByHospitalNameContainingIgnoreCase(hospitalName,
					pageable);

			if (pages == null || pages.getContent().isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(pages.getContent()), pageable, pages.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here....");

		}

	}

	@Cacheable(value = cacheValue, key = "'findByDoctorsPAginates_' + #doctors + '_' + #pageable")
	public Page<HospitalJoinRequestDTO> findByDoctorsContainingIgnoreCase(String doctors, Pageable pageable) {

		if (doctors == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<HospitalJoinRequest> pages = requestRepository.findByDoctorsContainingIgnoreCase(doctors, pageable);

			if (pages == null || pages.getContent().isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(pages.getContent()), pageable, pages.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here....");

		}

	}

	@Cacheable(value = cacheValue, key = "'findByDocumentsPagination_' + #documents + '_' + #pageable")
	public Page<HospitalJoinRequestDTO> findByDocumentsContainingIgnoreCase(String documents, Pageable pageable) {

		if (documents == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<HospitalJoinRequest> pages = requestRepository.findByDocumentsContainingIgnoreCase(documents,
					pageable);

			if (pages == null || pages.getContent().isEmpty()) {

				System.out.println("No such request find....");

				throw new Exception();

			}

			System.out.println("request:- " + pages.getContent());

			return new PageImpl<>(getResponse(pages.getContent()), pageable, pages.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here....");

		}

	}

	@Cacheable(value = cacheValue, key = "'findByHospitalsViaApplicationPagination_' + #doctorsViaApplication + '_' + #pageable")
	public Page<HospitalJoinRequestDTO> findByDoctorsViaApplicationContainingIgnoreCase(String doctorsViaApplication,
			Pageable pageable) {

		if (doctorsViaApplication == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<HospitalJoinRequest> pages = requestRepository
					.findByDoctorsViaApplicationContainingIgnoreCase(doctorsViaApplication, pageable);

			if (pages == null || pages.getContent().isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(pages.getContent()), pageable, pages.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

	}

	@Cacheable(value = cacheValue, key = "'findAllPaginated_' + #pageable")
	public Page<HospitalJoinRequestDTO> findAll(Pageable pageable) {

		try {

			Page<HospitalJoinRequest> pages = requestRepository.findAll(pageable);

			if (pages == null || pages.getContent().isEmpty()) {

				throw new NoSuchElementException("No such request find at here...");

			}

			return new PageImpl<>(getResponse(pages.getContent()), pageable, pages.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

	}

	public String getContentType(byte[] fileBytes, String fileName) {
		// Method 1: Detect based on file header only (most accurate, recommended)
		String mimeType = TIKA.detect(fileBytes);

		// Method 2: If you want to use the file extension as a supplement when the
		// header is insufficient
		// String mimeType = TIKA.detect(fileBytes, fileName);

		return mimeType; // For example "application/pdf", "image/png"
	}

	@Override
	@Caching(evict = {

			@CacheEvict(value = cacheValue, allEntries = true), @CacheEvict(value = "Hospital", allEntries = true)

	})
	public Hospital handleRequest(String id, String userId) {

		if (id == null || userId == null) {

			throw new NullPointerException("False request....");

		}

		User user = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		HospitalJoinRequest joinRequest = null;

		try {

			joinRequest = requestRepository.findById(id).get();

			if (joinRequest == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

		UserTypes type = null;

		try {

			type = typeRepository.findByUserId(user.getId());

			if (type == null) {

				throw new Exception();

			}

			boolean isAdmin = type.getType().stream().anyMatch(i -> i.name().equals("ADMIN"));

			if (isAdmin) {

				Hospital hospital = new Hospital();

				hospital.setId(id);
				hospital.setContactEmail(joinRequest.getContactEmail());
				hospital.setContactPhone(joinRequest.getContactPhone());
				hospital.setOwnerId(joinRequest.getOwnerId());
				hospital.setDoctors(joinRequest.getDoctors());
				hospital.setDoctorsViaApplication(joinRequest.getDoctorsViaApplication());
				hospital.setDocuments(joinRequest.getDocuments());
				hospital.setSpeciality(joinRequest.getSpeciality());
				hospital.setAcceptedBy(userId);
				hospital.setHospitalName(joinRequest.getHospitalName());

				// hospital = hospitalRepository.save(hospital);

				List<String> attachments = new ArrayList<>();

				
				boolean deleted = cleaner.removeHospitalJoinRequest(id);

				if (deleted) {

					for (String i : joinRequest.getDocuments()) {

						String urlPrefix = "https://uuqcmhsbjbjnsmwqagvs.supabase.co/storage/v1/object/public/doctor_join_request_attachment/";

						String fileName = i.split(urlPrefix)[1];

						try {

							byte fileBytes[] = supabaseStorageService.downloadFile(
									supabaseProperties.getBucket().getDoctorJoinRequestattachment(), fileName);

							String bucketName = supabaseProperties.getBucket().getDoctorattachment();
							// String _fileName = file.getName() + "_" + userName + "_" + Instant.now();

							System.out.println("deleted file name:- " + fileName);

							supabaseStorageService.deleteFile(
									supabaseProperties.getBucket().getDoctorJoinRequestattachment(), fileName);
							String fileUrl = supabaseStorageService.uploadFile(bucketName, fileName, fileBytes,
									getContentType(fileBytes, fileName));
							attachments.add(fileUrl);

						} catch (Exception e) {
							System.out.println("file removing error:- " + e.getMessage());
						}

					}

				}

				hospital.setDocuments(attachments.toArray(new String[attachments.size()]));

				hospital = hospitalRepository.save(hospital);

				if (hospital == null || !deleted) {

					throw new Exception("Request not accepted....");

				}

				return hospital;

			} else {

				throw new Exception("Only admin can handle hospital join request...");

			}

		} catch (Exception e) {

			throw new ArithmeticException(e.getMessage());

		}

	}

	@Override
	@Caching(evict = {

			@CacheEvict(value = cacheValue, allEntries = true), @CacheEvict(value = "Hospital", allEntries = true)

	})
	public boolean removeRequest(String id, String userId) {

		if (id == null || userId == null) {

			throw new NullPointerException("False request....");

		}

		User user = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		UserTypes type = null;

		try {

			type = typeRepository.findByUserId(user.getId());

			if (type == null) {

				throw new Exception();

			}

			boolean isHospitalOwner = type.getType().stream().anyMatch(e -> e.name().equals("HOSPITAL_OWNER"));

			boolean isAdmin = type.getType().stream().anyMatch(i -> i.name().equals("ADMIN"));

			if (isAdmin) {

				HospitalJoinRequest joinRequest = requestRepository.findById(id).get();

				boolean deleted = cleaner.removeHospitalJoinRequest(id);
				String urlPrefix = "https://uuqcmhsbjbjnsmwqagvs.supabase.co/storage/v1/object/public/doctor_join_request_attachment/";

				if (deleted) {

					for (String i : joinRequest.getDocuments()) {

						try {

							String fileName = i.split(urlPrefix)[1];

							System.out.println("deleted file name:- " + fileName);

							supabaseStorageService.deleteFile(
									supabaseProperties.getBucket().getDoctorJoinRequestattachment(), fileName);

						} catch (Exception e) {
							System.out.println("file removing error:- " + e.getMessage());
						}

					}

				}

				return deleted;

			}

			// }

			if (!isHospitalOwner && !isAdmin) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException(
					"You must have to take the role hospital owner to send request at here...");

		}

		HospitalJoinRequest joinRequest = null;

		try {

			joinRequest = requestRepository.findById(id).get();

			if (joinRequest == null) {

				throw new Exception();

			}

			if (!joinRequest.getOwnerId().equals(user.getId())) {

				throw new Exception();

			}

			System.out.println("finding request:- " + joinRequest.toString());

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

		boolean deleted = cleaner.removeHospitalJoinRequest(id);

		System.out.println("does it deleted? " + deleted);

		if (deleted) {

			try {

				String urlPrefix = "https://uuqcmhsbjbjnsmwqagvs.supabase.co/storage/v1/object/public/doctor_join_request_attachment/";

				for (String i : joinRequest.getDocuments()) {

					try {

						String fileName = i.split(urlPrefix)[1];

						System.out.println("deleted file name:- " + fileName);

						supabaseStorageService
								.deleteFile(supabaseProperties.getBucket().getDoctorJoinRequestattachment(), fileName);

					} catch (Exception e) {
						System.out.println("file removing error:- " + e.getMessage());
					}

				}

			} catch (Exception e) {

				System.out.println(e.getMessage());

			}

		}

		return deleted;

	}

	private String uploadAttachment(MultipartFile file, String userName) {
		try {
			String bucketName = supabaseProperties.getBucket().getDoctorJoinRequestattachment();
			String fileName = file.getName() + "_" + userName + "_" + Instant.now();

			System.out.println("bucket name :- " + bucketName);
			System.out.println("file name :- " + fileName);

			// Convert MultipartFile to bytes
			byte[] fileBytes = file.getBytes();

			System.out.println("file byted :- " + fileBytes);

			// Upload to Supabase
			String fileUrl = supabaseStorageService.uploadFile(bucketName, fileName, fileBytes, file.getContentType());

			System.out.println("file url :- " + fileUrl);

			return fileUrl;
		} catch (Exception e) {

			System.out.println("file upload error :- " + e.getMessage());

			throw new RuntimeException("Failed to upload profile image: " + e.getMessage());
		}
	}

	private ExecutorService executors = Executors.newVirtualThreadPerTaskExecutor();

	private HospitalJoinRequestDTO getResponse(HospitalJoinRequest request) {

		List<HospitalJoinRequest> list = new ArrayList<>();

		list.add(request);

		return getResponse(list).get(0);

	}

	private List<HospitalJoinRequestDTO> getResponse(List<HospitalJoinRequest> list) {

		List<HospitalJoinRequestDTO> responses = new ArrayList<>();

		CompletableFuture<List<String>> ownersIdFuture = CompletableFuture.supplyAsync(() -> list.stream().distinct()
				.map(HospitalJoinRequest::getOwnerId).filter(Objects::nonNull).collect(Collectors.toList()), executors);

		CompletableFuture<List<String>> doctorsIdFuture = CompletableFuture.supplyAsync(
				() -> list.stream().map(HospitalJoinRequest::getDoctorsViaApplication).filter(Objects::nonNull)
						.flatMap(Arrays::stream).distinct().collect(Collectors.toList()),
				executors);

		CompletableFuture<Map<String, Doctor>> doctorsMapFuture = doctorsIdFuture.thenApplyAsync(doctorsId -> {

			if (doctorsId.isEmpty()) {

				return new HashMap<>();

			}

			return doctorRepository.findAllById(doctorsId).stream()
					.collect(Collectors.toMap(Doctor::getId, Function.identity()));

		}, executors);

		CompletableFuture<List<Doctor>> doctorsListFuture = doctorsMapFuture.thenApplyAsync(doctorsMap -> {

			if (doctorsMap.isEmpty()) {

				return new ArrayList<>();

			}

			return doctorsMap.values().stream().collect(Collectors.toList());

		}, executors);

		CompletableFuture<List<String>> doctorsUserId = doctorsListFuture.thenApplyAsync(doctors -> {

			if (doctors.isEmpty()) {

				return new ArrayList<>();

			}

			return doctors.stream().map(Doctor::getUserId).collect(Collectors.toList());

		}, executors);

		CompletableFuture<List<String>> allUserIdFuture = ownersIdFuture.thenCombine(doctorsUserId,
				(ownerIds, doctorIds) -> {
					List<String> combined = new ArrayList<>();
					combined.addAll(ownerIds);
					combined.addAll(doctorIds);
					return combined;
				});

		CompletableFuture<Map<String, User>> userMapFuture = allUserIdFuture.thenApplyAsync(usersId -> {

			if (usersId.isEmpty()) {

				return new HashMap<>();

			}

			return userRepository.findAllById(usersId).stream()
					.collect(Collectors.toMap(User::getId, Function.identity()));

		}, executors);

		CompletableFuture.allOf(ownersIdFuture, doctorsIdFuture, doctorsMapFuture, doctorsListFuture, doctorsUserId,
				allUserIdFuture, userMapFuture).join();

		Map<String, User> userMap = userMapFuture.join();
		Map<String, Doctor> doctorMap = doctorsMapFuture.join();

		for (HospitalJoinRequest i : list) {

			try {

				HospitalJoinRequestDTO response = new HospitalJoinRequestDTO();

				response.setId(i.getId());
				response.setContactEmail(i.getContactEmail());
				response.setContactPhone(i.getContactPhone());
				response.setOwnerId(i.getOwnerId());
				response.setHospitalName(i.getHospitalName());
				response.setOwnerName(
						userMap.get(i.getOwnerId()).getName() == null ? userMap.get(i.getOwnerId()).getUserName()
								: userMap.get(i.getOwnerId()).getName());
				response.setSpecialist(i.getSpeciality());
				response.setDoctors(i.getDoctors());
				response.setDocuments(i.getDocuments());
				response.setDoctorsViaApplication(i.getDoctorsViaApplication());

				List<String> doctorsName = new ArrayList<>();

				for (String j : i.getDoctorsViaApplication()) {

					doctorsName.add(userMap.get(doctorMap.get(j).getUserId()).getName() == null
							? userMap.get(doctorMap.get(j).getUserId()).getUserName()
							: userMap.get(doctorMap.get(j).getUserId()).getName());

				}

				String _doctorsName[] = new String[doctorsName.size()];

				int index = 0;

				for (String j : doctorsName) {

					_doctorsName[index++] = j;

				}

				response.setDoctorsName(_doctorsName);

				responses.add(response);

			} catch (Exception e) {

				System.out.println(e.getMessage());

			}

		}

		return responses;

	}

}
