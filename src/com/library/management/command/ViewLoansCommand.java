package com.library.management.command;

import com.library.management.service.Library;
import com.library.management.transaction.Loan;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * 현재 대출 현황 조회 명령
 */
public class ViewLoansCommand extends AbstractCommand {

    public ViewLoansCommand(Library library, Scanner scanner) {
        super(library, scanner, "현재 대출현황");
    }

    @Override
    public void execute() {
        System.out.println("\n=== 현재 대출 현황 ===");
        ArrayList<Loan> currentLoans = library.getCurrentLoans();
        if (currentLoans.isEmpty()) {
            System.out.println("대출 중인 도서가 없습니다.");
        } else {
            for (Loan loan : currentLoans) {
                System.out.println("• " + loan.getDetails());
            }
            System.out.println("총 " + currentLoans.size() + "권 대출 중");
        }
    }
}