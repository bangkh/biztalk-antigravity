package com.inspirecamp7.myspringboot4lab.dto;

import com.inspirecamp7.myspringboot4lab.entity.Book;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;

/**
 * Data transfer objects for the book-management API.
 * Entity classes stay inside the repository/service layers.
 */
public final class BookDTO {
    private BookDTO() {
    }

    public static class BookCreateRequest {
        @NotBlank(message = "도서 제목은 필수입니다.")
        private String title;

        @NotBlank(message = "저자명은 필수입니다.")
        private String author;

        @NotBlank(message = "ISBN은 필수입니다.")
        @Pattern(regexp = "[0-9]{10}|[0-9]{13}", message = "ISBN은 숫자 10자리 또는 13자리여야 합니다.")
        private String isbn;

        @NotNull(message = "출판일자는 필수입니다.")
        @PastOrPresent(message = "출판일자는 미래일 수 없습니다.")
        private LocalDate publishDate;

        @NotNull(message = "가격은 필수입니다.")
        @PositiveOrZero(message = "가격은 0 이상이어야 합니다.")
        private Integer price;

        public BookCreateRequest() {
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public String getIsbn() { return isbn; }
        public void setIsbn(String isbn) { this.isbn = isbn; }
        public LocalDate getPublishDate() { return publishDate; }
        public void setPublishDate(LocalDate publishDate) { this.publishDate = publishDate; }
        public Integer getPrice() { return price; }
        public void setPrice(Integer price) { this.price = price; }
    }

    /**
     * Null means "keep the existing value" as required by exercise 2-3.
     */
    public static class BookUpdateRequest {
        @Pattern(regexp = ".*\\S.*", message = "도서 제목은 공백만으로 구성될 수 없습니다.")
        private String title;

        @Pattern(regexp = ".*\\S.*", message = "저자명은 공백만으로 구성될 수 없습니다.")
        private String author;

        @PastOrPresent(message = "출판일자는 미래일 수 없습니다.")
        private LocalDate publishDate;

        @PositiveOrZero(message = "가격은 0 이상이어야 합니다.")
        private Integer price;

        public BookUpdateRequest() {
        }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public LocalDate getPublishDate() { return publishDate; }
        public void setPublishDate(LocalDate publishDate) { this.publishDate = publishDate; }
        public Integer getPrice() { return price; }
        public void setPrice(Integer price) { this.price = price; }
    }

    public static class BookResponse {
        private final Long id;
        private final String title;
        private final String author;
        private final String isbn;
        private final LocalDate publishDate;
        private final Integer price;

        public BookResponse(Long id, String title, String author, String isbn,
                            LocalDate publishDate, Integer price) {
            this.id = id;
            this.title = title;
            this.author = author;
            this.isbn = isbn;
            this.publishDate = publishDate;
            this.price = price;
        }

        public static BookResponse from(Book book) {
            return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(),
                    book.getIsbn(), book.getPublishDate(), book.getPrice());
        }

        public Long getId() { return id; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public String getIsbn() { return isbn; }
        public LocalDate getPublishDate() { return publishDate; }
        public Integer getPrice() { return price; }
    }
}
