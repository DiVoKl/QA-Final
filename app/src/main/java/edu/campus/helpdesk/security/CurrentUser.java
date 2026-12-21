package edu.campus.helpdesk.security;

import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.model.UserAccount;
import java.io.Serializable;
import java.security.Principal;

/** The logged-in user, as kept in the session. */
public record CurrentUser(Long id, String email, String displayName, Role role) implements Principal, Serializable {

    public static CurrentUser of(UserAccount account) {
        return new CurrentUser(account.getId(), account.getEmail(), account.getName(), account.getRole());
    }

    @Override
    public String getName() {
        return email;
    }
}
