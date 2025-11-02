package com.library.management.service;

import com.library.management.model.Book;
import com.library.management.model.Member;

// 도서관 핵심 기능 인터페이스
public interface LibraryOperations {
    void borrowBook(Book book, Member member) throws Exception;
    void returnBook(Book book, Member member) throws Exception;
    void renewBook(Book book, Member member) throws Exception;
}