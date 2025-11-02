package com.library.management.cli;

import com.library.management.command.*;
import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.service.Library;
import com.library.management.transaction.Transaction;
import com.library.management.transaction.Loan;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.ArrayList;
import java.text.SimpleDateFormat;

/**
 * 도서 대출 시스템 Command Line Interface
 * Command 패턴을 사용하여 메뉴 처리를 개선
 */
public class LibrarySystemCLI {
    private Scanner scanner;
    private Library library;
    private Map<Integer, Command> mainMenuCommands;
    private Map<Integer, Command> bookMenuCommands;
    private Map<Integer, Command> memberMenuCommands;
    private Map<Integer, Command> viewMenuCommands;

    public LibrarySystemCLI() {
        this.scanner = new Scanner(System.in);
        this.library = new Library();
        initializeCommands();
    }

    /**
     * Command 객체들 초기화
     */
    private void initializeCommands() {
        // 메인 메뉴 Command
        mainMenuCommands = new HashMap<>();
        mainMenuCommands.put(3, new BorrowBookCommand(library, scanner));
        mainMenuCommands.put(4, new ReturnBookCommand(library, scanner));
        mainMenuCommands.put(5, new RenewBookCommand(library, scanner));

        // 도서 관리 메뉴 Command
        bookMenuCommands = new HashMap<>();
        bookMenuCommands.put(1, new AddBookCommand(library, scanner));
        bookMenuCommands.put(2, new ViewBooksCommand(library, scanner));

        // 회원 관리 메뉴 Command
        memberMenuCommands = new HashMap<>();
        memberMenuCommands.put(1, new AddMemberCommand(library, scanner));
        memberMenuCommands.put(2, new ViewMembersCommand(library, scanner));

        // 조회 메뉴 Command
        viewMenuCommands = new HashMap<>();
        viewMenuCommands.put(1, new Command() {
            @Override
            public void execute() {
                viewAvailableBooks();
            }
            @Override
            public String getDescription() {
                return "대출가능 도서";
            }
        });
        viewMenuCommands.put(2, new ViewLoansCommand(library, scanner));
        viewMenuCommands.put(3, new Command() {
            @Override
            public void execute() {
                viewMemberLoans();
            }
            @Override
            public String getDescription() {
                return "회원별 대출";
            }
        });
        viewMenuCommands.put(4, new Command() {
            @Override
            public void execute() {
                viewAllTransactions();
            }
            @Override
            public String getDescription() {
                return "전체 거래내역";
            }
        });
        viewMenuCommands.put(5, new Command() {
            @Override
            public void execute() {
                viewRenewableBooks();
            }
            @Override
            public String getDescription() {
                return "연장 가능도서";
            }
        });
        viewMenuCommands.put(6, new Command() {
            @Override
            public void execute() {
                viewOverdueBooks();
            }
            @Override
            public String getDescription() {
                return "연체 도서";
            }
        });
    }

