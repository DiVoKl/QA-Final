package edu.campus.helpdesk.repo;

import edu.campus.helpdesk.model.StatusChange;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusChangeRepository extends JpaRepository<StatusChange, Long> {

    List<StatusChange> findByTicketIdOrderById(Long ticketId);
}
