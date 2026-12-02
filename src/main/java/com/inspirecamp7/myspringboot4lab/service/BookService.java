package com.inspirecamp7.myspringboot4lab.service;

import com.inspirecamp7.myspringboot4lab.dto.BookDTO;
import com.inspirecamp7.myspringboot4lab.entity.Book;
import com.inspirecamp7.myspringboot4lab.exception.BusinessException;
import com.inspirecamp7.myspringboot4lab.exception.ErrorCode;
import com.inspirecamp7.myspringboot4lab.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookDTO.BookResponse> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookDTO.BookResponse::from)
                .toList();
    }

    public BookDTO.BookResponse getBookById(Long id) {
        return BookDTO.BookResponse.from(requireBook(id));
    }

    public BookDTO.BookResponse getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.BOOK_NOT_FOUND, "ISBN " + isbn + "에 해당하는 도서가 없습니다."));
        return BookDTO.BookResponse.from(book);
    }

    @Transactional
    public BookDTO.BookResponse createBook(BookDTO.BookCreateRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new BusinessException(
                    ErrorCode.ISBN_DUPLICATE, "이미 등록된 ISBN입니다: " + request.getIsbn());
        }
        Book book = new Book(request.getTitle(), request.getAuthor(),
                request.getIsbn(), request.getPublishDate(), request.getPrice());
        Book saved = bookRepository.save(book);
        return BookDTO.BookResponse.from(saved);
    }

    @Transactional
    public BookDTO.BookResponse updateBook(Long id, BookDTO.BookUpdateRequest request) {
        Book existing = requireBook(id);

        // Exercise 2-3: change only fields supplied in the request.
        if (request.getTitle() != null) {
            existing.setTitle(request.getTitle());
        }
        if (request.getAuthor() != null) {
            existing.setAuthor(request.getAuthor());
        }
        if (request.getPrice() != null) {
            existing.setPrice(request.getPrice());
        }
        if (request.getPublishDate() != null) {
            existing.setPublishDate(request.getPublishDate());
        }
        // Within the transaction JPA dirty checking persists these changes.
        return BookDTO.BookResponse.from(existing);
    }

    @Transactional
    public void deleteBook(Long id) {
        bookRepository.delete(requireBook(id));
    }

    private Book requireBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.BOOK_NOT_FOUND, "ID " + id + "에 해당하는 도서가 없습니다."));
    }
}
