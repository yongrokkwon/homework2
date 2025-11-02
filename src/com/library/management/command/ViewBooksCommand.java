package com.library.management.command;

import com.library.management.model.Book;
import com.library.management.service.Library;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * 도서 목록 조회 명령
 */
public class ViewBooksCommand extends AbstractCommand {

    public ViewBooksCommand(Library library, Scanner scanner) {
        super(library, scanner, "도서 목록");
    }

    @Override
    public void execute() {
        System.out.println("\n=== 전체 도서 목록 ===");
        ArrayList<Book> books = library.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("등록된 도서가 없습니다.");
        } else {
            for (int i = 0; i < books.size(); i++) {
                System.out.println((i + 1) + ". " + books.get(i));
            }
            System.out.println("총 " + books.size() + "권");
        }
    }
}