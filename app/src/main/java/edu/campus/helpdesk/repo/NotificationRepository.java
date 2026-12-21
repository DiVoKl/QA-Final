package edu.campus.helpdesk.repo;

import edu.campus.helpdesk.model.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientIdOrderByIdDesc(Long recipientId);

    long countByRecipientIdAndOpenedFalse(Long recipientId);
}
