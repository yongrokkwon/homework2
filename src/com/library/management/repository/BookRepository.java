package com.library.management.repository;

import com.library.management.model.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Book 엔티티의 데이터 접근을 담당하는 Repository 클래스
 * Repository 패턴을 통해 데이터 접근 로직을 캡슐화
 */
public class BookRepository {
    private List<Book> books;
    private int isbnCounter;

    public BookRepository() {
        this.books = new ArrayList<>();
        this.isbnCounter = 1000;
        initializeSampleData();
    }

    /**
     * 샘플 데이터 초기화
     */
    private void initializeSampleData() {
        save(new Book("자바의 정석", "남궁성", "ISBN001"));
        save(new Book("클린 코드", "로버트 마틴", "ISBN002"));
        save(new Book("디자인 패턴", "GoF", "ISBN003"));
        save(new Book("리팩토링", "마틴 파울러", "ISBN004"));
        save(new Book("이펙티브 자바", "조슈아 블로크", "ISBN005"));
    }

    /**
     * 도서 저장
     * @param book 저장할 도서
     * @return 저장된 도서
     */
    public Book save(Book book) {
        books.add(book);
        return book;
    }

    /**
     * ISBN으로 도서 검색
     * @param isbn 검색할 ISBN
     * @return 도서 Optional
     */
    public Optional<Book> findByIsbn(String isbn) {
        return books.stream()
                .filter(book -> book.getIsbn().equals(isbn))
                .findFirst();
    }

    /**
     * 모든 도서 조회
     * @return 전체 도서 목록
     */
    public List<Book> findAll() {
        return new ArrayList<>(books);
    }

    /**
     * 대출 가능한 도서 조회
     * @return 대출 가능한 도서 목록
     */
    public List<Book> findAvailableBooks() {
        List<Book> availableBooks = new ArrayList<>();
        for (Book book : books) {
            if (book.isAvailable()) {
                availableBooks.add(book);
            }
        }
        return availableBooks;
    }

    /**
     * 도서 삭제
     * @param book 삭제할 도서
     * @return 삭제 성공 여부
     */
    public boolean delete(Book book) {
        return books.remove(book);
    }

    /**
     * ISBN으로 도서 삭제
     * @param isbn 삭제할 도서의 ISBN
     * @return 삭제 성공 여부
     */
    public boolean deleteByIsbn(String isbn) {
        return books.removeIf(book -> book.getIsbn().equals(isbn));
    }

    /**
     * 도서 존재 여부 확인
     * @param book 확인할 도서
     * @return 존재 여부
     */
    public boolean exists(Book book) {
        return books.contains(book);
    }

    /**
     * ISBN 존재 여부 확인
     * @param isbn 확인할 ISBN
     * @return 존재 여부
     */
    public boolean existsByIsbn(String isbn) {
        return books.stream().anyMatch(book -> book.getIsbn().equals(isbn));
    }

    /**
     * 자동 ISBN 생성
     * @return 생성된 ISBN
     */
    public String generateISBN() {
        return "ISBN" + String.format("%04d", isbnCounter++);
    }

    /**
     * 전체 도서 개수
     * @return 도서 개수
     */
    public int count() {
        return books.size();
    }

    /**
     * 대출 가능한 도서 개수
     * @return 대출 가능 도서 개수
     */
    public int countAvailable() {
        return (int) books.stream()
                .filter(Book::isAvailable)
                .count();
    }
}