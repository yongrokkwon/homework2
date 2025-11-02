package com.library.management.transaction;

import java.util.Date;
import java.util.Calendar;
import java.text.SimpleDateFormat;

/**
 * 도서 연장 트랜잭션 클래스
 * 기존 대출을 연장하는 기능을 담당
 */
public class Renewal extends Transaction {
    private Loan originalLoan;
    private Date newDueDate;
    private static final int RENEWAL_PERIOD_DAYS = 7;

    public Renewal(Loan loan) throws Exception {
        super(loan.getBook(), loan.getMember());
        this.originalLoan = loan;

        if (!loan.canRenew()) {
            if (loan.getRenewalCount() >= Loan.getMaxRenewals()) {
                throw new Exception("최대 연장 횟수(" + Loan.getMaxRenewals() + "회)를 초과했습니다.");
            }
            if (loan.isOverdue()) {
                throw new Exception("연체된 도서는 연장할 수 없습니다.");
            }
            throw new Exception("연장할 수 없는 도서입니다.");
        }

        // 새로운 반납예정일 계산 (기존 반납예정일로부터 7일 연장)
        Calendar cal = Calendar.getInstance();
        cal.setTime(loan.getDueDate());
        cal.add(Calendar.DAY_OF_MONTH, RENEWAL_PERIOD_DAYS);
        this.newDueDate = cal.getTime();
    }
    
    @Override
    public void process() throws Exception {
        originalLoan.setDueDate(newDueDate);
        originalLoan.incrementRenewalCount();
        this.status = "COMPLETED";
    }

    @Override
    public void complete() throws Exception {
        this.status = "COMPLETED";
    }

    @Override
    public void cancel() throws Exception {
        throw new Exception("연장 거래는 취소할 수 없습니다.");
    }
    
    @Override
    public String getTransactionType() {
        return "RENEWAL";
    }
    
    @Override
    public String getDetails() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return String.format("연장 - 도서: %s | 회원: %s | 연장일: %s | 새 반납예정일: %s",
                           book.getTitle(), member.getName(),
                           sdf.format(transactionDate), sdf.format(newDueDate));
    }

    public Date getNewDueDate() {
        return newDueDate;
    }
}