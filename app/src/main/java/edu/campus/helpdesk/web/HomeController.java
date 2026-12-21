package edu.campus.helpdesk.web;

import edu.campus.helpdesk.DemoData;
import edu.campus.helpdesk.security.CurrentUser;
import edu.campus.helpdesk.service.DemoLogins;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class HomeController {

    private final DemoLogins demoLogins;

    HomeController(DemoLogins demoLogins) {
        this.demoLogins = demoLogins;
    }

    @GetMapping("/")
    String home(@AuthenticationPrincipal CurrentUser user) {
        return switch (user.role()) {
            case REPORTER -> "redirect:/tickets";
            case AGENT -> "redirect:/agent/tickets";
            case MANAGER -> "redirect:/manager/tickets";
        };
    }

    @GetMapping("/login")
    String login(@AuthenticationPrincipal CurrentUser user, Model model) {
        if (user != null) {
            return "redirect:/";
        }
        model.addAttribute("demoAccounts", demoLogins.accounts());
        model.addAttribute("demoPassword", DemoData.DEMO_PASSWORD);
        return "login";
    }
}
