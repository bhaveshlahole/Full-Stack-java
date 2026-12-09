package bhavesh.com.UsedCars.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import bhavesh.com.UsedCars.Entity.ChatMessage;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Integer> {

	List<ChatMessage> findBySenderIdOrReceiverIdOrderByCreatedAtAsc(int userId1, int userId2);

	List<ChatMessage> findBySenderIdAndReceiverIdAndCarIdOrderByCreatedAtAsc(int senderId, int receiverId,
			Integer carId);

	List<ChatMessage> findBySenderIdAndReceiverIdOrderByCreatedAtAsc(int senderId, int receiverId);

	long countByReceiverIdAndReadFalse(int receiverId);

	long countByReceiverIdAndReadFalseAndSenderId(int receiverId, int senderId);
}