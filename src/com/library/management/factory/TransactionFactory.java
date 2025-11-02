package com.library.management.factory;

import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.transaction.Transaction;
import com.library.management.transaction.Loan;
import com.library.management.transaction.Renewal;

/**
 * Transaction 객체 생성을 담당하는 Factory 클래스
 * Factory 패턴을 통해 객체 생성 로직을 캡슐화하고 중앙집중화
 */
public class TransactionFactory {

    /**
     * Transaction 타입 열거형
     */
    public enum TransactionType {
        LOAN,
        RENEWAL
    }

    /**
     * Transaction 타입에 따른 객체 생성
     * @param type 생성할 Transaction 타입
     * @param book 도서
     * @param member 회원
     * @return 생성된 Transaction 객체
     * @throws Exception 생성 실패 시
     */
    public static Transaction createTransaction(TransactionType type, Book book, Member member) throws Exception {
        switch (type) {
            case LOAN:
                return createLoan(book, member);
            case RENEWAL:
                throw new IllegalArgumentException("Renewal은 기존 Loan이 필요합니다. createRenewal() 메서드를 사용하세요.");
            default:
                throw new IllegalArgumentException("지원하지 않는 Transaction 타입: " + type);
        }
    }

    /**
     * Loan(대출) 객체 생성
     * @param book 대출할 도서
     * @param member 대출하는 회원
     * @return 생성된 Loan 객체
     * @throws Exception 생성 실패 시
     */
    public static Loan createLoan(Book book, Member member) throws Exception {
        if (book == null) {
            throw new IllegalArgumentException("도서 정보가 없습니다.");
        }
        if (member == null) {
            throw new IllegalArgumentException("회원 정보가 없습니다.");
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("이미 대출된 도서입니다.");
        }
        if (member.getBorrowedCount() >= 3) { // MAX_BORROW_LIMIT
            throw new IllegalStateException("대출 한도를 초과했습니다. (최대 3권)");
        }

        return new Loan(book, member);
    }

    /**
     * Renewal(연장) 객체 생성
     * @param loan 연장할 대출
     * @return 생성된 Renewal 객체
     * @throws Exception 생성 실패 시
     */
    public static Renewal createRenewal(Loan loan) throws Exception {
        if (loan == null) {
            throw new IllegalArgumentException("대출 정보가 없습니다.");
        }
        if (!loan.isActive()) {
            throw new IllegalStateException("활성 대출이 아닙니다.");
        }
        if (!loan.canRenew()) {
            if (loan.getRenewalCount() >= Loan.getMaxRenewals()) {
                throw new IllegalStateException("최대 연장 횟수를 초과했습니다. (최대 " + Loan.getMaxRenewals() + "회)");
            }
            if (loan.isOverdue()) {
                throw new IllegalStateException("연체된 도서는 연장할 수 없습니다.");
            }
            throw new IllegalStateException("연장할 수 없는 상태입니다.");
        }

        return new Renewal(loan);
    }

    /**
     * Transaction 타입 문자열로 객체 생성
     * @param typeString Transaction 타입 문자열 ("LOAN" 또는 "RENEWAL")
     * @param book 도서
     * @param member 회원
     * @return 생성된 Transaction 객체
     * @throws Exception 생성 실패 시
     */
    public static Transaction createTransactionByString(String typeString, Book book, Member member) throws Exception {
        try {
            TransactionType type = TransactionType.valueOf(typeString.toUpperCase());
            return createTransaction(type, book, member);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("지원하지 않는 Transaction 타입: " + typeString);
        }
    }

    /**
     * 팩토리 메서드 패턴 - Transaction 생성을 위한 추상 클래스
     * 서브클래스에서 구현하여 특정 비즈니스 로직을 추가할 수 있음
     */
    public static abstract class AbstractTransactionFactory {
        /**
         * Loan 생성 전 추가 검증
         * @param book 도서
         * @param member 회원
         * @return 검증 통과 여부
         */
        protected abstract boolean validateLoan(Book book, Member member);

        /**
         * Renewal 생성 전 추가 검증
         * @param loan 기존 대출
         * @return 검증 통과 여부
         */
        protected abstract boolean validateRenewal(Loan loan);

        /**
         * 검증을 포함한 Loan 생성
         * @param book 도서
         * @param member 회원
         * @return 생성된 Loan
         * @throws Exception 생성 실패 시
         */
        public Loan createValidatedLoan(Book book, Member member) throws Exception {
            if (!validateLoan(book, member)) {
                throw new IllegalStateException("대출 검증 실패");
            }
            return TransactionFactory.createLoan(book, member);
        }

        /**
         * 검증을 포함한 Renewal 생성
         * @param loan 기존 대출
         * @return 생성된 Renewal
         * @throws Exception 생성 실패 시
         */
        public Renewal createValidatedRenewal(Loan loan) throws Exception {
            if (!validateRenewal(loan)) {
                throw new IllegalStateException("연장 검증 실패");
            }
            return TransactionFactory.createRenewal(loan);
        }
    }
}