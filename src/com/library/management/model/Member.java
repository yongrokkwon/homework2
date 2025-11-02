package com.library.management.model;

import java.util.ArrayList;

/**
 * 회원 정보 및 대출 현황을 관리하는 엔티티 클래스
 */
public class Member {
    private String memberId;
    private String name;
    private ArrayList<Book> borrowedBooks;
    private static final int MAX_BORROW_LIMIT = 3;

    public Member(String memberId, String name) {
        this.memberId = memberId;
        this.name = name;
        this.borrowedBooks = new ArrayList<>();
    }

    public void borrowBook(Book book) throws Exception {
        if (borrowedBooks.size() >= MAX_BORROW_LIMIT) {
            throw new Exception("대출 한도 초과: 최대 " + MAX_BORROW_LIMIT + "권까지 가능합니다.");
        }
        borrowedBooks.add(book);
    }

    public void returnBook(Book book) {
        borrowedBooks.remove(book);
    }

    public boolean hasBorrowed(Book book) {
        return borrowedBooks.contains(book);
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public ArrayList<Book> getBorrowedBooks() {
        return new ArrayList<>(borrowedBooks);
    }

    public int getBorrowedCount() {
        return borrowedBooks.size();
    }

    @Override
    public String toString() {
        return String.format("회원ID: %s, 이름: %s, 대출권수: %d/3",
                memberId, name, borrowedBooks.size());
    }
}