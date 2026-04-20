package re.hackathon01.Controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import re.hackathon01.model.Book;
import re.hackathon01.service.BookService;

@Controller
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("books", bookService.findAll());
        return "books/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("book", new Book());
        return "books/create";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("book") Book book,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "books/create";
        }
        bookService.create(book);
        redirectAttributes.addFlashAttribute("message", "Đã thêm sách thành công.");
        return "redirect:/books";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return bookService.findById(id)
                .map(book -> {
                    model.addAttribute("book", book);
                    return "books/edit";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("message", "Không tìm thấy sách cần chỉnh sửa.");
                    return "redirect:/books";
                });
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("book") Book book,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "books/edit";
        }
        return bookService.update(id, book)
                .map(updatedBook -> {
                    redirectAttributes.addFlashAttribute("message", "Đã cập nhật sách thành công.");
                    return "redirect:/books";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("message", "Không thể cập nhật vì sách không tồn tại.");
                    return "redirect:/books";
                });
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        boolean deleted = bookService.delete(id);
        redirectAttributes.addFlashAttribute(
                "message",
                deleted ? "Đã xóa sách khỏi bộ nhớ." : "Không tìm thấy sách để xóa."
        );
        return "redirect:/books";
    }
}
