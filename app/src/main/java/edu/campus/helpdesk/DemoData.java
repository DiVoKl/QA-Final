package edu.campus.helpdesk;

import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the six demo accounts the first time the application starts. */
@Component
public class DemoData implements ApplicationRunner {

    public static final String DEMO_PASSWORD = "Demo1234!";

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public DemoData(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            return;
        }
        add("reporter1", "Reporter 1", Role.REPORTER, true);
        add("reporter2", "Reporter 2", Role.REPORTER, true);
        add("agent1", "Agent 1", Role.AGENT, true);
        add("agent2", "Agent 2", Role.AGENT, true);
        add("agent3", "Agent 3", Role.AGENT, false);
        add("manager1", "Manager 1", Role.MANAGER, true);
    }

    private void add(String login, String name, Role role, boolean active) {
        // encode() is called for every account, so each one gets its own salt (REQ-46).
        users.save(new UserAccount(login + "@campus.test", name, role, active, encoder.encode(DEMO_PASSWORD)));
    }
}
