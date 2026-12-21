package edu.campus.helpdesk.repo;

import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.UserAccount;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByEmail(String email);

    /** Locks the row, so that parallel login attempts are counted one after the other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserAccount u where u.email = :email")
    Optional<UserAccount> findForLogin(@Param("email") String email);

    List<UserAccount> findByRoleOrderByName(Role role);

    List<UserAccount> findAllByOrderById();
}