    /**
     * 메인 실행 메서드
     */
    public void run() {
        printWelcome();

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = getIntInput("선택: ");

            if (choice == 0) {
                running = false;
                System.out.println("\n프로그램을 종료합니다. 이용해 주셔서 감사합니다!");
            } else if (choice == 1) {
                bookManagementMenu();
            } else if (choice == 2) {
                memberManagementMenu();
            } else if (choice == 6) {
                viewMenu();
            } else if (mainMenuCommands.containsKey(choice)) {
                mainMenuCommands.get(choice).execute();
            } else {
                System.out.println("\n잘못된 선택입니다. 다시 시도해주세요.");
            }
        }
        scanner.close();
    }

    private void printWelcome() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║           도서 대출 관리 시스템            ║");
        System.out.println("║     (대출: 7일, 연장: 7일, 최대 2회)       ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println("\n┌──── 메인 메뉴 ────┐");
        System.out.println("│ 1. 도서 관리      │");
        System.out.println("│ 2. 회원 관리      │");
        System.out.println("│ 3. 도서 대출      │");
        System.out.println("│ 4. 도서 반납      │");
        System.out.println("│ 5. 도서 연장      │");
        System.out.println("│ 6. 조회 메뉴      │");
        System.out.println("│ 0. 종료           │");
        System.out.println("└───────────────────┘");
    }

    /**
     * 도서 관리 메뉴 - Command 패턴 적용
     */
    private void bookManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌──── 도서 관리 ────┐");
            System.out.println("│ 1. 도서 추가      │");
            System.out.println("│ 2. 도서 목록      │");
            System.out.println("│ 0. 뒤로 가기      │");
            System.out.println("└───────────────────┘");

            int choice = getIntInput("선택: ");
            if (choice == 0) {
                back = true;
            } else if (bookMenuCommands.containsKey(choice)) {
                bookMenuCommands.get(choice).execute();
            } else {
                System.out.println("잘못된 선택입니다.");
            }
        }
    }

    /**
     * 회원 관리 메뉴 - Command 패턴 적용
     */
    private void memberManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌──── 회원 관리 ────┐");
            System.out.println("│ 1. 회원 등록      │");
            System.out.println("│ 2. 회원 목록      │");
            System.out.println("│ 0. 뒤로 가기      │");
            System.out.println("└───────────────────┘");

            int choice = getIntInput("선택: ");
            if (choice == 0) {
                back = true;
            } else if (memberMenuCommands.containsKey(choice)) {
                memberMenuCommands.get(choice).execute();
            } else {
                System.out.println("잘못된 선택입니다.");
            }
        }
    }

    /**
     * 조회 메뉴 - Command 패턴 적용
     */
    private void viewMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n┌──── 조회 메뉴 ────┐");
            System.out.println("│ 1. 대출가능 도서  │");
            System.out.println("│ 2. 현재 대출현황  │");
            System.out.println("│ 3. 회원별 대출    │");
            System.out.println("│ 4. 전체 거래내역  │");
            System.out.println("│ 5. 연장 가능도서  │");
            System.out.println("│ 6. 연체 도서      │");
            System.out.println("│ 0. 뒤로 가기      │");
            System.out.println("└───────────────────┘");

            int choice = getIntInput("선택: ");
            if (choice == 0) {
                back = true;
            } else if (viewMenuCommands.containsKey(choice)) {
                viewMenuCommands.get(choice).execute();
            } else {
                System.out.println("잘못된 선택입니다.");
            }
        }
    }

    // 조회 관련 메서드들 (익명 Command로 처리된 부분들)
    private void viewAvailableBooks() {
        System.out.println("\n=== 대출 가능한 도서 ===");
        ArrayList<Book> available = library.getAvailableBooks();
        if (available.isEmpty()) {
            System.out.println("대출 가능한 도서가 없습니다.");
        } else {
            for (int i = 0; i < available.size(); i++) {
                System.out.println((i + 1) + ". " + available.get(i));
            }
            System.out.println("총 " + available.size() + "권 대출 가능");
        }
    }

    private void viewMemberLoans() {
        System.out.println("\n=== 회원별 대출 현황 ===");
        System.out.print("회원 ID 입력: ");
        String memberId = scanner.nextLine();
        Member member = library.findMemberById(memberId);

        if (member == null) {
            System.out.println("⚠ 등록되지 않은 회원입니다.");
            return;
        }

        System.out.println("\n" + member.getName() + "님의 대출 현황");
        System.out.println("─────────────────────");

        ArrayList<Loan> memberLoans = library.getMemberCurrentLoans(member);
        if (memberLoans.isEmpty()) {
            System.out.println("대출한 도서가 없습니다.");
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            for (Loan loan : memberLoans) {
                System.out.println("• " + loan.getBook().getTitle() + " - " + loan.getBook().getAuthor());
                System.out.println("  대출일: " + sdf.format(loan.getTransactionDate()));
                System.out.println("  반납예정: " + sdf.format(loan.getDueDate()));
                System.out.println("  연장횟수: " + loan.getRenewalCount() + "/" + Loan.getMaxRenewals());
                if (loan.isOverdue()) {
                    System.out.println("  ⚠ 연체 " + loan.getOverdueDays() + "일");
                }
            }
            System.out.println("─────────────────────");
            System.out.println("총 " + memberLoans.size() + "/3권 대출 중");
        }
    }

    private void viewAllTransactions() {
        System.out.println("\n=== 전체 거래 내역 ===");
        ArrayList<Transaction> allTransactions = library.getAllTransactions();
        if (allTransactions.isEmpty()) {
            System.out.println("거래 내역이 없습니다.");
        } else {
            for (Transaction transaction : allTransactions) {
                System.out.println("[" + transaction.getTransactionType() + "] " + transaction.getDetails());
            }
            System.out.println("총 " + allTransactions.size() + "건의 거래");
        }
    }

    private void viewRenewableBooks() {
        System.out.println("\n=== 연장 가능한 도서 ===");
        ArrayList<Loan> currentLoans = library.getCurrentLoans();
        int renewableCount = 0;

        for (Loan loan : currentLoans) {
            if (loan.canRenew()) {
                System.out.println("• " + loan.getBook().getTitle());
                System.out.println("  회원: " + loan.getMember().getName());
                System.out.println("  연장횟수: " + loan.getRenewalCount() + "/" + Loan.getMaxRenewals());
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                System.out.println("  현재 반납예정일: " + sdf.format(loan.getDueDate()));
                System.out.println("  ─────────────");
                renewableCount++;
            }
        }

        if (renewableCount == 0) {
            System.out.println("연장 가능한 도서가 없습니다.");
        } else {
            System.out.println("총 " + renewableCount + "권 연장 가능");
        }
    }

    private void viewOverdueBooks() {
        System.out.println("\n=== 연체 도서 현황 ===");
        ArrayList<Loan> currentLoans = library.getCurrentLoans();
        int overdueCount = 0;

        for (Loan loan : currentLoans) {
            if (loan.isOverdue()) {
                System.out.println("• " + loan.getBook().getTitle());
                System.out.println("  회원: " + loan.getMember().getName());
                System.out.println("  연체일: " + loan.getOverdueDays() + "일");
                System.out.println("  ─────────────");
                overdueCount++;
            }
        }

        if (overdueCount == 0) {
            System.out.println("연체된 도서가 없습니다.");
        } else {
            System.out.println("총 " + overdueCount + "권 연체 중");
        }
    }

    private int getIntInput(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}