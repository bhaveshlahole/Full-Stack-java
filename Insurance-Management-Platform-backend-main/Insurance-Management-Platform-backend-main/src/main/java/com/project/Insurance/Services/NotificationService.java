package com.project.Insurance.Services;
import com.project.Insurance.Entity.User;
import com.project.Insurance.Entity.Notification;
import com.project.Insurance.Enum.Role;
import com.project.Insurance.Repository.NotificationRepository;
import com.project.Insurance.Repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository repository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public List<Notification> getByUserId(Long userId) {
        return repository.findByUserIdOrderBySentAtDesc(userId);
    }

    public Notification markAsRead(Long id) {
        Notification notification = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        notification.setRead(true);
        return repository.save(notification);
    }

    public void markAllAsRead(Long userId) {
        List<Notification> list = getByUserId(userId);

        for (Notification notification : list) {
            notification.setRead(true);
        }

        repository.saveAll(list);
    }
    
    public Notification create(
            User user,
            String title,
            String message) {

        Notification notification = new Notification();

        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);

        return repository.save(notification);
    }

    public int sendToRole(Role role, String title, String message) {
        List<User> users = userRepository.findByRoleAndActive(role, true);
        for (User user : users) {
            create(user, title, message);
        }
        return users.size();
    }

    public int sendToAll(String title, String message) {
        List<User> users = userRepository.findByActive(true);
        for (User user : users) {
            create(user, title, message);
        }
        return users.size();
    }
}