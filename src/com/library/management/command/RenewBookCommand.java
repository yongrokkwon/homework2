package com.library.management.command;

import com.library.management.model.Member;
import com.library.management.service.Library;
import com.library.management.transaction.Loan;
import java.util.ArrayList;
import java.util.Scanner;
import java.text.SimpleDateFormat;

/**
 * 도서 연장 명령
 */
public class RenewBookCommand extends AbstractCommand {

    public RenewBookCommand(Library library, Scanner scanner) {
        super(library, scanner, "도서 연장");
    }

    @Override
    public void execute() {
        System.out.println("\n=== 도서 연장 ===");
        System.out.println("※ 7일씩 연장되며, 최대 2회까지 가능합니다.");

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
        ArrayList<Loan> renewableLoans = new ArrayList<>();
        int index = 1;

        for (Loan loan : memberLoans) {
            String statusStr = "";
            if (!loan.canRenew()) {
                if (loan.isOverdue()) {
                    statusStr = " [연체중 - 연장불가]";
                } else if (loan.getRenewalCount() >= Loan.getMaxRenewals()) {
                    statusStr = " [연장횟수 초과]";
                }
            } else {
                statusStr = " [연장가능]";
                renewableLoans.add(loan);
            }

            System.out.println(index + ". " + loan.getBook().getTitle() +
                    " - 반납예정: " + sdf.format(loan.getDueDate()) +
                    " (연장: " + loan.getRenewalCount() + "/" + Loan.getMaxRenewals() + ")" +
                    statusStr);
            index++;
        }

        if (renewableLoans.isEmpty()) {
            System.out.println("\n⚠ 연장 가능한 도서가 없습니다.");
            return;
        }

        int bookChoice = getIntInput("\n연장할 도서 선택 (번호): ");
        if (bookChoice < 1 || bookChoice > memberLoans.size()) {
            System.out.println("⚠ 잘못된 선택입니다.");
            return;
        }

        Loan selectedLoan = memberLoans.get(bookChoice - 1);

        try {
            library.renewBook(selectedLoan.getBook(), member);
        } catch (Exception e) {
            System.out.println("⚠ 연장 실패: " + e.getMessage());
        }
    }
}