package com.example.demo.CyclicCleaner;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.Models.DoctorsModels.Doctor;
import com.example.demo.Models.DoctorsModels.DoctorJoinRequest;
import com.example.demo.Models.Hospitals.HospitalJoinRequest;
import com.example.demo.Models.UserModels.User;
import com.example.demo.Models.UserModels.UserContact;
import com.example.demo.Models.UserModels.UserGender;
import com.example.demo.Models.UserModels.UserLocation;
import com.example.demo.Models.UserModels.UserTypes;
import com.example.demo.Repositories.DoctorsRepository.DoctorRepository;
import com.example.demo.Repositories.DoctorsRepository.DoctorsJoinRequestRepository;
import com.example.demo.Repositories.HospitalRepositories.HospitalJoinRequestRepository;
import com.example.demo.Repositories.UserRepositories.UserContactRepository;
import com.example.demo.Repositories.UserRepositories.UserGenderRepository;
import com.example.demo.Repositories.UserRepositories.UserLocationRepository;
import com.example.demo.Repositories.UserRepositories.UserRepository;
import com.example.demo.Repositories.UserRepositories.UserTypeRepository;
import com.example.demo.Services.UserServices.RedisService;
import com.example.demo700.Model.ChatModels.ChatMessage;
import com.example.demo700.Model.ChatModels.Group;
import com.example.demo700.Model.ChatModels.GroupMessage;
import com.example.demo700.Model.ChatModels.ReadableChat;
import com.example.demo700.Model.NotificationModel.Notification;
import com.example.demo700.Repositories.ChatRepositories.ChatMessageRepository;
import com.example.demo700.Repositories.ChatRepositories.GroupMessageRepository;
import com.example.demo700.Repositories.ChatRepositories.GroupRepository;
import com.example.demo700.Repositories.ChatRepositories.ReadableChatRepository;
import com.example.demo700.Repositories.NotificationRepository.NotificationRepository;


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
	private RedisService redisService;
	
	@Autowired
	private DoctorRepository doctorRepository;
	
	@Autowired
	private DoctorsJoinRequestRepository doctorJoinRequestRepository;
	
	@Autowired
	private GroupRepository groupRepository;

	@Autowired
	private ChatMessageRepository chatMessageRepository;
	
	@Autowired
	private GroupMessageRepository groupMessageRepository;
	
	@Autowired
	private NotificationRepository notificationRepository;
	
	@Autowired
	private ReadableChatRepository readableChatRepository;
	
	@Autowired
	private HospitalJoinRequestRepository hospitalJoinRequestRepository;
	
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

			return typeRepository.deleteByUserIdNative(userId) >= 1;

		} catch (Exception e) {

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
	
	public boolean removeDoctor(String id) {
		
		try {
			
			Doctor doctor = doctorRepository.findById(id).get();
			
			if(doctor == null) {
				
				throw new Exception();
				
			}
			
			long count = doctorRepository.count();
			
			doctorRepository.deleteById(id);
			
			return count != doctorRepository.count();
			
		} catch(Exception e) {
			
			return false;
			
		}
		
	}
	
	public boolean removeDoctorsJoinRequest(String id) {
		
		try {
			
			DoctorJoinRequest request = doctorJoinRequestRepository.findById(id).get();
			
			if(request == null) {
				
				throw new Exception();
				
			}
			
			long count = doctorJoinRequestRepository.count();
			
			doctorJoinRequestRepository.deleteById(id);
			
			return count != doctorJoinRequestRepository.count();
			
		} catch(Exception e) {
			
			return false;
			
		}
		
	}
	
public boolean removeHospitalJoinRequest(String id) {
		
		try {
			
			HospitalJoinRequest request = hospitalJoinRequestRepository.findById(id).get();
			
			if(request == null) {
				
				throw new Exception();
				
			}
			
			long count = hospitalJoinRequestRepository.count();
			
			hospitalJoinRequestRepository.deleteById(id);
			
			return count != hospitalJoinRequestRepository.count();
			
		} catch(Exception e) {
			
			return false;
			
		}
		
	}
	
	public void removeGroup(String id) {

		try {

			Group group = groupRepository.findById(id).get();

			if (group == null) {

				throw new Exception();

			}

			long count = groupRepository.count();

			groupRepository.deleteById(id);

			if (count != groupRepository.count()) {

				List<GroupMessage> list = groupMessageRepository.findByGroupIdOrderByTimestampAsc(group.getId());

				if (list.isEmpty()) {

					throw new Exception();

				}

				List<String> ids = list.stream().map(GroupMessage::getId).collect(Collectors.toList());

				groupMessageRepository.deleteAllById(ids);

			}

		} catch (Exception e) {

		}

	}

	public void removeGroupMessage(String id) {

		try {

			GroupMessage groupMessage = groupMessageRepository.findById(id).get();

			if (groupMessage == null) {

				throw new Exception();

			}

			long count = groupMessageRepository.count();

			groupMessageRepository.deleteById(id);

			if (count != groupMessageRepository.count()) {

			}

		} catch (Exception e) {

		}

	}


	public void removeReadableChat(String id) {

		try {

			ReadableChat readableChat = readableChatRepository.findById(id).get();

			if (readableChat != null) {

				long count = readableChatRepository.count();

				readableChatRepository.deleteById(id);

				if (count != readableChatRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeChatMessage(String id) {

		try {

			ChatMessage chatMessage = chatMessageRepository.findById(id).get();

			if (chatMessage != null) {

				long count = chatMessageRepository.count();

				chatMessageRepository.deleteById(id);

				if (count != chatMessageRepository.count()) {

					try {

						ReadableChat readableChat = readableChatRepository.findByChatId(chatMessage.getId());

						if (readableChat != null) {

							removeReadableChat(readableChat.getId());

						}

					} catch (Exception e) {

					}

				}

			}

		} catch (Exception e) {

		}

	}

	public void removeNotification(String id) {

		try {

			Notification notification = notificationRepository.findById(id).get();

			if (notification != null) {

				long count = notificationRepository.count();

				notificationRepository.deleteById(id);

				if (count != notificationRepository.count()) {

				}

			}

		} catch (Exception e) {

		}

	}

}
