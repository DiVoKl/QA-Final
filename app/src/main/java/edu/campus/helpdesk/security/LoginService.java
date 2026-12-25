package edu.campus.helpdesk.security;

import edu.campus.helpdesk.HelpdeskProperties;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.UserRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Checks credentials and applies the lockout rule (REQ-01 to REQ-03, REQ-45). */
@Service
public class LoginService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final HelpdeskProperties properties;
    private final Clock clock;
    private final String unknownUserHash;

    public LoginService(UserRepository users, PasswordEncoder encoder, HelpdeskProperties properties, Clock clock) {
        this.users = users;
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
        this.unknownUserHash = encoder.encode("no-such-user");
    }

    /** Returns the user if the login is accepted. The caller never learns why a login was refused. */
    @Transactional
    public Optional<CurrentUser> login(String email, String password) {
        Optional<UserAccount> found = users.findForLogin(email.strip().toLowerCase(Locale.ROOT));

        // Always compare a hash, so that the response time does not reveal which emails exist.
        boolean passwordMatches = encoder.matches(password, found.map(UserAccount::getPasswordHash).orElse(unknownUserHash));

        if (found.isEmpty()) {
            return Optional.empty();
        }
        if (!found.get().isActive()) {
            throw new DisabledException("This account is inactive.");
        }
        UserAccount account = found.get();
        Instant now = clock.instant();
        if (isLocked(account, now)) {
            return Optional.empty();
        }
        if (account.getLockedUntil() != null) {
            resetFailures(account);
        }
        if (!passwordMatches) {
            recordFailure(account, now);
            return Optional.empty();
        }
        resetFailures(account);
        return Optional.of(CurrentUser.of(account));
    }

    private static boolean isLocked(UserAccount account, Instant now) {
        return account.getLockedUntil() != null && now.isBefore(account.getLockedUntil());
    }

    private static void resetFailures(UserAccount account) {
        account.setFailedLogins(0);
        account.setLockedUntil(null);
    }

    private void recordFailure(UserAccount account, Instant now) {
        account.setFailedLogins(account.getFailedLogins() + 1);
        if (account.getFailedLogins() >= properties.maxFailedLogins()) {
            account.setLockedUntil(now.plus(properties.lockDuration()));
        }
    }
}
