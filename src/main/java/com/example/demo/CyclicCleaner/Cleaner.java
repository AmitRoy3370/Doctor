package com.example.demo.CyclicCleaner;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Configs.SupabaseProperties;
import com.example.demo.Models.DoctorsModels.Doctor;
import com.example.demo.Models.DoctorsModels.DoctorJoinRequest;
import com.example.demo.Models.Hospitals.DoctorsHospitalJoinRequest;
import com.example.demo.Models.Hospitals.Hospital;
import com.example.demo.Models.Hospitals.HospitalJoinRequest;
import com.example.demo.Models.UserModels.User;
import com.example.demo.Models.UserModels.UserContact;
import com.example.demo.Models.UserModels.UserGender;
import com.example.demo.Models.UserModels.UserLocation;
import com.example.demo.Models.UserModels.UserTypes;
import com.example.demo.Repositories.DoctorsRepository.DoctorRepository;
import com.example.demo.Repositories.DoctorsRepository.DoctorsJoinRequestRepository;
import com.example.demo.Repositories.HospitalRepositories.DoctorsHospitalJoinRequestRepository;
import com.example.demo.Repositories.HospitalRepositories.HospitalJoinRequestRepository;
import com.example.demo.Repositories.HospitalRepositories.HospitalRepository;
import com.example.demo.Repositories.UserRepositories.UserContactRepository;
import com.example.demo.Repositories.UserRepositories.UserGenderRepository;
import com.example.demo.Repositories.UserRepositories.UserLocationRepository;
import com.example.demo.Repositories.UserRepositories.UserRepository;
import com.example.demo.Repositories.UserRepositories.UserTypeRepository;
import com.example.demo.Services.SupabaseServices.SupabaseStorageService;
import com.example.demo.Services.UserServices.RedisService;

@Service
public class Cleaner {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserContactRepository userContactRepository;

	@Autowired
	private UserGenderRepository genderRepository;

	@Autowired
	private UserLocationRepository locationRepository;

	@Autowired
	private UserTypeRepository typeRepository;

	@Autowired
	private DoctorsHospitalJoinRequestRepository doctorsHospitalJoinRequestRepository;

	@Autowired
	private DoctorsJoinRequestRepository doctorJoinRequestRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private HospitalRepository hospitalRepository;

	@Autowired
	private HospitalJoinRequestRepository hospitalJoinRequestRepository;

	@Autowired
	private SupabaseStorageService supabaseStorageService;

	@Autowired
	private SupabaseProperties supabaseProperties;

	@Autowired
	private RedisService redisService;

