package edu.campus.helpdesk.web;

import edu.campus.helpdesk.model.Status;
import edu.campus.helpdesk.security.CurrentUser;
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

/** The Support Agent's workspace. */
@Controller
@RequestMapping("/agent/tickets")
class AgentController {

    private static final String SORT_BY_DATE = "created";

    private final TicketService service;
    private final TicketQueries queries;
    private final ActionRunner actions;

    AgentController(TicketService service, TicketQueries queries, ActionRunner actions) {
        this.service = service;
        this.queries = queries;
        this.actions = actions;
    }

    @GetMapping
    String assigned(@RequestParam(required = false) String status, @RequestParam(required = false) String sort,
            @AuthenticationPrincipal CurrentUser user, Model model) {
        Status selected = Filters.parse(Status.class, status);
        boolean sortByDate = SORT_BY_DATE.equals(sort);
        model.addAttribute("tickets", queries.assignedTo(user, TicketFilter.byStatus(selected), sortByDate));
        model.addAttribute("statuses", Status.values());
        model.addAttribute("selectedStatus", selected);
        model.addAttribute("sortByDate", sortByDate);
        return "agent-tickets";
    }

    @PostMapping("/{id}/start")
    String start(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> service.startWork(id, user), "The ticket is now In Progress.", redirect);
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/resolve")
    String resolve(@PathVariable Long id, @RequestParam(defaultValue = "") String solution,
            @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> service.resolve(id, solution, user), "The ticket was marked as resolved.", redirect);
        return "redirect:/tickets/" + id;
    }
}
