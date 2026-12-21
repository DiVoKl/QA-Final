package edu.campus.helpdesk.web;

import edu.campus.helpdesk.service.RuleViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Runs an action and passes its result on to the next page as a message. */
@Component
class ActionRunner {

    void run(Runnable action, String successMessage, RedirectAttributes redirect) {
        try {
            action.run();
            redirect.addFlashAttribute("success", successMessage);
        } catch (RuleViolationException refused) {
            redirect.addFlashAttribute("problem", refused.getMessage());
        } catch (OptimisticLockingFailureException conflict) {
            redirect.addFlashAttribute("problem", "Someone else has just changed this ticket. Check it and try again.");
        }
    }
}
