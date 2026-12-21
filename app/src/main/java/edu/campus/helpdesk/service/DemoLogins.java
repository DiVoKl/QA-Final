package edu.campus.helpdesk.service;

import edu.campus.helpdesk.HelpdeskProperties;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** The accounts that the login page offers as one-click logins. */
@Service
public class DemoLogins {

    private final UserRepository users;
    private final HelpdeskProperties properties;

    DemoLogins(UserRepository users, HelpdeskProperties properties) {
        this.users = users;
        this.properties = properties;
    }

    /** Returns an empty list when the demo logins are switched off. */
    public List<UserAccount> accounts() {
        return properties.demoLogins() ? users.findAllByOrderById() : List.of();
    }
}
