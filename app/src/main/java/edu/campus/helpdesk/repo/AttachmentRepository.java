package edu.campus.helpdesk.repo;

import edu.campus.helpdesk.model.Attachment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    Optional<Attachment> findByTicketId(Long ticketId);

    Optional<AttachmentInfo> findInfoByTicketId(Long ticketId);
}
