package edu.campus.helpdesk.web;

import edu.campus.helpdesk.model.Category;
import edu.campus.helpdesk.model.Priority;
import edu.campus.helpdesk.model.Status;
import edu.campus.helpdesk.security.CurrentUser;
import edu.campus.helpdesk.service.AgentService;
import edu.campus.helpdesk.service.ReportService;
import edu.campus.helpdesk.service.TicketFilter;
import edu.campus.helpdesk.service.TicketQueries;
import edu.campus.helpdesk.service.TicketService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The Manager's pages: all tickets, agents and reports. */
@Controller
@RequestMapping("/manager")
class ManagerController {

    private final TicketService service;
    private final TicketQueries queries;
    private final AgentService agents;
    private final ReportService reports;
    private final ActionRunner actions;

    ManagerController(TicketService service, TicketQueries queries, AgentService agents, ReportService reports,
            ActionRunner actions) {
        this.service = service;
        this.queries = queries;
        this.agents = agents;
        this.reports = reports;
        this.actions = actions;
    }

    @GetMapping("/tickets")
    String tickets(@RequestParam(required = false) String category, @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority, @RequestParam(required = false) Long agent,
            @AuthenticationPrincipal CurrentUser user, Model model) {
        TicketFilter filter = new TicketFilter(Filters.parse(Category.class, category),
                Filters.parse(Status.class, status), Filters.parse(Priority.class, priority), agent);
        model.addAttribute("tickets", queries.all(user, filter));
        model.addAttribute("filter", filter);
        model.addAttribute("categories", Category.values());
        model.addAttribute("statuses", Status.values());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("agents", agents.agents(user));
        return "manager-tickets";
    }

    @PostMapping("/tickets/{id}/assign")
    String assign(@PathVariable Long id, @RequestParam(required = false) Long agent,
            @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> service.assign(id, agent, user), "The ticket was assigned.", redirect);
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/tickets/{id}/reassign")
    String reassign(@PathVariable Long id, @RequestParam(required = false) Long agent,
            @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> service.reassign(id, agent, user), "The ticket was reassigned.", redirect);
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/tickets/{id}/priority")
    String priority(@PathVariable Long id, @RequestParam(defaultValue = "") String priority,
            @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> service.setPriority(id, priority, user), "The priority was changed.", redirect);
        return "redirect:/tickets/" + id;
    }

    @GetMapping("/agents")
    String agents(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("agents", agents.agents(user));
        return "manager-agents";
    }

    @PostMapping("/agents/{id}/activate")
    String activate(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> agents.setActive(id, true, user), "The agent is now Active.", redirect);
        return "redirect:/manager/agents";
    }

    @PostMapping("/agents/{id}/deactivate")
    String deactivate(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> agents.setActive(id, false, user), "The agent is now Inactive.", redirect);
        return "redirect:/manager/agents";
    }

    @GetMapping("/reports")
    String reports(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("report", reports.create(user));
        return "manager-reports";
    }
}
