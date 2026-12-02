package com.inspirecamp7.myspringboot4lab.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.inspirecamp7.myspringboot4lab.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import jakarta.validation.Validator;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookServiceTest {

    @Autowired
    private BookService service;

    @Autowired
    private BookRepository repository;

    @Autowired
    private Validator validator;

    private BookDTO.BookCreateRequest newRequest(String isbn) {
        BookDTO.BookCreateRequest request = new BookDTO.BookCreateRequest();
        request.setTitle("스프링 부트 입문");
        request.setAuthor("홍길동");
        request.setIsbn(isbn);
        request.setPublishDate(LocalDate.of(2025, 5, 7));
        request.setPrice(30000);
        return request;
    }

    @Test
    void createAndGetByIdAndIsbn() {
        BookDTO.BookResponse created = service.createBook(newRequest("9788956746425"));
        assertThat(created.getId()).isNotNull();
        assertThat(service.getBookById(created.getId()).getTitle()).isEqualTo("스프링 부트 입문");
        assertThat(service.getBookByIsbn("9788956746425").getAuthor()).isEqualTo("홍길동");
    }

    @Test
    void listUsesStreamToReturnDtoObjects() {
        repository.save(new Book("자바 입문", "박둘리", "9788956746432",
                LocalDate.of(2024, 5, 1), 28000));
        assertThat(service.getAllBooks())
                .extracting(BookDTO.BookResponse::getTitle)
                .contains("자바 입문");
    }

    @Test
    void updateOnlyProvidedFields() {
        BookDTO.BookResponse created = service.createBook(newRequest("9788956746433"));
        BookDTO.BookUpdateRequest update = new BookDTO.BookUpdateRequest();
        update.setTitle("수정된 제목");
        update.setPrice(41000);

        BookDTO.BookResponse result = service.updateBook(created.getId(), update);
        assertThat(result.getTitle()).isEqualTo("수정된 제목");
        assertThat(result.getPrice()).isEqualTo(41000);
        assertThat(result.getAuthor()).isEqualTo("홍길동");
        assertThat(result.getIsbn()).isEqualTo("9788956746433");
        assertThat(result.getPublishDate()).isEqualTo(LocalDate.of(2025, 5, 7));
    }

    @Test
    void deleteRemovesBook() {
        BookDTO.BookResponse created = service.createBook(newRequest("9788956746434"));
        service.deleteBook(created.getId());
        repository.flush();
        assertThat(repository.findById(created.getId())).isEmpty();
    }

    @Test
    void absentBookReturnsBusiness404() {
        assertThatThrownBy(() -> service.getBookById(-100L))
                .isInstanceOf(BusinessException.class)
                .satisfies(throwable -> assertThat(((BusinessException) throwable).getErrorCode())
                        .isEqualTo(ErrorCode.BOOK_NOT_FOUND));
    }

    @Test
    void duplicateIsbnReturnsBusiness409() {
        service.createBook(newRequest("9788956746435"));
        assertThatThrownBy(() -> service.createBook(newRequest("9788956746435")))
                .isInstanceOf(BusinessException.class)
                .satisfies(throwable -> assertThat(((BusinessException) throwable).getErrorCode())
                        .isEqualTo(ErrorCode.ISBN_DUPLICATE));
    }

    @Test
    void validationRejectsBlankTitleAndNegativePrice() {
        BookDTO.BookCreateRequest request = newRequest("9788956746436");
        request.setTitle(" ");
        request.setPrice(-100);
        assertThat(validator.validate(request))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("title", "price");
    }

    @Test
    void validationAllowsPartialUpdatesButRejectsBlankAuthor() {
        BookDTO.BookUpdateRequest update = new BookDTO.BookUpdateRequest();
        update.setPrice(5000);
        assertThat(validator.validate(update)).isEmpty();
        update.setAuthor(" ");
        assertThat(validator.validate(update)).isNotEmpty();
    }
}
