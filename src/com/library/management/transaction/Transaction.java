package com.library.management.transaction;

import java.util.Date;

import com.library.management.model.Book;
import com.library.management.model.Member;

/**
 * 모든 거래의 기본이 되는 추상 클래스
 * 대출, 반납, 연장 등 모든 거래 타입의 공통 속성과 메서드를 정의
 */
public abstract class Transaction {
    protected String transactionId;
    protected Book book;
    protected Member member;
    protected Date transactionDate;
    protected String status;  // ACTIVE, COMPLETED, CANCELLED

    public Transaction(Book book, Member member) {
        this.transactionId = generateTransactionId();
        this.book = book;
        this.member = member;
        this.transactionDate = new Date();
        this.status = "ACTIVE";
    }

    /**
     * 고유한 트랜잭션 ID 생성
     */
    private String generateTransactionId() {
        return getTransactionType() + "_" + System.currentTimeMillis();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Book getBook() {
        return book;
    }

    public Member getMember() {
        return member;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    /**
     * 트랜잭션 처리 - 하위 클래스에서 구현
     */
    public abstract void process() throws Exception;

    /**
     * 트랜잭션 완료 처리 - 하위 클래스에서 구현
     */
    public abstract void complete() throws Exception;

    /**
     * 트랜잭션 취소 - 하위 클래스에서 구현
     */
    public abstract void cancel() throws Exception;

    /**
     * 트랜잭션 타입 반환 - 하위 클래스에서 구현
     */
    public abstract String getTransactionType();

    /**
     * 트랜잭션 상세 정보 반환 - 하위 클래스에서 구현
     */
    public abstract String getDetails();
}