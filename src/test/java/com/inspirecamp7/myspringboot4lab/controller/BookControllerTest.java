package com.inspirecamp7.myspringboot4lab.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.inspirecamp7.myspringboot4lab.dto.BookDTO;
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
class BookControllerTest {

    @Autowired
    private BookController controller;

    @Autowired
    private BookRepository repository;

    @Test
    void controllerDelegatesCrudToServiceAndUsesDtos() {
        BookDTO.BookCreateRequest request = new BookDTO.BookCreateRequest();
        request.setTitle("Clean Code");
        request.setAuthor("Robert C. Martin");
        request.setIsbn("9780132350884");
        request.setPrice(30000);
        request.setPublishDate(LocalDate.of(2008, 8, 1));

        var created = controller.createBook(request);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).isNotNull();
        Long id = created.getBody().getId();

        assertThat(controller.getBookById(id).getTitle()).isEqualTo("Clean Code");
        assertThat(controller.getBookByIsbn("9780132350884").getId()).isEqualTo(id);
        assertThat(controller.getAllBooks()).extracting(BookDTO.BookResponse::getId).contains(id);

        BookDTO.BookUpdateRequest update = new BookDTO.BookUpdateRequest();
        update.setAuthor("수정된 저자");
        assertThat(controller.updateBook(id, update).getAuthor()).isEqualTo("수정된 저자");

        assertThat(controller.deleteBook(id).getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        repository.flush();
        assertThat(repository.findById(id)).isEmpty();
    }
}
