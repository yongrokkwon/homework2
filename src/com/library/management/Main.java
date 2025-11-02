
package com.library.management;

import java.util.Scanner;

import com.library.management.cli.LibrarySystemCLI;
import com.library.management.test.LibraryTestSuite;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        printModeSelection();
        int mode = getIntInput("모드 선택: ");
        
        switch (mode) {
            case 1:
                // 도서 대출 시스템 실행
                LibrarySystemCLI ui = new LibrarySystemCLI();
                ui.run();
                break;
            case 2:
                // 테스트 모드 실행
                LibraryTestSuite testSuite = new LibraryTestSuite();
                testSuite.runAllTests();
                break;
            default:
                System.out.println("잘못된 선택입니다. 프로그램을 종료합니다.");
        }
        
        scanner.close();
    }
    
    private static void printModeSelection() {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║           도서 대출 관리 시스템            ║");
        System.out.println("║              모드 선택 화면                ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("┌────────────────────────────────────────────┐");
        System.out.println("│  1. 도서 대출 시스템 실행                  │");
        System.out.println("│  2. 테스트 모드 실행                       │");
        System.out.println("└────────────────────────────────────────────┘");
        System.out.println();
    }
    
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}