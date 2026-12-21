package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Notification;
import edu.campus.helpdesk.repo.NotificationRepository;
import edu.campus.helpdesk.security.CurrentUser;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A Reporter's own notifications (REQ-24). */
@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notifications;

    NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public List<Notification> of(CurrentUser user) {
        return notifications.findByRecipientIdOrderByIdDesc(user.id());
    }

    @Transactional(readOnly = true)
    public long unreadCount(CurrentUser user) {
        return notifications.countByRecipientIdAndOpenedFalse(user.id());
    }

    /** Marks the notification as read and returns the ID of its ticket. */
    public Long open(Long notificationId, CurrentUser user) {
        Notification notification = notifications.findById(notificationId)
                .filter(found -> found.getRecipient().getId().equals(user.id()))
                .orElseThrow(() -> new AccessDeniedException("Access denied"));
        notification.markOpened();
        return notification.getTicket().getId();
    }
}
