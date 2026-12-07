
package com.library;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookController {

    private final BookRepository bookRepository;

    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // Display all books
    @GetMapping("/books")
    public String books(Model model) {
        model.addAttribute("books", bookRepository.findAll());
        return "books";
    }

    
// Add book
@PostMapping("/addBook")
public String addBook(
        @RequestParam("bookName") String bookName,
        @RequestParam("authorName") String authorName,
        @RequestParam("bookId") String bookId,
        @RequestParam("totalCopies") Integer totalCopies,
        RedirectAttributes redirectAttributes) {

    if (totalCopies == null || totalCopies < 1) {
        redirectAttributes.addFlashAttribute(
                "error", "Enter a valid number of copies!");
        return "redirect:/books";
    }

    Book book = new Book();
    book.setBookName(bookName);
    book.setAuthorName(authorName);
    book.setBookId(bookId);
    book.setTotalCopies(totalCopies);
    book.setAvailableCopies(totalCopies);
    book.setStatus("Available");

    bookRepository.save(book);

    redirectAttributes.addFlashAttribute(
            "success", "Book added successfully!");

    return "redirect:/books";
}


    // Delete book
    @PostMapping("/deleteBook")
    public String deleteBook(
            @RequestParam("bookId") String bookId,
            RedirectAttributes redirectAttributes) {

        bookRepository.deleteById(bookId);

        redirectAttributes.addFlashAttribute(
                "success", "Book deleted successfully!");

        return "redirect:/books";
    }

    // Search book
    @GetMapping("/searchBook")
    public String searchBook(
            @RequestParam("keyword") String keyword,
            Model model) {

        var allBooks = bookRepository.findAll();

        var filteredBooks = allBooks.stream()
                .filter(book ->
                        (book.getBookId() != null &&
                         book.getBookId().toLowerCase()
                         .contains(keyword.toLowerCase()))
                        ||
                        (book.getBookName() != null &&
                         book.getBookName().toLowerCase()
                         .contains(keyword.toLowerCase()))
                        ||
                        (book.getAuthorName() != null &&
                         book.getAuthorName().toLowerCase()
                         .contains(keyword.toLowerCase()))
                )
                .toList();

        model.addAttribute("books", filteredBooks);
        model.addAttribute("keyword", keyword);

        return "books";
    }

    // Open Edit Book page
@GetMapping("/editBook/{bookId}")
public String editBook(
        @PathVariable String bookId,
        Model model) {

    Book book = bookRepository.findById(bookId)
            .orElseThrow(() ->
                    new RuntimeException("Book not found"));

    model.addAttribute("book", book);

    return "edit-book";
}

// Update book details
@PostMapping("/updateBook")
public String updateBook(
        @RequestParam("bookId") String bookId,
        @RequestParam("bookName") String bookName,
        @RequestParam("authorName") String authorName,
        RedirectAttributes redirectAttributes) {

    Book book = bookRepository.findById(bookId)
            .orElseThrow(() ->
                    new RuntimeException("Book not found"));

    book.setBookName(bookName);
    book.setAuthorName(authorName);

    bookRepository.save(book);

    redirectAttributes.addFlashAttribute(
            "success", "Book updated successfully!");

    return "redirect:/books";
}
}
