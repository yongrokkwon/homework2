package com.library.management.transaction;

import java.util.Date;

import com.library.management.model.Book;
import com.library.management.model.Member;

import java.util.Calendar;
import java.text.SimpleDateFormat;

/**
 * 도서 대출 트랜잭션 클래스
 * Transaction 추상 클래스를 상속받아 대출 관련 기능을 구현
 */
public class Loan extends Transaction {
    private Date dueDate;
    private Date returnDate;
    private int renewalCount;
    private static final int LOAN_PERIOD_DAYS = 7;
    private static final int MAX_RENEWALS = 2;

    public Loan(Book book, Member member) {
        super(book, member);
        this.renewalCount = 0;

        // 반납예정일 계산 (대출일로부터 7일 후)
        Calendar cal = Calendar.getInstance();
        cal.setTime(transactionDate);
        cal.add(Calendar.DAY_OF_MONTH, LOAN_PERIOD_DAYS);
        this.dueDate = cal.getTime();
    }
    
    @Override
    public void process() throws Exception {
        if (!book.isAvailable()) {
            throw new Exception("이미 대출된 책입니다.");
        }
        book.setAvailable(false);
        member.borrowBook(book);
    }

    @Override
    public void complete() throws Exception {
        this.returnDate = new Date();
        this.status = "COMPLETED";
        book.setAvailable(true);
        member.returnBook(book);
    }

    @Override
    public void cancel() throws Exception {
        if (isActive()) {
            this.status = "CANCELLED";
            book.setAvailable(true);
            member.returnBook(book);
        }
    }
    
    @Override
    public String getTransactionType() {
        return "LOAN";
    }
    
    @Override
    public String getDetails() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String returnDateStr = (returnDate == null) ? "대출중" : sdf.format(returnDate);
        return String.format("도서: %s | 회원: %s | 대출일: %s | 반납예정: %s | 반납: %s | 연장횟수: %d/%d",
                           book.getTitle(), member.getName(),
                           sdf.format(transactionDate), sdf.format(dueDate),
                           returnDateStr, renewalCount, MAX_RENEWALS);
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public int getRenewalCount() {
        return renewalCount;
    }

    public void incrementRenewalCount() {
        renewalCount++;
    }

    /**
     * 연장 가능 여부 확인
     * @return 연장 가능하면 true, 불가능하면 false
     */
    public boolean canRenew() {
        return renewalCount < MAX_RENEWALS && isActive() && !isOverdue();
    }

    public static int getMaxRenewals() {
        return MAX_RENEWALS;
    }
    
    /**
     * 연체 여부 확인
     * @return 연체 상태면 true
     */
    public boolean isOverdue() {
        Date compareDate = (returnDate != null) ? returnDate : new Date();
        return compareDate.after(dueDate);
    }

    /**
     * 연체 일수 계산
     * @return 연체 일수 (연체가 아닌 경우 0)
     */
    public long getOverdueDays() {
        Date compareDate = (returnDate != null) ? returnDate : new Date();
        if (compareDate.after(dueDate)) {
            long diff = compareDate.getTime() - dueDate.getTime();
            return diff / (1000 * 60 * 60 * 24);
        }
        return 0;
    }
}