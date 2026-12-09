package bhavesh.com.UsedCars.Services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import bhavesh.com.UsedCars.Entity.ChatMessage;
import bhavesh.com.UsedCars.Entity.User;
import bhavesh.com.UsedCars.Repository.ChatMessageRepository;
import bhavesh.com.UsedCars.Repository.UserRepository;

@Service
public class ChatServices {

	@Autowired
	private ChatMessageRepository chatRepo;

	@Autowired
	private UserRepository userRepo;

	public ChatMessage send(int senderId, int receiverId, Integer carId, String message) {
		ChatMessage chat = new ChatMessage();
		chat.setSenderId(senderId);
		chat.setReceiverId(receiverId);
		chat.setCarId(carId);
		chat.setMessage(message);
		return chatRepo.save(chat);
	}

	public List<ChatMessage> conversation(int userId, int otherUserId, Integer carId) {
		List<ChatMessage> a = carId == null
				? chatRepo.findBySenderIdAndReceiverIdOrderByCreatedAtAsc(userId, otherUserId)
				: chatRepo.findBySenderIdAndReceiverIdAndCarIdOrderByCreatedAtAsc(userId, otherUserId, carId);
		List<ChatMessage> b = carId == null
				? chatRepo.findBySenderIdAndReceiverIdOrderByCreatedAtAsc(otherUserId, userId)
				: chatRepo.findBySenderIdAndReceiverIdAndCarIdOrderByCreatedAtAsc(otherUserId, userId, carId);
		a.addAll(b);
		a.sort((m1, m2) -> m1.getCreatedAt().compareTo(m2.getCreatedAt()));
		return a;
	}

	public List<Map<String, Object>> threads(int userId) {
		List<ChatMessage> all = chatRepo.findBySenderIdOrReceiverIdOrderByCreatedAtAsc(userId, userId);
		Map<String, ChatMessage> latest = new HashMap<>();
		for (ChatMessage m : all) {
			int otherId = m.getSenderId() == userId ? m.getReceiverId() : m.getSenderId();
			String key = otherId + "-" + (m.getCarId() == null ? "" : m.getCarId());
			ChatMessage prev = latest.get(key);
			if (prev == null || m.getCreatedAt().isAfter(prev.getCreatedAt())) {
				latest.put(key, m);
			}
		}
		List<Map<String, Object>> result = new ArrayList<>();
		for (Map.Entry<String, ChatMessage> entry : latest.entrySet()) {
			ChatMessage m = entry.getValue();
			int otherId = m.getSenderId() == userId ? m.getReceiverId() : m.getSenderId();
			User other = userRepo.findById(otherId).orElse(null);
			if (other == null) {
				continue;
			}
			Map<String, Object> thread = new HashMap<>();
			thread.put("otherUserId", otherId);
			thread.put("otherName", other.getName());
			thread.put("carId", m.getCarId());
			thread.put("lastMessage", m.getMessage());
			thread.put("lastTime", m.getCreatedAt());
			thread.put("unread", chatRepo.countByReceiverIdAndReadFalseAndSenderId(userId, otherId));
			thread.put("lastMessageRef", m);
			result.add(thread);
		}
		result.sort((a, b) -> ((ChatMessage) b.get("lastMessageRef")).getCreatedAt()
				.compareTo(((ChatMessage) a.get("lastMessageRef")).getCreatedAt()));
		for (Map<String, Object> thread : result) {
			thread.remove("lastMessageRef");
		}
		return result;
	}

	public void markRead(int userId, int otherUserId, Integer carId) {
		List<ChatMessage> list = conversation(userId, otherUserId, carId);
		for (ChatMessage m : list) {
			if (m.getReceiverId() == userId && !m.isRead()) {
				m.setRead(true);
				chatRepo.save(m);
			}
		}
	}

	public long unreadCount(int userId) {
		return chatRepo.countByReceiverIdAndReadFalse(userId);
	}
}