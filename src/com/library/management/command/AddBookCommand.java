package com.library.management.command;

import com.library.management.model.Book;
import com.library.management.service.Library;
import java.util.Scanner;

/**
 * 도서 추가 명령
 */
public class AddBookCommand extends AbstractCommand {

    public AddBookCommand(Library library, Scanner scanner) {
        super(library, scanner, "도서 추가");
    }

    @Override
    public void execute() {
        System.out.println("\n=== 새 도서 추가 ===");
        System.out.print("도서 제목: ");
        String title = scanner.nextLine();
        System.out.print("저자: ");
        String author = scanner.nextLine();
        System.out.print("ISBN (Enter 키만 누르면 자동 생성): ");
        String isbn = scanner.nextLine();

        if (isbn.trim().isEmpty()) {
            isbn = library.generateISBN();
            System.out.println("ISBN 자동 생성: " + isbn);
        } else {
            if (library.findBookByIsbn(isbn) != null) {
                System.out.println("⚠ 이미 등록된 ISBN입니다.");
                return;
            }
        }

        Book newBook = new Book(title, author, isbn);
        library.addBook(newBook);
        System.out.println("✓ 도서가 추가되었습니다: " + newBook.getTitle());
    }
}