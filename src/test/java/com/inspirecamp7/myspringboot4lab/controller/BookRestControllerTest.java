package com.inspirecamp7.myspringboot4lab.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookRestControllerTest {

    @Autowired
    private BookRestController controller;

    @Autowired
    private BookRepository repository;

    private Book newBook(String isbn) {
        return new Book("스프링 부트 입문", "홍길동", isbn,
                LocalDate.of(2025, 5, 7), 30000);
    }

    @Test
    void createBookReturns201() {
        var response = controller.createBook(newBook("9788956746425"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
    }

    @Test
    void findAllAndFindById() {
        Book book = repository.saveAndFlush(newBook("9788956746426"));
        assertThat(controller.getAllBooks()).extracting(Book::getId).contains(book.getId());
        assertThat(controller.getBookById(book.getId()).getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(controller.getBookById(-1L).getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void findByIsbnAndHandleMissingBook() {
        repository.saveAndFlush(newBook("9788956746427"));
        assertThat(controller.getBookByIsbn("9788956746427").getAuthor()).isEqualTo("홍길동");
        assertThatThrownBy(() -> controller.getBookByIsbn("no-such-book"))
                .isInstanceOf(BusinessException.class)
                .satisfies(error -> assertThat(((BusinessException) error).getHttpStatus())
                        .isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void updateExistingBook() {
        Book saved = repository.saveAndFlush(newBook("9788956746428"));
        Book modified = new Book("수정한 제목", "박둘리", "9788956746428",
                LocalDate.of(2026, 1, 1), 42000);
        Book updated = controller.updateBook(saved.getId(), modified);
        assertThat(updated.getTitle()).isEqualTo("수정한 제목");
        assertThat(updated.getPrice()).isEqualTo(42000);
        assertThat(repository.findById(saved.getId())).isPresent();
    }

    @Test
    void deleteBookAndReturn204() {
        Book saved = repository.saveAndFlush(newBook("9788956746429"));
        assertThat(controller.deleteBook(saved.getId()).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(repository.findById(saved.getId())).isEmpty();
        assertThatThrownBy(() -> controller.deleteBook(saved.getId()))
                .isInstanceOf(BusinessException.class);
    }
}
