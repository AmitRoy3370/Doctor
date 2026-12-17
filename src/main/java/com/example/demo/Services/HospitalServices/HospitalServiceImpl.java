package com.example.demo.Services.HospitalServices;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Stream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Caching;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.Configs.SupabaseProperties;
import com.example.demo.CyclicCleaner.Cleaner;
import com.example.demo.DTOFiles.DoctorsHospitalJoinRequestDTO;
import com.example.demo.DTOFiles.HospitalDTO;
import com.example.demo.ENUMS.UserType;
import com.example.demo.Models.DoctorsModels.Doctor;
import com.example.demo.Models.Hospitals.DoctorsHospitalJoinRequest;
import com.example.demo.Models.Hospitals.Hospital;
import com.example.demo.Models.Hospitals.HospitalJoinRequest;
import com.example.demo.Models.UserModels.User;
import com.example.demo.Models.UserModels.UserTypes;
import com.example.demo.Repositories.DoctorsRepository.DoctorRepository;
import com.example.demo.Repositories.HospitalRepositories.DoctorsHospitalJoinRequestRepository;
import com.example.demo.Repositories.HospitalRepositories.HospitalJoinRequestRepository;
import com.example.demo.Repositories.HospitalRepositories.HospitalRepository;
import com.example.demo.Repositories.UserRepositories.UserRepository;
import com.example.demo.Repositories.UserRepositories.UserTypeRepository;
import com.example.demo.Services.SupabaseServices.SupabaseStorageService;
import com.example.demo.Validators.EmailValidator;
import com.example.demo.Validators.PhoneValidator;

