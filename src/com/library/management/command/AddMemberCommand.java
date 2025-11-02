package com.library.management.command;

import com.library.management.model.Member;
import com.library.management.service.Library;
import java.util.Scanner;

/**
 * 회원 등록 명령
 */
public class AddMemberCommand extends AbstractCommand {

    public AddMemberCommand(Library library, Scanner scanner) {
        super(library, scanner, "회원 등록");
    }

    @Override
    public void execute() {
        System.out.println("\n=== 새 회원 등록 ===");
        System.out.print("회원 ID: ");
        String memberId = scanner.nextLine();
        System.out.print("이름: ");
        String name = scanner.nextLine();

        if (library.findMemberById(memberId) != null) {
            System.out.println("⚠ 이미 등록된 회원 ID입니다.");
            return;
        }

        Member newMember = new Member(memberId, name);
        library.addMember(newMember);
        System.out.println("✓ 회원이 등록되었습니다: " + newMember.getName());
    }
}