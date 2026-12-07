
package com.library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class ReturnBookController {

    private final IssueBookRepository issueBookRepository;

    public ReturnBookController(
            IssueBookRepository issueBookRepository) {
        this.issueBookRepository = issueBookRepository;
    }

    // Display issued books
   @GetMapping("/return")
public String showReturnPage(Model model) {

    java.util.List<IssueBook> issuedBooks =
            issueBookRepository.findAll();

    for (IssueBook book : issuedBooks) {

        if ((book.getDueDate() == null || book.getDueDate().isBlank())
                && book.getIssueDate() != null
                && !book.getIssueDate().isBlank()) {

            LocalDate issuedOn =
                    LocalDate.parse(book.getIssueDate());

            LocalDate dueOn = issuedOn.plusDays(10);

            book.setDueDate(dueOn.toString());

            issueBookRepository.save(book);
        }
    }

    model.addAttribute("issuedBooks", issuedBooks);

    return "return-book";
}
    

    // Return a book
    @PostMapping("/returnBook")
    public String returnBook(
            @RequestParam("issueId") String issueId,
            RedirectAttributes redirectAttributes) {

        IssueBook book = issueBookRepository.findById(issueId)
                .orElseThrow(() ->
                        new RuntimeException("Issue record not found"));

        if (!"Issued".equals(book.getStatus())) {
            redirectAttributes.addFlashAttribute(
                    "error", "This book has already been returned!");
            return "redirect:/return";
        }

        book.setStatus("Returned");
        LocalDate dueOn = LocalDate.parse(book.getDueDate());

        long lateDays = Math.max(0, ChronoUnit.DAYS.between(dueOn, LocalDate.now()));

        int penalty = (int) lateDays * 10;

        book.setPenalty(penalty);
        book.setReturnDate(LocalDate.now().toString());

        issueBookRepository.save(book);

        redirectAttributes.addFlashAttribute(
        "success", "Book returned successfully! Penalty: ₹" + penalty);

        return "redirect:/return";
    }
}
