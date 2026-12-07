
package com.library;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class IssueBookController {

    private final IssueBookRepository issueBookRepository;
    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;

    public IssueBookController(
            IssueBookRepository issueBookRepository,
            BookRepository bookRepository,
            StudentRepository studentRepository) {

        this.issueBookRepository = issueBookRepository;
        this.bookRepository = bookRepository;
        this.studentRepository = studentRepository;
    }

    // Display Issue Book page
    @GetMapping("/issueBook")
    public String showIssueBookPage(Model model) {

        model.addAttribute("books", bookRepository.findAll());
        model.addAttribute("students", studentRepository.findAll());
        model.addAttribute("issuedBooks", issueBookRepository.findAll());

        return "issue-book";
    }

    // Issue a book and update available copies
    @PostMapping("/issueBook")
    @Transactional
    public String issueBook(
            @RequestParam("bookId") String bookId,
            @RequestParam("studentId") String studentId,
            @RequestParam("issueDate") String issueDate,
            RedirectAttributes redirectAttributes) {

        // Check whether the book exists
        Book book = bookRepository.findById(bookId).orElse(null);

        if (book == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Book not found!");
            return "redirect:/issueBook";
        }

        // Check whether the student exists
        if (!studentRepository.existsById(studentId)) {
            redirectAttributes.addFlashAttribute(
                    "error", "Student not found!");
            return "redirect:/issueBook";
        }

        // Check available copies
        int availableCopies = book.getAvailableCopies();

        if (availableCopies <= 0) {
            redirectAttributes.addFlashAttribute(
                    "error", "No copies are available for this book!");
            return "redirect:/issueBook";
        }

        // Create issue record
        IssueBook issuedBook = new IssueBook();

        issuedBook.setIssueId(UUID.randomUUID().toString());
        issuedBook.setBookId(bookId);
        issuedBook.setStudentId(studentId);
        issuedBook.setIssueDate(issueDate);

        LocalDate issuedOn = LocalDate.parse(issueDate);
        LocalDate dueOn = issuedOn.plusDays(10);

        issuedBook.setDueDate(dueOn.toString());
        issuedBook.setPenalty(0);
        issuedBook.setReturnDate("");
        issuedBook.setStatus("Issued");

        // Decrease available copies by 1
        int remainingCopies = availableCopies - 1;

        book.setAvailableCopies(remainingCopies);

        if (remainingCopies > 0) {
            book.setStatus("Available");
        } else {
            book.setStatus("Out of Stock");
        }

        // Save updated book and issue record
        bookRepository.save(book);
        issueBookRepository.save(issuedBook);

        redirectAttributes.addFlashAttribute(
                "success", "Book issued successfully!");

        return "redirect:/issueBook";
    }
}