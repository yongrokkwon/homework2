package com.library.management.command;

import com.library.management.model.Member;
import com.library.management.service.Library;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * 회원 목록 조회 명령
 */
public class ViewMembersCommand extends AbstractCommand {

    public ViewMembersCommand(Library library, Scanner scanner) {
        super(library, scanner, "회원 목록");
    }

    @Override
    public void execute() {
        System.out.println("\n=== 전체 회원 목록 ===");
        ArrayList<Member> members = library.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("등록된 회원이 없습니다.");
        } else {
            for (int i = 0; i < members.size(); i++) {
                System.out.println((i + 1) + ". " + members.get(i));
            }
            System.out.println("총 " + members.size() + "명");
        }
    }
}