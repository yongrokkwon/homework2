package com.library.management.service;

import java.util.ArrayList;
import java.util.List;

import java.text.SimpleDateFormat;

import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.transaction.Loan;
import com.library.management.transaction.Renewal;
import com.library.management.transaction.Transaction;
import com.library.management.repository.BookRepository;
import com.library.management.repository.MemberRepository;
import com.library.management.repository.TransactionRepository;
import com.library.management.factory.TransactionFactory;

// 도서관 시스템 운영 클래스 - Repository 패턴과 Factory 패턴 적용
public class Library implements LibraryOperations {
    // Repository 패턴 적용 - 데이터 접근 로직 분리
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final TransactionRepository transactionRepository;

    public Library() {
        // Repository 인스턴스 초기화
        this.bookRepository = new BookRepository();
        this.memberRepository = new MemberRepository();
        this.transactionRepository = new TransactionRepository();
    }

    // Repository를 통한 의존성 주입을 위한 생성자
    public Library(BookRepository bookRepository,
                  MemberRepository memberRepository,
                  TransactionRepository transactionRepository) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.transactionRepository = transactionRepository;
    }

    public String generateISBN() {
        return bookRepository.generateISBN();
    }

    public void addBook(Book book) {
        bookRepository.save(book);
    }

    public void addMember(Member member) {
        memberRepository.save(member);
    }

    public Book findBookByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn).orElse(null);
    }

    public Member findMemberById(String memberId) {
        return memberRepository.findById(memberId).orElse(null);
    }

    // Repository 패턴을 사용한 활성 대출 찾기
    public Loan findActiveLoan(Book book, Member member) {
        return transactionRepository.findActiveLoan(book, member).orElse(null);
    }
    
    // 도서 대출 - Factory 패턴 적용
    @Override
    public void borrowBook(Book book, Member member) throws Exception {
        // Repository를 통한 존재 확인
        if (!bookRepository.exists(book)) {
            throw new Exception("도서관에 없는 책입니다.");
        }
        if (!memberRepository.exists(member)) {
            throw new Exception("등록되지 않은 회원입니다.");
        }

        // Factory 패턴을 사용한 Loan 객체 생성
        Loan loan = TransactionFactory.createLoan(book, member);
        loan.process();  // 대출 처리
        transactionRepository.save(loan);  // Repository를 통한 거래 저장

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy년 MM월 dd일");
        System.out.println("\n✓ 대출 완료!");
        System.out.println("  도서: " + book.getTitle());
        System.out.println("  회원: " + member.getName());
        System.out.println("  반납예정일: " + sdf.format(loan.getDueDate()));
        System.out.println("  ※ 최대 " + Loan.getMaxRenewals() + "회까지 연장 가능합니다.");
    }
    
    // 도서 반납
    @Override
    public void returnBook(Book book, Member member) throws Exception {
        // Repository를 통한 활성 대출 조회
        Loan loan = transactionRepository.findActiveLoan(book, member).orElse(null);
        if (loan == null) {
            throw new Exception("해당 회원이 빌린 책이 아닙니다.");
        }

        loan.complete();  // 반납 처리

        System.out.println("\n✓ 반납 완료!");
        System.out.println("  도서: " + book.getTitle());
        System.out.println("  회원: " + member.getName());

        if (loan.isOverdue()) {
            System.out.println("  ⚠ 연체 " + loan.getOverdueDays() + "일");
        } else {
            System.out.println("  정상 반납되었습니다.");
        }
    }

    // 도서 연장 - Factory 패턴 적용
    @Override
    public void renewBook(Book book, Member member) throws Exception {
        // Repository를 통한 활성 대출 조회
        Loan loan = transactionRepository.findActiveLoan(book, member).orElse(null);
        if (loan == null) {
            throw new Exception("해당 회원이 빌린 책이 아닙니다.");
        }

        // Factory 패턴을 사용한 Renewal 객체 생성
        Renewal renewal = TransactionFactory.createRenewal(loan);
        renewal.process();  // 연장 처리
        transactionRepository.save(renewal);  // Repository를 통한 거래 저장

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy년 MM월 dd일");
        System.out.println("\n✓ 연장 완료!");
        System.out.println("  도서: " + book.getTitle());
        System.out.println("  회원: " + member.getName());
        System.out.println("  새 반납예정일: " + sdf.format(renewal.getNewDueDate()));
        System.out.println("  연장 횟수: " + loan.getRenewalCount() + "/" + Loan.getMaxRenewals());

        if (loan.getRenewalCount() >= Loan.getMaxRenewals()) {
            System.out.println("  ※ 더 이상 연장할 수 없습니다.");
        }
    }
    
    // Repository 패턴을 사용한 회원의 현재 대출 목록 조회
    public ArrayList<Loan> getMemberCurrentLoans(Member member) {
        return new ArrayList<>(transactionRepository.findCurrentLoansByMember(member));
    }

    // Repository 패턴을 사용한 전체 거래 내역 조회
    public ArrayList<Transaction> getAllTransactions() {
        return new ArrayList<>(transactionRepository.findAll());
    }

    // Repository 패턴을 사용한 특정 거래 타입 조회
    public ArrayList<Transaction> getTransactionsByType(String type) {
        return new ArrayList<>(transactionRepository.findByType(type));
    }

    // Repository 패턴을 사용한 전체 도서 조회
    public ArrayList<Book> getAllBooks() {
        return new ArrayList<>(bookRepository.findAll());
    }

    // Repository 패턴을 사용한 대출 가능 도서 조회
    public ArrayList<Book> getAvailableBooks() {
        return new ArrayList<>(bookRepository.findAvailableBooks());
    }

    // Repository 패턴을 사용한 전체 회원 조회
    public ArrayList<Member> getAllMembers() {
        return new ArrayList<>(memberRepository.findAll());
    }

    // Repository 패턴을 사용한 현재 활성 대출 목록 조회
    public ArrayList<Loan> getCurrentLoans() {
        return new ArrayList<>(transactionRepository.findActiveLoans());
    }

    // Repository 패턴을 통한 추가 기능 메서드들

    /**
     * 연체된 대출 목록 조회
     * @return 연체 대출 목록
     */
    public List<Loan> getOverdueLoans() {
        return transactionRepository.findOverdueLoans();
    }

    /**
     * 연장 가능한 대출 목록 조회
     * @return 연장 가능 대출 목록
     */
    public List<Loan> getRenewableLoans() {
        return transactionRepository.findRenewableLoans();
    }

    /**
     * 도서 존재 여부 확인
     * @param isbn ISBN
     * @return 존재 여부
     */
    public boolean bookExists(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }

    /**
     * 회원 존재 여부 확인
     * @param memberId 회원 ID
     * @return 존재 여부
     */
    public boolean memberExists(String memberId) {
        return memberRepository.existsById(memberId);
    }
}