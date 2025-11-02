package com.library.management.command;

import com.library.management.service.Library;
import java.util.Scanner;

/**
 * Command의 추상 클래스
 * 공통 기능을 제공하여 중복 코드 제거
 */
public abstract class AbstractCommand implements Command {
    protected Library library;
    protected Scanner scanner;
    protected String description;

    public AbstractCommand(Library library, Scanner scanner, String description) {
        this.library = library;
        this.scanner = scanner;
        this.description = description;
    }

    @Override
    public String getDescription() {
        return description;
    }

    /**
     * 정수 입력 받기 (공통 유틸리티)
     */
    protected int getIntInput(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}