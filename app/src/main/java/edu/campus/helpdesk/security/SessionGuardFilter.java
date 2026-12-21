package edu.campus.helpdesk.security;

import edu.campus.helpdesk.HelpdeskProperties;
import edu.campus.helpdesk.model.UserAccount;
import edu.campus.helpdesk.repo.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Ends a session that has been idle for too long (REQ-50) or whose account was deactivated (REQ-05).
 *
 * <p>The servlet container's own timeout cannot be used for this, because it is restarted by every request,
 * including the page's background polling.
 */
public class SessionGuardFilter extends OncePerRequestFilter {

    /** The only address that pages call by themselves. It never counts as user activity. */
    public static final String POLLING_PATH = "/notifications/poll";

    private static final String LAST_ACTIVITY = SessionGuardFilter.class.getName() + ".lastActivity";

    private final UserRepository users;
    private final HelpdeskProperties properties;
    private final Clock clock;

    public SessionGuardFilter(UserRepository users, HelpdeskProperties properties, Clock clock) {
        this.users = users;
        this.properties = properties;
        this.clock = clock;
    }

    public static void recordActivity(HttpSession session, Instant now) {
        session.setAttribute(LAST_ACTIVITY, now);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CurrentUser user)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession();
        Instant now = clock.instant();
        boolean polling = request.getRequestURI().equals(request.getContextPath() + POLLING_PATH);

        if (isExpired(session, now) || !isStillActive(user)) {
            session.invalidate();
            SecurityContextHolder.clearContext();
            if (polling) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                response.sendRedirect(request.getContextPath() + "/login?expired");
            }
            return;
        }
        if (!polling) {
            recordActivity(session, now);
        }
        chain.doFilter(request, response);
    }

    private boolean isExpired(HttpSession session, Instant now) {
        return session.getAttribute(LAST_ACTIVITY) instanceof Instant last
                && !now.isBefore(last.plus(properties.idleTimeout()));
    }

    private boolean isStillActive(CurrentUser user) {
        return users.findById(user.id()).map(UserAccount::isActive).orElse(false);
    }
}
