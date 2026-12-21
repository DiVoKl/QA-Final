package edu.campus.helpdesk.repo;

import edu.campus.helpdesk.model.Ticket;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByOwnerId(Long ownerId);

    List<Ticket> findByAgentId(Long agentId);
}
