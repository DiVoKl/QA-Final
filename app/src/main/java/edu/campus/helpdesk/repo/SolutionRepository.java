package edu.campus.helpdesk.repo;

import edu.campus.helpdesk.model.Solution;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolutionRepository extends JpaRepository<Solution, Long> {

    List<Solution> findByTicketIdOrderById(Long ticketId);
}
