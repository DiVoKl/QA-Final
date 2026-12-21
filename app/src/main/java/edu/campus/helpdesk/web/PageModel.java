package edu.campus.helpdesk.web;

import edu.campus.helpdesk.model.Role;
import edu.campus.helpdesk.security.CurrentUser;
import edu.campus.helpdesk.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Adds what the shared page header needs. */
@ControllerAdvice
public class PageModel {

    private final NotificationService notifications;

    public PageModel(NotificationService notifications) {
        this.notifications = notifications;
    }

    @ModelAttribute
    void addHeader(@AuthenticationPrincipal CurrentUser user, Model model) {
        if (user == null) {
            return;
        }
        model.addAttribute("me", user);
        if (user.role() == Role.REPORTER) {
            model.addAttribute("unread", notifications.unreadCount(user));
        }
    }
}
