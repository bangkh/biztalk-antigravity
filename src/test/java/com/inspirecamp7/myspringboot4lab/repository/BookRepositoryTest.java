package com.inspirecamp7.myspringboot4lab.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional // Each test rolls back its changes.
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void testCreateBook() {
        // Given
        Book book = new Book("스프링 부트 입문", "홍길동", "9788956746425",
                LocalDate.of(2025, 5, 7), 30000);

        // When
        Book savedBook = bookRepository.saveAndFlush(book);
        Long savedId = savedBook.getId();
        entityManager.clear();

        // Then
        assertThat(savedId).isNotNull();
        Optional<Book> foundBook = bookRepository.findById(savedId);
        assertThat(foundBook).isPresent();
        assertThat(foundBook.get().getTitle()).isEqualTo("스프링 부트 입문");
        assertThat(foundBook.get().getIsbn()).isEqualTo("9788956746425");
    }

    @Test
    void testFindByIsbn() {
        // Given
        Book book = new Book("JPA 프로그래밍", "박둘리", "9788956746432",
                LocalDate.of(2025, 4, 30), 35000);
        bookRepository.saveAndFlush(book);
        entityManager.clear();

        // When
        Optional<Book> foundBook = bookRepository.findByIsbn("9788956746432");

        // Then
        assertThat(foundBook).isPresent();
        assertThat(foundBook.get().getAuthor()).isEqualTo("박둘리");
        assertThat(bookRepository.findByIsbn("0000000000000")).isEmpty();
    }

    @Test
    void testFindByAuthor() {
        // Given
        bookRepository.save(new Book("자바 첫걸음", "김자바", "9780000000001",
                LocalDate.of(2024, 3, 1), 20000));
        bookRepository.save(new Book("스프링 실습", "김자바", "9780000000002",
                LocalDate.of(2024, 4, 1), 25000));
        bookRepository.save(new Book("클린 코드", "박둘리", "9780000000003",
                LocalDate.of(2023, 5, 1), 30000));
        bookRepository.flush();
        entityManager.clear();

        // When
        List<Book> books = bookRepository.findByAuthor("김자바");

        // Then
        assertThat(books).hasSize(2);
        assertThat(books).extracting(Book::getTitle)
                .containsExactlyInAnyOrder("자바 첫걸음", "스프링 실습");
    }

    @Test
    void testUpdateBook() {
        // Given
        Book book = bookRepository.saveAndFlush(new Book("수정 전 제목", "홍길동",
                "9780000000004", LocalDate.of(2025, 1, 1), 18000));
        Long bookId = book.getId();

        // When
        book.setTitle("수정된 제목");
        book.setAuthor("새로운 저자");
        book.setPrice(22000);
        book.setPublishDate(LocalDate.of(2025, 2, 1));
        bookRepository.flush(); // Dirty checking writes changes on flush.
        entityManager.clear();

        // Then
        Book updatedBook = bookRepository.findById(bookId).orElseThrow();
        assertThat(updatedBook.getTitle()).isEqualTo("수정된 제목");
        assertThat(updatedBook.getAuthor()).isEqualTo("새로운 저자");
        assertThat(updatedBook.getPrice()).isEqualTo(22000);
        assertThat(updatedBook.getPublishDate()).isEqualTo(LocalDate.of(2025, 2, 1));
    }

    @Test
    void testDeleteBook() {
        // Given
        Book book = bookRepository.saveAndFlush(new Book("삭제할 도서", "테스트 저자",
                "9780000000005", LocalDate.of(2024, 12, 1), 10000));
        Long bookId = book.getId();

        // When
        bookRepository.deleteById(bookId);
        bookRepository.flush();
        entityManager.clear();

        // Then
        assertThat(bookRepository.findById(bookId)).isEmpty();
        assertThat(bookRepository.existsById(bookId)).isFalse();
    }
}
