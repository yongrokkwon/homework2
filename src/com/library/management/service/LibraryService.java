package com.library.management.service;

import java.util.ArrayList;

import java.text.SimpleDateFormat;

import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.transaction.Loan;
import com.library.management.transaction.Renewal;
import com.library.management.transaction.Transaction;

// 도서관 시스템 운영 클래스
public class LibraryService implements LibraryOperations {
    private ArrayList<Book> books;
    private ArrayList<Member> members;
    private ArrayList<Transaction> transactions;
    private int isbnCounter = 1000;
    
    public LibraryService() {
        this.books = new ArrayList<>();
        this.members = new ArrayList<>();
        this.transactions = new ArrayList<>();
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        // 샘플 도서 추가
        addBook(new Book("자바의 정석", "남궁성", "ISBN001"));
        addBook(new Book("클린 코드", "로버트 마틴", "ISBN002"));
        addBook(new Book("디자인 패턴", "GoF", "ISBN003"));
        addBook(new Book("리팩토링", "마틴 파울러", "ISBN004"));
        addBook(new Book("이펙티브 자바", "조슈아 블로크", "ISBN005"));
        
        // 샘플 회원 추가
        addMember(new Member("M001", "김철수"));
        addMember(new Member("M002", "이영희"));
        addMember(new Member("M003", "박민수"));
    }
    
    public String generateISBN() {
        return "ISBN" + String.format("%04d", isbnCounter++);
    }
    
    public void addBook(Book book) {
        books.add(book);
    }
    
    public void addMember(Member member) {
        if (findMemberById(member.getMemberId()) == null) {
            members.add(member);
        }
    }
    
    public Book findBookByIsbn(String isbn) {
        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                return book;
            }
        }
        return null;
    }
    
    public Member findMemberById(String memberId) {
        for (Member member : members) {
            if (member.getMemberId().equals(memberId)) {
                return member;
            }
        }
        return null;
    }
    
    // 활성 대출 찾기
    public Loan findActiveLoan(Book book, Member member) {
        for (Transaction transaction : transactions) {
            if (transaction instanceof Loan && transaction.isActive()) {
                Loan loan = (Loan) transaction;
                if (loan.getBook() == book && loan.getMember() == member) {
                    return loan;
                }
            }
        }
        return null;
    }
    
    // 도서 대출
    @Override
    public void borrowBook(Book book, Member member) throws Exception {
        if (!books.contains(book)) {
            throw new Exception("도서관에 없는 책입니다.");
        }
        if (!members.contains(member)) {
            throw new Exception("등록되지 않은 회원입니다.");
        }
        
        // Loan 트랜잭션 생성 및 처리
        Loan loan = new Loan(book, member);
        loan.process();  // 대출 처리
        transactions.add(loan);  // 거래 기록
        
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
        Loan loan = findActiveLoan(book, member);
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
    
    // 도서 연장
    @Override
    public void renewBook(Book book, Member member) throws Exception {
        Loan loan = findActiveLoan(book, member);
        if (loan == null) {
            throw new Exception("해당 회원이 빌린 책이 아닙니다.");
        }
        
        Renewal renewal = new Renewal(loan);
        renewal.process(); 
        transactions.add(renewal); 
        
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
    
    // 회원의 현재 대출 목록
    public ArrayList<Loan> getMemberCurrentLoans(Member member) {
        ArrayList<Loan> memberLoans = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (transaction instanceof Loan && transaction.isActive() && transaction.getMember() == member) {
                memberLoans.add((Loan) transaction);
            }
        }
        return memberLoans;
    }
    
    // 전체 거래 내역
    public ArrayList<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions);
    }
    
    // 특정 거래 타입만 조회
    public ArrayList<Transaction> getTransactionsByType(String type) {
        ArrayList<Transaction> filtered = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (transaction.getTransactionType().equals(type)) {
                filtered.add(transaction);
            }
        }
        return filtered;
    }
    
    public ArrayList<Book> getAllBooks() {
        return new ArrayList<>(books);
    }
    
    public ArrayList<Book> getAvailableBooks() {
        ArrayList<Book> available = new ArrayList<>();
        for (Book book : books) {
            if (book.isAvailable()) {
                available.add(book);
            }
        }
        return available;
    }
    
    public ArrayList<Member> getAllMembers() {
        return new ArrayList<>(members);
    }
    
    // 현재 활성 대출 목록
    public ArrayList<Loan> getCurrentLoans() {
        ArrayList<Loan> current = new ArrayList<>();
        for (Transaction transaction : transactions) {
            if (transaction instanceof Loan && transaction.isActive()) {
                current.add((Loan) transaction);
            }
        }
        return current;
    }
}