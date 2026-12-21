package edu.campus.helpdesk.service;

import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.UserRepository;
import edu.campus.helpdesk.security.CurrentUser;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lets the Manager activate and deactivate support agents (REQ-05). */
@Service
@Transactional
public class AgentService {

    private final TicketAccess access;
    private final UserRepository users;

    AgentService(TicketAccess access, UserRepository users) {
        this.access = access;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<UserAccount> agents(CurrentUser user) {
        access.requireRole(user, Role.MANAGER);
        return users.findByRoleOrderByName(Role.AGENT);
    }

    public void setActive(Long agentId, boolean active, CurrentUser user) {
        access.requireRole(user, Role.MANAGER);
        users.findById(agentId)
                .filter(account -> account.getRole() == Role.AGENT)
                .orElseThrow(() -> new RuleViolationException("This agent does not exist."))
                .setActive(active);
    }
}
