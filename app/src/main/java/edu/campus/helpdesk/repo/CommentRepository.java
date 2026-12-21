package edu.campus.helpdesk.repo;

import edu.campus.helpdesk.model.TicketComment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<TicketComment, Long> {

    List<TicketComment> findByTicketIdOrderById(Long ticketId);
}
