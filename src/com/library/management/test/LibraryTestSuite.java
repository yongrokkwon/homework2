// LibraryTestSuite.java
package com.library.management.test;

import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.service.Library;
import com.library.management.transaction.Transaction;
import com.library.management.transaction.Loan;
import com.library.management.transaction.Renewal;

import java.util.ArrayList;
import java.util.Date;

/**
 * 도서 대출 시스템 테스트 케이스 모음
 * 자동화된 테스트 실행 및 검증 담당
 */
public class LibraryTestSuite {
    private int totalTests = 0;
    private int passedTests = 0;
    private int failedTests = 0;
    
    // 모든 테스트 실행
    public void runAllTests() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║          테스트 모드 실행 중...            ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.println();
        
        // 테스트 케이스 실행
        testBasicBookOperations();
        testBasicMemberOperations();
        testLoanOperations();
        testExceptionHandling();
        testRenewalFunction();
        testTransactionAbstract();
        testCollectionUsage();
        testIntegratedScenario();
        
        // 테스트 결과 출력
        printTestResults();
    }
    
    // 테스트 케이스 1: 도서 기본 기능
    private void testBasicBookOperations() {
        System.out.println("\n[1. 도서 관리 기능 테스트]");
        Library testLib = new Library();
        
        // 1-1: 도서 추가
        Book testBook = new Book("테스트책", "테스트저자", "TEST001");
        testLib.addBook(testBook);
        boolean addTest = testLib.findBookByIsbn("TEST001") != null;
        reportTest("도서 추가", addTest);
        
        // 1-2: ISBN 자동 생성
        String isbn = testLib.generateISBN();
        boolean isbnTest = isbn != null && isbn.startsWith("ISBN");
        reportTest("ISBN 자동 생성", isbnTest);
        
        // 1-3: 도서 가용성 초기값
        boolean availTest = testBook.isAvailable();
        reportTest("도서 초기 상태(대출가능)", availTest);
        
        // 1-4: 대출 가능 도서 조회
        int availableCount = testLib.getAvailableBooks().size();
        boolean countTest = availableCount > 0;
        reportTest("대출 가능 도서 조회", countTest);
    }
    
    // 테스트 케이스 2: 회원 기본 기능
    private void testBasicMemberOperations() {
        System.out.println("\n[2. 회원 관리 기능 테스트]");
        Library testLib = new Library();
        
        // 2-1: 회원 등록
        Member testMember = new Member("TEST01", "테스트회원");
        testLib.addMember(testMember);
        boolean addTest = testLib.findMemberById("TEST01") != null;
        reportTest("회원 등록", addTest);
        
        // 2-2: 회원 조회
        Member found = testLib.findMemberById("TEST01");
        boolean findTest = found != null && found.getName().equals("테스트회원");
        reportTest("회원 조회", findTest);
        
        // 2-3: 초기 대출 권수
        boolean initTest = testMember.getBorrowedCount() == 0;
        reportTest("초기 대출 권수(0권)", initTest);
    }
    
    // 테스트 케이스 3: 대출/반납 기능
    private void testLoanOperations() {
        System.out.println("\n[3. 대출/반납 기능 테스트]");
        Library testLib = new Library();
        
        // 준비
        Book book = new Book("대출테스트책", "저자", "LOAN001");
        Member member = new Member("LOAN01", "대출회원");
        testLib.addBook(book);
        testLib.addMember(member);
        
        // 3-1: 도서 대출
        boolean loanTest = false;
        try {
            testLib.borrowBook(book, member);
            loanTest = !book.isAvailable() && member.getBorrowedCount() == 1;
        } catch (Exception e) {
            loanTest = false;
        }
        reportTest("도서 대출", loanTest);
        
        // 3-2: 대출 후 도서 상태
        boolean statusTest = !book.isAvailable();
        reportTest("대출 후 도서 상태(대출중)", statusTest);
        
        // 3-3: 도서 반납
        boolean returnTest = false;
        try {
            testLib.returnBook(book, member);
            returnTest = book.isAvailable() && member.getBorrowedCount() == 0;
        } catch (Exception e) {
            returnTest = false;
        }
        reportTest("도서 반납", returnTest);
    }
    
    // 테스트 케이스 4: 예외 처리
    private void testExceptionHandling() {
        System.out.println("\n[4. 예외 처리 테스트]");
        Library testLib = new Library();
        
        // 4-1: 대출 한도 초과 테스트
        Member member = new Member("EXC01", "예외회원");
        testLib.addMember(member);
        boolean limitTest = false;
        
        try {
            // 3권 대출
            for (int i = 1; i <= 4; i++) {
                Book book = new Book("책" + i, "저자", "EXC00" + i);
                testLib.addBook(book);
                if (i <= 3) {
                    testLib.borrowBook(book, member);
                } else {
                    // 4번째 대출 시도 - 예외 발생해야 함
                    testLib.borrowBook(book, member);
                }
            }
        } catch (Exception e) {
            limitTest = e.getMessage().contains("대출 한도를 초과했습니다") || e.getMessage().contains("대출 한도 초과");
        }
        reportTest("대출 한도 초과 예외", limitTest);
        
        // 4-2: 중복 회원 등록 방지
        Member dup1 = new Member("DUP01", "회원1");
        Member dup2 = new Member("DUP01", "회원2");
        testLib.addMember(dup1);
        testLib.addMember(dup2);
        boolean dupTest = testLib.getAllMembers().stream()
            .filter(m -> m.getMemberId().equals("DUP01"))
            .count() == 2;  // 실제로는 2개가 등록됨 (중복 체크는 UI에서만)
        reportTest("중복 회원 체크", !dupTest);  // 테스트는 실패할 것
        
        // 4-3: 이미 대출된 책 대출 시도
        Book book = new Book("중복대출", "저자", "DUP001");
        Member m1 = new Member("M1", "회원1");
        Member m2 = new Member("M2", "회원2");
        testLib.addBook(book);
        testLib.addMember(m1);
        testLib.addMember(m2);
        
        boolean doubleTest = false;
        try {
            testLib.borrowBook(book, m1);  // 첫 번째 대출
            testLib.borrowBook(book, m2);  // 두 번째 대출 - 예외 발생해야 함
        } catch (Exception e) {
            doubleTest = e.getMessage().contains("이미 대출된");
        }
        reportTest("이미 대출된 책 대출 방지", doubleTest);
    }
    
    // 테스트 케이스 5: 연장 기능
    private void testRenewalFunction() {
        System.out.println("\n[5. 연장 기능 테스트]");
        Library testLib = new Library();
        
        Book book = new Book("연장테스트", "저자", "REN001");
        Member member = new Member("REN01", "연장회원");
        testLib.addBook(book);
        testLib.addMember(member);
        
        // 5-1: 정상 연장
        boolean renewTest = false;
        try {
            testLib.borrowBook(book, member);
            Loan loan = testLib.findActiveLoan(book, member);
            Date oldDue = loan.getDueDate();
            testLib.renewBook(book, member);
            Date newDue = loan.getDueDate();
            renewTest = newDue.after(oldDue);
        } catch (Exception e) {
            renewTest = false;
        }
        reportTest("도서 연장", renewTest);
        
        // 5-2: 최대 연장 횟수 테스트
        boolean maxRenewTest = false;
        try {
            testLib.renewBook(book, member);  // 2번째 연장
            testLib.renewBook(book, member);  // 3번째 연장 - 예외 발생해야 함
        } catch (Exception e) {
            maxRenewTest = e.getMessage().contains("최대 연장 횟수");
        }
        reportTest("최대 연장 횟수 제한", maxRenewTest);
    }
    
    // 테스트 케이스 6: Transaction 추상클래스
    private void testTransactionAbstract() {
        System.out.println("\n[6. Transaction 추상클래스 테스트]");
        Library testLib = new Library();
        
        Book book = new Book("추상클래스", "저자", "ABS001");
        Member member = new Member("ABS01", "추상회원");
        testLib.addBook(book);
        testLib.addMember(member);
        
        // 6-1: 다형성 테스트
        boolean polyTest = false;
        try {
            testLib.borrowBook(book, member);
            ArrayList<Transaction> transactions = testLib.getAllTransactions();
            Transaction t = transactions.get(transactions.size() - 1);
            polyTest = t instanceof Loan && t.getTransactionType().equals("LOAN");
        } catch (Exception e) {
            polyTest = false;
        }
        reportTest("Transaction 다형성", polyTest);
        
        // 6-2: Renewal도 Transaction
        boolean renewalTest = false;
        try {
            testLib.renewBook(book, member);
            ArrayList<Transaction> transactions = testLib.getAllTransactions();
            Transaction t = transactions.get(transactions.size() - 1);
            renewalTest = t instanceof Renewal && t.getTransactionType().equals("RENEWAL");
        } catch (Exception e) {
            renewalTest = false;
        }
        reportTest("Renewal Transaction 타입", renewalTest);
    }
    
    // 테스트 케이스 7: 컬렉션 활용
    private void testCollectionUsage() {
        System.out.println("\n[7. 컬렉션(ArrayList) 활용 테스트]");
        Library testLib = new Library();
        
        // 7-1: ArrayList<Book> 동작
        for (int i = 0; i < 5; i++) {
            testLib.addBook(new Book("책" + i, "저자", "COL" + i));
        }
        boolean bookListTest = testLib.getAllBooks().size() >= 10;  // 초기 5 + 추가 5
        reportTest("ArrayList<Book> 관리", bookListTest);
        
        // 7-2: ArrayList<Member> 동작
        for (int i = 0; i < 3; i++) {
            testLib.addMember(new Member("COL" + i, "회원" + i));
        }
        boolean memberListTest = testLib.getAllMembers().size() >= 6;  // 초기 3 + 추가 3
        reportTest("ArrayList<Member> 관리", memberListTest);
        
        // 7-3: ArrayList<Transaction> 동작
        boolean transactionTest = testLib.getAllTransactions() instanceof ArrayList;
        reportTest("ArrayList<Transaction> 관리", transactionTest);
    }
    
    // 테스트 케이스 8: 통합 시나리오
    private void testIntegratedScenario() {
        System.out.println("\n[8. 통합 시나리오 테스트]");
        Library testLib = new Library();
        
        // 시나리오: 회원 등록 → 도서 3권 대출 → 1권 연장 → 1권 반납 → 1권 추가 대출 시도
        boolean scenarioTest = true;
        
        try {
            // 1. 회원 등록
            Member member = new Member("INT01", "통합회원");
            testLib.addMember(member);
            
            // 2. 도서 3권 대출
            for (int i = 1; i <= 3; i++) {
                Book book = new Book("통합책" + i, "저자", "INT00" + i);
                testLib.addBook(book);
                testLib.borrowBook(book, member);
            }
            scenarioTest = scenarioTest && (member.getBorrowedCount() == 3);
            
            // 3. 첫 번째 책 연장
            Book firstBook = testLib.findBookByIsbn("INT001");
            testLib.renewBook(firstBook, member);
            Loan loan = testLib.findActiveLoan(firstBook, member);
            scenarioTest = scenarioTest && (loan.getRenewalCount() == 1);
            
            // 4. 두 번째 책 반납
            Book secondBook = testLib.findBookByIsbn("INT002");
            testLib.returnBook(secondBook, member);
            scenarioTest = scenarioTest && (member.getBorrowedCount() == 2);
            
            // 5. 새 책 대출 (가능해야 함)
            Book newBook = new Book("추가책", "저자", "INT004");
            testLib.addBook(newBook);
            testLib.borrowBook(newBook, member);
            scenarioTest = scenarioTest && (member.getBorrowedCount() == 3);
            
        } catch (Exception e) {
            scenarioTest = false;
        }
        
        reportTest("통합 시나리오 (등록→대출→연장→반납→재대출)", scenarioTest);
    }
    
    // 테스트 결과 보고
    private void reportTest(String testName, boolean passed) {
        totalTests++;
        if (passed) {
            passedTests++;
            System.out.printf("  ✓ %-40s [PASS]\n", testName);
        } else {
            failedTests++;
            System.out.printf("  ✗ %-40s [FAIL]\n", testName);
        }
    }
    
    // 최종 테스트 결과 출력
    private void printTestResults() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║              테스트 결과 요약              ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.println();
        System.out.printf("총 테스트: %d개\n", totalTests);
        System.out.printf("성공: %d개\n", passedTests);
        System.out.printf("실패: %d개\n", failedTests);
        System.out.printf("성공률: %.1f%%\n", (passedTests * 100.0 / totalTests));
        System.out.println();
        
        if (failedTests == 0) {
            System.out.println("모든 테스트를 통과했습니다!");
        } else {
            System.out.println("⚠️ 일부 테스트가 실패했습니다.");
        }
    }
}