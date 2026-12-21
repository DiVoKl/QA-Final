package edu.campus.helpdesk.web;

import edu.campus.helpdesk.model.Attachment;
import edu.campus.helpdesk.model.Category;
import edu.campus.helpdesk.model.Priority;
import edu.campus.helpdesk.model.Status;
import edu.campus.helpdesk.security.CurrentUser;
import edu.campus.helpdesk.service.InvalidTicketException;
import edu.campus.helpdesk.service.NewTicket;
import edu.campus.helpdesk.service.TicketFilter;
import edu.campus.helpdesk.service.TicketQueries;
import edu.campus.helpdesk.service.TicketService;
import edu.campus.helpdesk.service.UploadedFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The Reporter's pages, and the ticket page that all roles share. */
@Controller
@RequestMapping("/tickets")
class TicketController {

    private static final int MAX_FILE_NAME = 200;

    private final TicketService service;
    private final TicketQueries queries;
    private final ActionRunner actions;

    TicketController(TicketService service, TicketQueries queries, ActionRunner actions) {
        this.service = service;
        this.queries = queries;
        this.actions = actions;
    }

    @GetMapping
    String myTickets(@RequestParam(required = false) String status, @AuthenticationPrincipal CurrentUser user, Model model) {
        Status selected = Filters.parse(Status.class, status);
        model.addAttribute("tickets", queries.ownedBy(user, TicketFilter.byStatus(selected)));
        model.addAttribute("statuses", Status.values());
        model.addAttribute("selectedStatus", selected);
        return "my-tickets";
    }

    @GetMapping("/new")
    String newTicket(Model model) {
        return form(model, "", "", Map.of());
    }

    @PostMapping
    String create(@RequestParam(defaultValue = "") String category, @RequestParam(defaultValue = "") String description,
            @RequestParam(name = "attachment", required = false) List<MultipartFile> attachments,
            @AuthenticationPrincipal CurrentUser user, Model model, RedirectAttributes redirect) throws IOException {
        try {
            Long id = service.create(new NewTicket(category, description, read(attachments)), user);
            redirect.addFlashAttribute("success", "Ticket #" + id + " was created.");
            return "redirect:/tickets/" + id;
        } catch (InvalidTicketException invalid) {
            return form(model, category, description, invalid.getErrors());
        }
    }

    @GetMapping("/{id}")
    String details(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("details", queries.details(id, user));
        model.addAttribute("priorities", Priority.values());
        return "ticket";
    }

    @GetMapping("/{id}/attachment")
    ResponseEntity<byte[]> download(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        Attachment attachment = queries.attachment(id, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(attachment.getFileName(), StandardCharsets.UTF_8).build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                .body(attachment.getContent());
    }

    @PostMapping("/{id}/comments")
    String comment(@PathVariable Long id, @RequestParam(defaultValue = "") String text,
            @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> service.comment(id, text, user), "Your comment was added.", redirect);
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/close")
    String close(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> service.close(id, user), "The ticket was closed.", redirect);
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/reopen")
    String reopen(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user, RedirectAttributes redirect) {
        actions.run(() -> service.reopen(id, user), "The ticket was reopened.", redirect);
        return "redirect:/tickets/" + id;
    }

    private static String form(Model model, String category, String description, Map<String, String> errors) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("category", category);
        model.addAttribute("description", description);
        model.addAttribute("errors", errors);
        return "new-ticket";
    }

    /** A file field that was left empty still arrives, as a file with no name. */
    private static List<UploadedFile> read(List<MultipartFile> attachments) throws IOException {
        List<UploadedFile> files = new ArrayList<>();
        if (attachments != null) {
            for (MultipartFile attachment : attachments) {
                String name = safeName(attachment.getOriginalFilename());
                if (!name.isEmpty()) {
                    files.add(new UploadedFile(name, attachment.getBytes()));
                }
            }
        }
        return files;
    }

    /** Drops any folder and control characters, and keeps the end of a very long name with its extension. */
    private static String safeName(String original) {
        if (original == null) {
            return "";
        }
        String name = original.substring(Math.max(original.lastIndexOf('/'), original.lastIndexOf('\\')) + 1)
                .replaceAll("\\p{Cntrl}", "").strip();
        return name.length() <= MAX_FILE_NAME ? name : name.substring(name.length() - MAX_FILE_NAME);
    }
}
