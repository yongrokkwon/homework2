package com.library.management.repository;

import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.transaction.Transaction;
import com.library.management.transaction.Loan;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Transaction 엔티티의 데이터 접근을 담당하는 Repository 클래스
 * Repository 패턴을 통해 거래 데이터 관리 로직을 캡슐화
 */
public class TransactionRepository {
    private List<Transaction> transactions;

    public TransactionRepository() {
        this.transactions = new ArrayList<>();
    }

    /**
     * 거래 저장
     * @param transaction 저장할 거래
     * @return 저장된 거래
     */
    public Transaction save(Transaction transaction) {
        transactions.add(transaction);
        return transaction;
    }

    /**
     * 거래 ID로 거래 검색
     * @param transactionId 검색할 거래 ID
     * @return 거래 Optional
     */
    public Optional<Transaction> findById(String transactionId) {
        return transactions.stream()
                .filter(t -> t.getTransactionId().equals(transactionId))
                .findFirst();
    }

    /**
     * 모든 거래 조회
     * @return 전체 거래 목록
     */
    public List<Transaction> findAll() {
        return new ArrayList<>(transactions);
    }

    /**
     * 활성 거래만 조회
     * @return 활성 거래 목록
     */
    public List<Transaction> findActiveTransactions() {
        return transactions.stream()
                .filter(Transaction::isActive)
                .collect(Collectors.toList());
    }

    /**
     * 특정 회원의 모든 거래 조회
     * @param member 회원
     * @return 해당 회원의 거래 목록
     */
    public List<Transaction> findByMember(Member member) {
        return transactions.stream()
                .filter(t -> t.getMember().equals(member))
                .collect(Collectors.toList());
    }

    /**
     * 특정 도서의 모든 거래 조회
     * @param book 도서
     * @return 해당 도서의 거래 목록
     */
    public List<Transaction> findByBook(Book book) {
        return transactions.stream()
                .filter(t -> t.getBook().equals(book))
                .collect(Collectors.toList());
    }

    /**
     * 거래 타입별 조회
     * @param type 거래 타입 (LOAN, RENEWAL)
     * @return 해당 타입의 거래 목록
     */
    public List<Transaction> findByType(String type) {
        return transactions.stream()
                .filter(t -> t.getTransactionType().equals(type))
                .collect(Collectors.toList());
    }

    /**
     * 활성 대출 거래만 조회
     * @return 활성 대출 목록
     */
    public List<Loan> findActiveLoans() {
        List<Loan> activeLoans = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (transaction instanceof Loan && transaction.isActive()) {
                activeLoans.add((Loan) transaction);
            }
        }
        return activeLoans;
    }

    /**
     * 특정 도서와 회원의 활성 대출 찾기
     * @param book 도서
     * @param member 회원
     * @return 활성 대출 Optional
     */
    public Optional<Loan> findActiveLoan(Book book, Member member) {
        return transactions.stream()
                .filter(t -> t instanceof Loan && t.isActive())
                .map(t -> (Loan) t)
                .filter(loan -> loan.getBook().equals(book) && loan.getMember().equals(member))
                .findFirst();
    }

    /**
     * 특정 회원의 현재 대출 목록
     * @param member 회원
     * @return 해당 회원의 현재 대출 목록
     */
    public List<Loan> findCurrentLoansByMember(Member member) {
        return transactions.stream()
                .filter(t -> t instanceof Loan && t.isActive() && t.getMember().equals(member))
                .map(t -> (Loan) t)
                .collect(Collectors.toList());
    }

    /**
     * 연체된 대출 목록 조회
     * @return 연체 대출 목록
     */
    public List<Loan> findOverdueLoans() {
        return findActiveLoans().stream()
                .filter(Loan::isOverdue)
                .collect(Collectors.toList());
    }

    /**
     * 연장 가능한 대출 목록 조회
     * @return 연장 가능 대출 목록
     */
    public List<Loan> findRenewableLoans() {
        return findActiveLoans().stream()
                .filter(Loan::canRenew)
                .collect(Collectors.toList());
    }

    /**
     * 거래 삭제
     * @param transaction 삭제할 거래
     * @return 삭제 성공 여부
     */
    public boolean delete(Transaction transaction) {
        return transactions.remove(transaction);
    }

    /**
     * 전체 거래 수
     * @return 거래 수
     */
    public int count() {
        return transactions.size();
    }

    /**
     * 활성 거래 수
     * @return 활성 거래 수
     */
    public int countActive() {
        return (int) transactions.stream()
                .filter(Transaction::isActive)
                .count();
    }

    /**
     * 특정 타입의 거래 수
     * @param type 거래 타입
     * @return 해당 타입 거래 수
     */
    public int countByType(String type) {
        return (int) transactions.stream()
                .filter(t -> t.getTransactionType().equals(type))
                .count();
    }
}