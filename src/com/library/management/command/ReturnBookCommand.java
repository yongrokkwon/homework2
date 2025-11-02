package com.library.management.command;

import com.library.management.model.Book;
import com.library.management.model.Member;
import com.library.management.service.Library;
import com.library.management.transaction.Loan;
import java.util.ArrayList;
import java.util.Scanner;
import java.text.SimpleDateFormat;

/**
 * 도서 반납 명령
 */
public class ReturnBookCommand extends AbstractCommand {

    public ReturnBookCommand(Library library, Scanner scanner) {
        super(library, scanner, "도서 반납");
    }

    @Override
    public void execute() {
        System.out.println("\n=== 도서 반납 ===");

        System.out.print("회원 ID 입력: ");
        String memberId = scanner.nextLine();
        Member member = library.findMemberById(memberId);

        if (member == null) {
            System.out.println("⚠ 등록되지 않은 회원입니다.");
            return;
        }

        ArrayList<Loan> memberLoans = library.getMemberCurrentLoans(member);
        if (memberLoans.isEmpty()) {
            System.out.println("⚠ 대출한 도서가 없습니다.");
            return;
        }

        System.out.println("\n" + member.getName() + "님의 대출 도서:");
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd");
        for (int i = 0; i < memberLoans.size(); i++) {
            Loan loan = memberLoans.get(i);
            String statusStr = loan.isOverdue() ? " [연체중!]" : "";
            String renewStr = " (연장: " + loan.getRenewalCount() + "/" + Loan.getMaxRenewals() + ")";
            System.out.println((i + 1) + ". " + loan.getBook().getTitle() +
                    " - 반납예정: " + sdf.format(loan.getDueDate()) + renewStr + statusStr);
        }

        int bookChoice = getIntInput("\n반납할 도서 선택 (번호): ");
        if (bookChoice < 1 || bookChoice > memberLoans.size()) {
            System.out.println("⚠ 잘못된 선택입니다.");
            return;
        }
        Book selectedBook = memberLoans.get(bookChoice - 1).getBook();

        try {
            library.returnBook(selectedBook, member);
        } catch (Exception e) {
            System.out.println("⚠ 반납 실패: " + e.getMessage());
        }
    }
}