@Service
public class HospitalServiceImpl implements HospitalService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserTypeRepository typeRepository;

	@Autowired
	private HospitalRepository hospitalRepository;

	@Autowired
	private HospitalJoinRequestRepository hospitalJoinRequestRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private DoctorsHospitalJoinRequestRepository requestRepository;

	@Autowired
	private Cleaner cleaner;

	@Autowired
	private SupabaseStorageService supabaseStorageService;

	@Autowired
	private SupabaseProperties supabaseProperties;

	private EmailValidator emailValidator = new EmailValidator();

	private static final String cacheValue = "Hospital";

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Doctor", allEntries = true)

	})
	public Hospital updateHospital(Hospital hospital, String userId, MultipartFile files[]) {

		if (hospital == null || userId == null || !hospital.getOwnerId().equals(userId)
				|| hospital.getAcceptedBy() == null || hospital.getSpeciality() == null
				|| hospital.getSpeciality().length == 0 || hospital.getDoctors() == null
				|| hospital.getDoctors().length == 0
				|| (hospital.getContactEmail() == null && hospital.getContactPhone() == null)) {

			throw new NullPointerException("False request....");

		}

		User user = null;

		User acceptedByUser = null;

		try {

			user = userRepository.findById(userId).get();

			if (user == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such user find at here...");

		}

		try {

			acceptedByUser = userRepository.findById(hospital.getAcceptedBy()).get();

			if (acceptedByUser == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such accepted user find at here...");

		}

		UserTypes types = null;

		try {

			types = typeRepository.findByUserId(user.getId());

			if (types == null) {

				throw new Exception();

			}

			boolean isHospitalOwner = types.getType().stream().anyMatch((i) -> i.name().equals("HOSPITAL_OWNER"));

			if (!isHospitalOwner) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("Only hospital owner roles can edit data of the hospital...");

		}

		try {

			types = typeRepository.findByUserId(acceptedByUser.getId());

			if (types == null) {

				throw new Exception();

			}

			boolean isHospitalOwner = types.getType().stream().anyMatch((i) -> i.name().equals("ADMIN"));

			if (!isHospitalOwner) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("False accepted by user info, he must be an admin...");

		}

		Hospital existingHospital = null;

		try {

			existingHospital = hospitalRepository.findById(hospital.getId()).get();

			if (existingHospital == null) {

				throw new Exception();

			}

			if (!existingHospital.getOwnerId().equals(user.getId())) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}

		try {

			if (hospital.getContactEmail() != null && !emailValidator.isValidEmail(hospital.getContactEmail())) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException("Email is not valid...");

		}

		try {

			if (hospital.getContactPhone() != null && !new PhoneValidator(hospital.getContactPhone()).isValid()) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new ArithmeticException("Email is not valid...");

		}

		try {

			Hospital _hospital = hospitalRepository.findByContactEmail(hospital.getContactEmail());

			if (_hospital != null) {

				if (!hospital.getId().equals(_hospital.getId())) {

					throw new ArithmeticException();

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Same mail already exists...");

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		try {

			HospitalJoinRequest hospitalJoinRequest = hospitalJoinRequestRepository.findByContactEmail(hospital.getContactEmail());

			if (hospitalJoinRequest != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact mail already exist....");

		} catch (Exception e) {

		}

		try {

			Hospital _hospital = hospitalRepository.findByContactPhone(hospital.getContactPhone());

			if (_hospital != null) {

				if (!hospital.getId().equals(_hospital.getId())) {

					throw new ArithmeticException();

				}

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("Same phone already exists...");

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		try {

			HospitalJoinRequest hospitalJoinRequest = hospitalJoinRequestRepository.findByContactPhone(hospital.getContactPhone());

			if (hospitalJoinRequest != null) {

				throw new ArithmeticException();

			}

		} catch (ArithmeticException e) {

			throw new ArithmeticException("same contact phone already exist....");

		} catch (Exception e) {

		}

		try {

			if (hospital.getDoctorsViaApplication() != null && hospital.getDoctorsViaApplication().length > 0) {

				List<Doctor> doctors = doctorRepository.findAllById(Arrays.asList(hospital.getDoctorsViaApplication()));

				if (doctors.size() != hospital.getDoctorsViaApplication().length) {

					throw new Exception();

				}

			}

		} catch (Exception e) {

			throw new ArithmeticException("Given doctors are not valid...");

		}

		List<String> attachments = new ArrayList<>();

		try {

			for (String i : existingHospital.getDocuments()) {

				try {

					if (Arrays.asList(hospital.getDocuments()).contains(i)) {

					} else {

						String bucketName = supabaseProperties.getBucket().getDoctorattachment();
						String urlPrefix = "https://uuqcmhsbjbjnsmwqagvs.supabase.co/storage/v1/object/public/doctor_attachment/";

						supabaseStorageService.deleteFile(bucketName, i.split(urlPrefix)[1]);

					}

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

			}

			for (String i : hospital.getDocuments()) {

				try {

					if (supabaseStorageService.isValidSupabaseUrl(i)) {

						attachments.add(i);

					}

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

			}

			for (MultipartFile i : files) {

				try {

					if (i == null || i.isEmpty()) {

						throw new Exception();

					} else {

						String url = uploadAttachment(i, user.getUserName());

						if (url != null) {

							attachments.add(url);

						}

					}

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

			}

		} catch (Exception e) {

			System.out.println(e.getMessage());

		}

		String _attachments[] = new String[attachments.size()];

		int index = 0;

		for (String i : attachments) {

			_attachments[index++] = i;

		}

		hospital.setDocuments(_attachments);

		hospital = hospitalRepository.save(hospital);

		if (hospital == null) {

			throw new ArithmeticException("Hospital data is not updated...");

		}

		return hospital;

	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Doctor", allEntries = true)

	})
	public DoctorsHospitalJoinRequest sendDoctorJoinRequest(String userId, String id) {

		if (userId == null || id == null) {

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

		UserTypes types = null;

		try {

			types = typeRepository.findByUserId(user.getId());

			if (types == null) {

				throw new Exception();

			}

			boolean isDoctor = types.getType().stream().anyMatch((i) -> i.name().equals("DOCTOR"));

			if (!isDoctor) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("You have to be the doctor to send a join request...");

		}

		Doctor doctor = null;

		try {

			doctor = doctorRepository.findByUserId(user.getId());

			if (doctor == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("Only doctor can send join request...");

		}

		Hospital hospital = null;

		try {

			hospital = hospitalRepository.findById(id).get();

			if (hospital == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}

		DoctorsHospitalJoinRequest request = new DoctorsHospitalJoinRequest();

		request.setDoctorsId(doctor.getId());
		request.setHospitalId(id);

		request = requestRepository.save(request);

		if (request == null) {

			throw new ArithmeticException("Your request is not send...");

		}

		return request;
	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Doctor", allEntries = true)

	})
	public Hospital handleDoctorRequest(String userId, String id, boolean status) {

		if (userId == null || id == null) {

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

		System.out.println("finding user perfectly...");

		UserTypes types = null;

		try {

			types = typeRepository.findByUserId(user.getId());

			if (types == null) {

				throw new Exception();

			}

			boolean isHospitalOwner = types.getType().stream().anyMatch((i) -> i.name().equals("HOSPITAL_OWNER"));

			if (!isHospitalOwner) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("You have to be the hospital owner to send a join request...");

		}

		System.out.println("User is an hospital owner...");

		DoctorsHospitalJoinRequest request = null;

		try {

			request = requestRepository.findById(id).get();

			if (request == null) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

		System.out.println("request :- " + request.toString());

		Hospital hospital = hospitalRepository.findById(request.getHospitalId()).get();

		System.out.println("I am at here...");

		if(!hospital.getOwnerId().equals(user.getId())) {

                throw new ArithmeticException("You can response only your hospital....");


		}

		System.out.println("Yes, this is the owner of the hospital....");

		if(!status) {

            List<DoctorsHospitalJoinRequest> list = requestRepository.findByDoctorsId(request.getDoctorsId());

            List<String> ids = list.stream().map(DoctorsHospitalJoinRequest::getId).collect(Collectors.toList());

            requestRepository.deleteAllById(ids);

            return hospital;


		}

		List<String> list = new ArrayList<>();

		for(String i : hospital.getDoctorsViaApplication()) {

            list.add(i);

		}

		list.add(request.getDoctorsId());

		System.out.println("listed doctors :- " + list);

		int index = 0;

		String doctors[] = new String[list.size()];

		for (String i : list) {

			doctors[index++] = i;

		}

		hospital.setDoctorsViaApplication(doctors);

		hospital = hospitalRepository.save(hospital);

		if(hospital == null) {

            throw new ArithmeticException("Handle response not saved...");

		}

		List<DoctorsHospitalJoinRequest> list1 = requestRepository.findByDoctorsId(request.getDoctorsId());

        List<String> ids = list1.stream().map(DoctorsHospitalJoinRequest::getId).collect(Collectors.toList());

        requestRepository.deleteAllById(ids);


		return hospital;
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findById_' + #id")
	public HospitalDTO findById(String id) {

		if (id == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Hospital hospital = hospitalRepository.findById(id).get();

			if (hospital == null) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findAll'")
	public List<HospitalDTO> findAll() {

		try {

			List<Hospital> hospital = hospitalRepository.findAll();

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByHospitalName_' + #hospitalName")
	public HospitalDTO findByHospitalNameIgnoreCase(String hospitalName) {

		if (hospitalName == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Hospital hospital = hospitalRepository.findByHospitalNameIgnoreCase(hospitalName);

			if (hospital == null) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByHospitalNamePrefix_' + #hospitalName")
	public List<HospitalDTO> findByHospitalNameContainingIgnoreCase(String hospitalName) {

		if (hospitalName == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<Hospital> hospital = hospitalRepository.findByHospitalNameContainingIgnoreCase(hospitalName);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByHospitalNamePrefixPaginated_' + #hospitalName + '_' + #page")
	public Page<HospitalDTO> findByHospitalNameContainingIgnoreCase(String hospitalName, Pageable page) {

		if (hospitalName == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<Hospital> hospital = hospitalRepository.findByHospitalNameContainingIgnoreCase(hospitalName, page);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(hospital.getContent()), page, hospital.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByContactEmail_' + #contactEmail")
	public HospitalDTO findByContactEmail(String contactEmail) {

		if(contactEmail == null) {

			throw new NullPointerException("False request....");

		}
		try {

			Hospital hospital = hospitalRepository.findByContactEmail(contactEmail);

			if (hospital == null) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByContactPhone_' + #contactPhone")
	public HospitalDTO findByContactPhone(String contactPhone) {

		if(contactPhone == null) {

			throw new NullPointerException("False request....");

		}
		try {

			Hospital hospital = hospitalRepository.findByContactPhone(contactPhone);

			if (hospital == null) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByOwnerId_' + #ownerId")
	public List<HospitalDTO> findByOwnerId(String ownerId) {

		if (ownerId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<Hospital> hospital = hospitalRepository.findByOwnerId(ownerId);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByOwnerIdPaginated_' + #ownerId")
	public Page<HospitalDTO> findByOwnerId(String ownerId, Pageable page) {

		if (ownerId == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<Hospital> hospital = hospitalRepository.findByOwnerId(ownerId, page);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(hospital.getContent()), page, hospital.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByAcceptedBy_' + #acceptedBy")
	public List<HospitalDTO> findByAcceptedBy(String acceptedBy) {

		if (acceptedBy == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<Hospital> hospital = hospitalRepository.findByAcceptedBy(acceptedBy);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByAcceptedByPaginated_' + #acceptedBy + '_' + #page")
	public Page<HospitalDTO> findByAcceptedBy(String acceptedBy, Pageable page) {

		if (acceptedBy == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<Hospital> hospital = hospitalRepository.findByAcceptedBy(acceptedBy, page);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(hospital.getContent()), page, hospital.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDoctorsPrefix_' + #doctors")
	public List<HospitalDTO> findByDoctorsContainingIgnoreCase(String doctors) {

		if (doctors == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<Hospital> hospital = hospitalRepository.findByDoctorsContainingIgnoreCase(doctors);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDoctorsPrefixPaginated_' + #doctors")
	public Page<HospitalDTO> findByDoctorsContainingIgnoreCase(String doctors, Pageable page) {

		if (doctors == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<Hospital> hospital = hospitalRepository.findByDoctorsContainingIgnoreCase(doctors, page);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(hospital.getContent()), page, hospital.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDocuments_' + #documents")
	public List<HospitalDTO> findByDocumentsContainingIgnoreCase(String documents) {

		if (documents == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<Hospital> hospital = hospitalRepository.findByDocumentsContainingIgnoreCase(documents);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDocumentsPaginated_' + #documents + '_' + #page")
	public Page<HospitalDTO> findByDocumentsContainingIgnoreCase(String documents, Pageable page) {

		if (documents == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<Hospital> hospital = hospitalRepository.findByDocumentsContainingIgnoreCase(documents, page);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(hospital.getContent()), page, hospital.getNumberOfElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDoctorsViaApplication_' + #doctorsViaApplication")
	public List<HospitalDTO> findByDoctorsViaApplicationContainingIgnoreCase(String doctorsViaApplication) {

		if (doctorsViaApplication == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<Hospital> hospital = hospitalRepository.findByDoctorsViaApplicationContainingIgnoreCase(doctorsViaApplication);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return getResponse(hospital);

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findByDoctorsViaApplicationPaginated_' + #doctorsViaApplication + '_' + #page")
	public Page<HospitalDTO> findByDoctorsViaApplicationContainingIgnoreCase(String doctorsViaApplication,
			Pageable page) {

		if (doctorsViaApplication == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<Hospital> hospital = hospitalRepository.findByDoctorsViaApplicationContainingIgnoreCase(doctorsViaApplication, page);

			if (hospital == null || hospital.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getResponse(hospital.getContent()), page, hospital.getTotalElements());

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findRequestByDoctorsId_' + #doctorsId")
	public List<DoctorsHospitalJoinRequestDTO> findByDoctorsId(String doctorsId) {

		if(doctorsId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			List<DoctorsHospitalJoinRequest> list = requestRepository.findByDoctorsId(doctorsId);

			if(list.isEmpty()) {

				throw new Exception();

			}

			return getRequestResponse(list);

		} catch(Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

	}
	@Override
	@Cacheable(value = cacheValue, key = "'findRequestByDoctorsIdPaginated_' + #doctorsId + '_' + #page")
	public Page<DoctorsHospitalJoinRequestDTO> findByDoctorsId(String doctorsId, Pageable page) {

		if(doctorsId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Page<DoctorsHospitalJoinRequest> list = requestRepository.findByDoctorsId(doctorsId, page);

			if(list.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getRequestResponse(list.getContent()), page, list.getNumberOfElements());

		} catch(Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findRequestByHospitalsId_' + #hospitalsId")
	public List<DoctorsHospitalJoinRequestDTO> findByHospitalId(String hospitalId) {

		if(hospitalId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			List<DoctorsHospitalJoinRequest> list = requestRepository.findByHospitalId(hospitalId);

			if(list.isEmpty()) {

				throw new Exception();

			}

			return getRequestResponse(list);

		} catch(Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findRequestByHospitalIdPaginated_' + #hospitalId + '_' + #page")
	public Page<DoctorsHospitalJoinRequestDTO> findByHospitalId(String hospitalId, Pageable page) {

		if(hospitalId == null) {

			throw new NullPointerException("False request....");

		}

		try {

			Page<DoctorsHospitalJoinRequest> list = requestRepository.findByHospitalId(hospitalId, page);

			if(list.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getRequestResponse(list.getContent()), page, list.getNumberOfElements());

		} catch(Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}


	}

	@Override
	@Cacheable(value = cacheValue, key = "'findRequestByRequestedDateAfter_' + #requestedDate")
	public List<DoctorsHospitalJoinRequestDTO> findByRequestedDateAfter(Instant requestedDate) {

		if(requestedDate == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<DoctorsHospitalJoinRequest> list = requestRepository.findByRequestedDateAfter(requestedDate);

			if(list == null || list.isEmpty()) {

				throw new Exception();

			}

			return getRequestResponse(list);

		} catch(Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

	}

	@Override
	@Cacheable(value = cacheValue, key = "'findRequestByRequestedDateAfterPaginated_' + #requestedDate + '_' + #page")
	public Page<DoctorsHospitalJoinRequestDTO> findByRequestedDateAfter(Instant requestedDate, Pageable page) {

		if(requestedDate == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<DoctorsHospitalJoinRequest> list = requestRepository.findByRequestedDateAfter(requestedDate, page);

			if(list == null || list.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getRequestResponse(list.getContent()), page, list.getNumberOfElements());

		} catch(Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}


	}

	@Override
	@Cacheable(value = cacheValue, key = "'findRequestByRequestedDateBefore_' + #requestedDate")
	public List<DoctorsHospitalJoinRequestDTO> findByRequestedDateBefore(Instant requestedDate) {

		if(requestedDate == null) {

			throw new NullPointerException("False request...");

		}

		try {

			List<DoctorsHospitalJoinRequest> list = requestRepository.findByRequestedDateBefore(requestedDate);

			if(list == null || list.isEmpty()) {

				throw new Exception();

			}

			return getRequestResponse(list);

		} catch(Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}
	}

	@Override
	@Cacheable(value = cacheValue, key = "'findRequestByRequestedDateBeforePaginated_' + #requestedDate + '_' + #page")
	public Page<DoctorsHospitalJoinRequestDTO> findByRequestedDateBefore(Instant requestedDate, Pageable page) {

		if(requestedDate == null) {

			throw new NullPointerException("False request...");

		}

		try {

			Page<DoctorsHospitalJoinRequest> list = requestRepository.findByRequestedDateBefore(requestedDate, page);

			if(list == null || list.isEmpty()) {

				throw new Exception();

			}

			return new PageImpl<>(getRequestResponse(list.getContent()), page, list.getNumberOfElements());

		} catch(Exception e) {

			throw new NoSuchElementException("No such request find at here...");

		}

	}

	@Override
	@Caching(evict = { @CacheEvict(value = cacheValue, allEntries = true),
			@CacheEvict(value = "Doctor", allEntries = true)

	})
	public boolean removeHospital(String id, String userId) {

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

		UserTypes types = null;

		try {

			types = typeRepository.findByUserId(user.getId());

			if (types == null) {

				throw new Exception();

			}

			boolean isHospitalOwner = types.getType().stream()
					.anyMatch((i) -> i.name().equals("HOSPITAL_OWNER") || i.name().equals("ADMIN"));

			if (!isHospitalOwner) {

				throw new Exception();

			}

		} catch (Exception e) {

			throw new NoSuchElementException("Only hospital owner roles can edit data of the hospital...");

		}

		Hospital existingHospital = null;

		boolean isAdmin = false;

		try {

			existingHospital = hospitalRepository.findById(id).get();

			if (existingHospital == null) {

				throw new Exception();

			}

			isAdmin = existingHospital.getAcceptedBy().equals(userId);

			if (!existingHospital.getOwnerId().equals(user.getId())) {

				if (!isAdmin) {

					throw new Exception();

				}

			}

		} catch (Exception e) {

			throw new NoSuchElementException("No such hospital find at here...");

		}

		return cleaner.removeDoctor(id);

	}

	private String uploadAttachment(MultipartFile file, String userName) {
		try {
			String bucketName = supabaseProperties.getBucket().getDoctorattachment();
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

	private HospitalDTO getResponse(Hospital hospital) {

		List<Hospital> list = new ArrayList<>();

		list.add(hospital);

		return getResponse(list).get(0);

	}

	private List<HospitalDTO> getResponse(List<Hospital> list) {

		List<HospitalDTO> responses = new ArrayList<>();

		CompletableFuture<List<String>> ownersIdFuture = CompletableFuture.supplyAsync(() -> list.stream().distinct()
				.map(Hospital::getOwnerId).filter(Objects::nonNull).collect(Collectors.toList()), executors);

		CompletableFuture<List<String>> acceptedByUsersIdFuture = CompletableFuture.supplyAsync(() -> list.stream()
				.distinct().map(Hospital::getAcceptedBy).filter(Objects::nonNull).collect(Collectors.toList()),
				executors);

		CompletableFuture<List<String>> acceptedAndOwnersUserIdFuture = ownersIdFuture.thenCombine(acceptedByUsersIdFuture,
				(users1, users2) -> {

					List<String> usersId = new ArrayList<>();

					usersId.addAll(users1);
					usersId.addAll(users2);

					return usersId;

				});



		CompletableFuture<List<String>> doctorsIdFuture = CompletableFuture
				.supplyAsync(() -> list.stream().distinct().flatMap(hospital -> {
					String[] doctors = hospital.getDoctorsViaApplication();
					return doctors == null ? Stream.empty() : Arrays.stream(doctors);
				}).collect(Collectors.toList()), executors);

		CompletableFuture<Map<String, Doctor>> doctorsMapFuture = doctorsIdFuture.thenApplyAsync(doctorsId -> {

			if (doctorsId.isEmpty()) {

				return new HashMap<>();

			}

			return doctorRepository.findAllById(doctorsId).stream()
					.collect(Collectors.toMap(Doctor::getId, Function.identity()));

		}, executors);

		CompletableFuture<List<Doctor>> doctorListFuture = doctorsMapFuture.thenApplyAsync(doctorsMap -> {

                                                                                     if(doctorsMap.isEmpty()) {

                                                                                        return new ArrayList<>();

                                                                                     }

                                                                                     return doctorsMap.values().stream().collect(Collectors.toList());

                                                                                     } , executors);
        CompletableFuture<List<String>> doctorsUserIdFuture = doctorListFuture.thenApplyAsync(doctors -> {

                                                                                               if(doctors.isEmpty()) {

                                                                                                return new ArrayList<>();

                                                                                               }

                                                                                               return doctors.stream().map(Doctor::getUserId).collect(Collectors.toList());

                                                                                               } , executors);

        CompletableFuture<List<String>> allUserIdFuture = doctorsUserIdFuture.thenCombine(acceptedAndOwnersUserIdFuture , (users1, users2) -> {

                                                                                                 List<String> usersId = new ArrayList<>();

                                                                                                usersId.addAll(users1);
					                                                                            usersId.addAll(users2);

					                                                                            return usersId;

                                                                                          });

        CompletableFuture<Map<String, User>> usersMapFuture = allUserIdFuture.thenApplyAsync(usersId -> {

			if (usersId.isEmpty()) {

				return new HashMap<>();

			}

			return userRepository.findAllById(usersId).stream()
					.collect(Collectors.toMap(User::getId, Function.identity()));

		}, executors);

		CompletableFuture.allOf(ownersIdFuture, acceptedByUsersIdFuture, usersMapFuture, allUserIdFuture,
				doctorsIdFuture, doctorsMapFuture, acceptedAndOwnersUserIdFuture, doctorListFuture, doctorsUserIdFuture).join();

		Map<String, User> userMap = usersMapFuture.join();
		Map<String, Doctor> doctorsMap = doctorsMapFuture.join();

		for (Hospital hospital : list) {

			try {

				HospitalDTO response = new HospitalDTO();

				response.setId(hospital.getId());
				response.setContactEmail(hospital.getContactEmail());
				response.setContactPhone(hospital.getContactPhone());
				response.setDoctors(hospital.getDoctors());
				response.setDocuments(hospital.getDocuments());
				response.setDoctordsViaApplication(hospital.getDoctorsViaApplication());
				response.setHospitalName(hospital.getHospitalName());
				response.setOwnerId(hospital.getOwnerId());
				response.setAcceptedBy(hospital.getAcceptedBy());
				response.setAcceptedByName(userMap.get(hospital.getAcceptedBy()).getName() == null
						? userMap.get(hospital.getAcceptedBy()).getUserName()
						: userMap.get(hospital.getAcceptedBy()).getName());
				response.setOwnerName(userMap.get(hospital.getOwnerId()).getName() == null
						? userMap.get(hospital.getOwnerId()).getUserName()
						: userMap.get(hospital.getOwnerId()).getName());
				response.setSpecialities((hospital.getSpeciality()));

				List<String> doctorsId = new ArrayList<>();

				for (String i : hospital.getDoctorsViaApplication()) {

					doctorsId.add(i);

				}

				String names[] = new String[doctorsId.size()];

				int index = 0;

				for (String i : doctorsId) {

				  try {

					names[index++] = userMap.get(doctorsMap.get(i).getUserId()).getName() == null ? userMap.get(doctorsMap.get(i).getUserId()).getUserName() : userMap.get(doctorsMap.get(i).getUserId()).getName();

				  } catch(Exception e) {
				  }

				}

				response.setDoctorsName(names);

				responses.add(response);

			} catch (Exception e) {

				System.out.println(e.getMessage());

			}

		}

		return responses;

	}

	private DoctorsHospitalJoinRequestDTO getRequestResponse(DoctorsHospitalJoinRequest request) {

		List<DoctorsHospitalJoinRequest> list = new ArrayList<>();

		list.add(request);

		return getRequestResponse(list).get(0);

	}

	private List<DoctorsHospitalJoinRequestDTO> getRequestResponse(List<DoctorsHospitalJoinRequest> list) {

		List<DoctorsHospitalJoinRequestDTO> responses = new ArrayList<>();

		CompletableFuture<List<String>> doctorsIdFuture = CompletableFuture.supplyAsync(() -> list.stream().distinct()
				.map(DoctorsHospitalJoinRequest::getDoctorsId).filter(Objects::nonNull).collect(Collectors.toList()),
				executors);

		CompletableFuture<List<String>> hospitalIdFuture = CompletableFuture.supplyAsync(() -> list.stream().distinct()
				.map(DoctorsHospitalJoinRequest::getHospitalId).filter(Objects::nonNull).collect(Collectors.toList()),
				executors);

		CompletableFuture<List<Doctor>> doctorsListFuture = doctorsIdFuture.thenApplyAsync(doctorsId -> {

			if (doctorsId.isEmpty()) {

				return new ArrayList<>();

			}

			return doctorRepository.findAllById(doctorsId).stream().distinct().filter(Objects::nonNull)
					.collect(Collectors.toList());

		}, executors);

		CompletableFuture<Map<String, Hospital>> hospitalMapFuture = hospitalIdFuture.thenApplyAsync(hospitalsId -> {

			if (hospitalsId.isEmpty()) {

				return new HashMap<>();

			}

			return hospitalRepository.findAllById(hospitalsId).stream().distinct().filter(Objects::nonNull)
					.collect(Collectors.toMap(Hospital::getId, Function.identity()));

		}, executors);

		CompletableFuture<Map<String, Doctor>> doctorsMapFuture = doctorsListFuture.thenApplyAsync(doctors -> {

			if (doctors.isEmpty()) {

				return new HashMap<>();

			}

			return doctors.stream().collect(Collectors.toMap(Doctor::getId, Function.identity()));

		}, executors);

		CompletableFuture<List<String>> usersIdFuture = doctorsListFuture.thenApplyAsync(doctors -> {

			if (doctors.isEmpty()) {

				return new ArrayList<>();

			}

			return doctors.stream().map(Doctor::getUserId).collect(Collectors.toList());

		}, executors);

		CompletableFuture<Map<String, User>> userMapFuture = usersIdFuture.thenApplyAsync(usersId -> {

			if (usersId.isEmpty()) {

				return new HashMap<>();

			}

			return userRepository.findAllById(usersId).stream()
					.collect(Collectors.toMap(User::getId, Function.identity()));

		}, executors);

		CompletableFuture.allOf(doctorsIdFuture, hospitalIdFuture, doctorsListFuture, hospitalMapFuture,
				doctorsMapFuture, usersIdFuture, userMapFuture).join();

		Map<String, User> userMap = userMapFuture.join();
		Map<String, Doctor> doctorMap = doctorsMapFuture.join();
		Map<String, Hospital> hospitalMap = hospitalMapFuture.join();

		for (DoctorsHospitalJoinRequest request : list) {

			try {

				DoctorsHospitalJoinRequestDTO response = new DoctorsHospitalJoinRequestDTO();

				response.setId(request.getId());
				response.setDoctorsId(request.getDoctorsId());
				response.setHospitalId(request.getHospitalId());
				response.setHospitalName(hospitalMap.get(request.getHospitalId()).getHospitalName());
				response.setRequestedDate(request.getRequestedDate());
				response.setDoctorsName(userMap.get(doctorMap.get(request.getDoctorsId()).getUserId()).getName() == null
						? userMap.get(doctorMap.get(request.getDoctorsId()).getUserId()).getUserName()
						: userMap.get(doctorMap.get(request.getDoctorsId()).getUserId()).getName());

				responses.add(response);

			} catch (Exception e) {

				System.out.println(e.getMessage());

			}

		}

		return responses;

	}

}
