package bhavesh.com.UsedCars.Services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.AccountStatus;
import bhavesh.com.UsedCars.Entity.Role;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.UserRepository;

@Service
public class UserServices {

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public User register(String name, String email, String phone, String password, Role role) {
		if (userRepo.findByEmail(email).isPresent()) {
			throw new IllegalArgumentException("Email already registered");
		}
		if (userRepo.findByPhone(phone).isPresent()) {
			throw new IllegalArgumentException("Phone number already registered");
		}
		User user = new User();
		user.setName(name);
		user.setEmail(email);
		user.setPhone(phone);
		user.setPassword(passwordEncoder.encode(password));
		user.setRole(role);
		return userRepo.save(user);
	}

	public Optional<User> login(String email, String password) {
		Optional<User> userOpt = userRepo.findByEmail(email);
		if (userOpt.isPresent()) {
			User user = userOpt.get();
			if (user.getStatus() == AccountStatus.ACTIVE
					&& passwordEncoder.matches(password, user.getPassword())) {
				return userOpt;
			}
		}
		return Optional.empty();
	}

	public User getById(int userId) {
		return userRepo.findById(userId).orElse(null);
	}

	public List<User> getAllUsers() {
		return userRepo.findAll();
	}

	public User updateProfile(User user) {
		return userRepo.save(user);
	}

	public boolean changePassword(int userId, String oldPassword, String newPassword) {
		User user = getById(userId);
		if (user == null || !passwordEncoder.matches(oldPassword, user.getPassword())) {
			return false;
		}
		user.setPassword(passwordEncoder.encode(newPassword));
		userRepo.save(user);
		return true;
	}

	public User setStatus(int userId, AccountStatus status) {
		User user = getById(userId);
		if (user == null) {
			return null;
		}
		user.setStatus(status);
		return userRepo.save(user);
	}
}