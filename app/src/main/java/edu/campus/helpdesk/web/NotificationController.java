package edu.campus.helpdesk.web;

import edu.campus.helpdesk.security.CurrentUser;
import edu.campus.helpdesk.security.SessionGuardFilter;
import edu.campus.helpdesk.service.NotificationService;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
class NotificationController {

    private final NotificationService notifications;

    NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping("/notifications")
    String list(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("notifications", notifications.of(user));
        return "notifications";
    }

    @PostMapping("/notifications/{id}/open")
    String open(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        return "redirect:/tickets/" + notifications.open(id, user);
    }

    /** Called by app.js to update the counter in the header. */
    @GetMapping(SessionGuardFilter.POLLING_PATH)
    @ResponseBody
    Map<String, Long> poll(@AuthenticationPrincipal CurrentUser user) {
        return Map.of("unread", notifications.unreadCount(user));
    }
}