	public boolean removeUserById(String id) {

		try {

			User user = userRepository.findById(id).get();

			if (user == null) {

				throw new Exception();

			}

			int deleted = userRepository.deleteUserById(id);

			if (deleted >= 1) {

				redisService.clearAllCaches();

				try {

					List<HospitalJoinRequest> list = hospitalJoinRequestRepository.findByOwnerId(user.getId());

					for (HospitalJoinRequest request : list) {

						removeHospitalJoinRequest(request.getId());

					}

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

				try {

					List<Hospital> list = hospitalRepository.findByOwnerId(user.getId());

					for (Hospital request : list) {

						removeHospitalJoinRequest(request.getId());

					}

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

				try {

					DoctorJoinRequest request = doctorJoinRequestRepository.findByUserId(user.getId());

					if (request != null) {

						removeDoctorsJoinRequest(request.getId());

					}

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

				try {

					Doctor doctor = doctorRepository.findByUserId(user.getId());

					if (doctor != null) {

						removeDoctor(doctor.getId());

					}

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

				try {

					removeUserTypeByUserId(id);

				} catch (Exception e) {

				}

				try {

					UserLocation location = locationRepository.findByUserId(id);

					if (location == null) {

						throw new Exception();

					}

					deleteUserLocation(location.getId());

				} catch (Exception e) {

				}

				try {

					deleteUserGenderByUserIdNative(user.getId());

				} catch (Exception e) {

				}

				try {

					UserContact contact = userContactRepository.findByUserId(id).get();

					if (contact != null) {

						deleteContactById(contact.getId());

					}

				} catch (Exception e) {

				}

				return true;

			} else {

				throw new Exception();

			}

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteByProfileImageId(String id) {

		try {

			List<User> user = userRepository.findByProfileImageId(id);

			if (user == null || user.isEmpty()) {

				throw new Exception();

			}

			int deleted = userRepository.deleteByProfileImageId(id);

			if (deleted >= 1) {

				redisService.clearAllCaches();

				for (User i : user) {

					try {

						DoctorJoinRequest request = doctorJoinRequestRepository.findByUserId(i.getId());

						if (request != null) {

							removeDoctorsJoinRequest(request.getId());

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					try {

						List<HospitalJoinRequest> list = hospitalJoinRequestRepository.findByOwnerId(i.getId());

						for (HospitalJoinRequest request : list) {

							removeHospitalJoinRequest(request.getId());

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					try {

						List<Hospital> list = hospitalRepository.findByOwnerId(i.getId());

						for (Hospital request : list) {

							removeHospitalJoinRequest(request.getId());

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					try {

						Doctor doctor = doctorRepository.findByUserId(i.getId());

						if (doctor != null) {

							removeDoctor(doctor.getId());

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					try {

						UserContact contact = userContactRepository.findByUserId(i.getId()).get();

						if (contact != null) {

							deleteContactById(contact.getId());

						}

					} catch (Exception e) {

					}

					try {

						removeUserTypeByUserId(i.getId());

					} catch (Exception e) {

					}

					try {

						UserLocation location = locationRepository.findByUserId(i.getId());

						if (location == null) {

							throw new Exception();

						}

						deleteUserLocation(location.getId());

					} catch (Exception e) {

					}

					try {

						deleteUserGenderByUserIdNative(i.getId());

					} catch (Exception e) {

					}

				}

				return true;

			} else {

				throw new Exception();

			}

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteUsersWithoutProfileImage() {

		try {

			List<User> users = userRepository.findUsersWithoutProfileImage();

			if (users.isEmpty()) {

				throw new Exception();

			}

			int deleted = userRepository.deleteUsersWithoutProfileImage();

			if (deleted >= 1) {

				redisService.clearAllCaches();

				for (User i : users) {

					try {

						List<HospitalJoinRequest> list = hospitalJoinRequestRepository.findByOwnerId(i.getId());

						for (HospitalJoinRequest request : list) {

							removeHospitalJoinRequest(request.getId());

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					try {

						List<Hospital> list = hospitalRepository.findByOwnerId(i.getId());

						for (Hospital request : list) {

							removeHospitalJoinRequest(request.getId());

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					try {

						DoctorJoinRequest request = doctorJoinRequestRepository.findByUserId(i.getId());

						if (request != null) {

							removeDoctorsJoinRequest(request.getId());

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					try {

						Doctor doctor = doctorRepository.findByUserId(i.getId());

						if (doctor != null) {

							removeDoctor(doctor.getId());

						}

					} catch (Exception e) {

						System.out.println(e.getMessage());

					}

					try {

						UserContact contact = userContactRepository.findByUserId(i.getId()).get();

						if (contact != null) {

							deleteContactById(contact.getId());

						}

					} catch (Exception e) {

					}

					try {

						removeUserTypeByUserId(i.getId());

					} catch (Exception e) {

					}

					try {

						UserLocation location = locationRepository.findByUserId(i.getId());

						if (location == null) {

							throw new Exception();

						}

						deleteUserLocation(location.getId());

					} catch (Exception e) {

					}

					try {

						deleteUserGenderByUserIdNative(i.getId());

					} catch (Exception e) {

					}

				}

				return true;

			} else {

				throw new Exception();

			}

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteContactById(String id) {

		try {

			UserContact contact = userContactRepository.findById(id).get();

			if (contact == null) {

				throw new Exception();

			}

			int deleted = userContactRepository.deleteContactById(id);

			if (deleted >= 1) {

				return true;

			} else {

				return false;

			}

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteContactByEmail(String email) {

		try {

			UserContact contact = userContactRepository.findByEmail(email).get();

			if (contact == null) {

				throw new Exception();

			}

			int removed = userContactRepository.deleteContactByEmail(email);

			if (removed >= 1) {

				return true;

			} else {

				return false;

			}

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteContactByPhone(String phone) {

		try {

			UserContact contact = userContactRepository.findByPhone(phone).get();

			if (contact == null) {

				throw new Exception();

			}

			int removed = userContactRepository.deleteContactByPhone(phone);

			if (removed >= 1) {

				return true;

			} else {

				return false;

			}

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteContactsWithoutEmail() {

		try {

			int deleted = userContactRepository.deleteContactsWithoutEmail();

			return deleted >= 1;

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteContactsWithoutPhone() {

		try {

			int deleted = userContactRepository.deleteContactsWithoutPhone();

			return deleted >= 1;

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteContactByUserId(String userId) {

		try {

			UserContact contact = userContactRepository.findByUserId(userId).get();

			if (contact == null) {

				throw new Exception();

			}

			int deleted = userContactRepository.deleteContactByUserId(userId);

			return deleted >= 1;

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteUserGenderByUserIdNative(String userId) {

		try {

			return genderRepository.deleteByUserIdNative(userId) != null;

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteGender(String id) {

		try {

			UserGender gender = genderRepository.findById(id).get();

			if (gender == null) {

				throw new Exception();

			}

			long count = genderRepository.count();

			genderRepository.deleteById(id);

			return count != genderRepository.count();

		} catch (Exception e) {

			return false;

		}

	}

	public boolean deleteUserLocation(String id) {

		try {

			UserLocation location = locationRepository.findById(id).get();

			if (location == null) {

				throw new Exception();

			}

			long count = locationRepository.count();

			locationRepository.deleteById(id);

			return locationRepository.count() != count;

		} catch (Exception e) {

			return false;

		}

	}

	public boolean removeUserTypeByUserId(String userId) {

		try {

			typeRepository.deleteChildRolesByUserId(userId);

			return typeRepository.deleteByUserIdNative(userId) >= 1;

		} catch (Exception e) {

			System.out.println("user type remove by user id error :- " + e);

			return false;

		}

	}

	public boolean deleteUserType(String id) {

		try {

			UserTypes types = typeRepository.findById(id).get();

			if (types == null) {

				throw new Exception();

			}

			long count = typeRepository.count();

			typeRepository.deleteById(id);

			return count != typeRepository.count();

		} catch (Exception e) {

			return false;

		}

	}

	public boolean removeDoctorsJoinRequest(String id) {

		try {

			DoctorJoinRequest request = doctorJoinRequestRepository.findById(id).get();

			if (request == null) {

				throw new Exception();

			}

			long count = doctorJoinRequestRepository.count();

			doctorJoinRequestRepository.deleteById(id);

			if (count != doctorJoinRequestRepository.count()) {

				return true;

			} else {

				return false;

			}

		} catch (Exception e) {

			return false;

		}

	}

	public boolean removeDoctor(String id) {

		try {

			Doctor doctor = doctorRepository.findById(id).get();

			if (doctor == null) {

				throw new Exception();

			}

			long count = doctorRepository.count();

			doctorRepository.deleteById(id);

			if (count != doctorRepository.count()) {

				try {

					List<DoctorsHospitalJoinRequest> list = doctorsHospitalJoinRequestRepository
							.findByDoctorsId(doctor.getId());

					if (list.isEmpty()) {

						throw new Exception();

					}

					List<String> ids = list.stream().map(DoctorsHospitalJoinRequest::getId)
							.collect(Collectors.toList());

					doctorsHospitalJoinRequestRepository.deleteAllById(ids);

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

				return true;

			} else {

				return false;

			}

		} catch (Exception e) {

			return false;

		}

	}

	public boolean removeHospitalJoinRequest(String id) {

		HospitalJoinRequest request = null;

		try {

			request = hospitalJoinRequestRepository.findById(id).get();

			if (request == null) {

				throw new Exception();

			}

			long count = hospitalJoinRequestRepository.count();

			System.out.println("hospital join request count :- " + count);

			hospitalJoinRequestRepository.deleteById(id);

			System.out.println("does it deleted? " + (count != hospitalJoinRequestRepository.count()));

			boolean deleted = count != hospitalJoinRequestRepository.count();

			if (deleted) {

			}

			return deleted;

		} catch (Exception e) {

			return false;

		}

	}

	public boolean removeHospital(String id) {

		try {

			Hospital hospital = hospitalRepository.findById(id).get();

			if (hospital == null) {

				throw new Exception();

			}

			long count = hospitalRepository.count();

			hospitalRepository.deleteById(id);

			boolean deleted = count != hospitalRepository.count();

			if (deleted) {

				try {

					List<DoctorsHospitalJoinRequest> list = doctorsHospitalJoinRequestRepository
							.findByHospitalId(hospital.getId());

					if (list.isEmpty()) {

						throw new Exception();

					}

					List<String> ids = list.stream().map(DoctorsHospitalJoinRequest::getId)
							.collect(Collectors.toList());

					doctorsHospitalJoinRequestRepository.deleteAllById(ids);

				} catch (Exception e) {

					System.out.println(e.getMessage());

				}

				String urlPrefix = "https://uuqcmhsbjbjnsmwqagvs.supabase.co/storage/v1/object/public/doctor_attachment/";

				for (String i : hospital.getDocuments()) {

					try {

						try {

							String fileName = i.split(urlPrefix)[1];

							System.out.println("deleted file name:- " + fileName);

							supabaseStorageService.deleteFile(
									supabaseProperties.getBucket().getDoctorJoinRequestattachment(), fileName);

						} catch (Exception e) {
							System.out.println("file removing error:- " + e.getMessage());
						}

					} catch (Exception e) {

					}

				}

			}

			return deleted;

		} catch (Exception e) {

			return false;

		}

	}

}
