package com.library.management.command;

import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.service.Library;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * 도서 대출 명령
 */
public class BorrowBookCommand extends AbstractCommand {

    public BorrowBookCommand(Library library, Scanner scanner) {
        super(library, scanner, "도서 대출");
    }

    @Override
    public void execute() {
        System.out.println("\n=== 도서 대출 ===");
        System.out.println("※ 대출 기간은 7일이며, 최대 2회 연장 가능합니다.");

        ArrayList<Book> availableBooks = library.getAvailableBooks();
        if (availableBooks.isEmpty()) {
            System.out.println("⚠ 대출 가능한 도서가 없습니다.");
            return;
        }

        System.out.println("\n대출 가능한 도서:");
        for (int i = 0; i < availableBooks.size(); i++) {
            System.out.println((i + 1) + ". " + availableBooks.get(i));
        }

        int bookChoice = getIntInput("\n도서 선택 (번호): ");
        if (bookChoice < 1 || bookChoice > availableBooks.size()) {
            System.out.println("⚠ 잘못된 선택입니다.");
            return;
        }
        Book selectedBook = availableBooks.get(bookChoice - 1);

        System.out.print("회원 ID 입력: ");
        String memberId = scanner.nextLine();
        Member member = library.findMemberById(memberId);

        if (member == null) {
            System.out.println("⚠ 등록되지 않은 회원입니다.");
            return;
        }

        try {
            library.borrowBook(selectedBook, member);
            System.out.println("현재 대출 권수: " + member.getBorrowedCount() + "/3");
        } catch (Exception e) {
            System.out.println("⚠ 대출 실패: " + e.getMessage());
        }
    }
}