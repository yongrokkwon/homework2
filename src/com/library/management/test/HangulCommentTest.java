package com.library.management.test;

/**
 * 한글 주석 테스트 클래스
 * 이 클래스는 한글 주석이 제대로 컴파일되는지 확인합니다
 */
public class HangulCommentTest {

    /**
     * 테스트 메서드
     * 한글 주석이 있는 메서드입니다
     */
    public static void testMethod() {
        // 한글 주석: 이것은 테스트입니다
        System.out.println("한글 주석 테스트 성공!");

        /*
         * 여러 줄 한글 주석
         * 이것도 문제없이 작동해야 합니다
         */
        String message = "한글 문자열도 잘 작동합니다";
        System.out.println(message);
    }

    // 한 줄 한글 주석
    public static void main(String[] args) {
        System.out.println("=== 한글 주석 컴파일 테스트 ===");
        testMethod();

        // 도서관 관련 한글 주석
        // 이 프로젝트는 도서 대출 관리 시스템입니다
        // Repository 패턴과 Factory 패턴을 사용합니다

        System.out.println("테스트 완료!");
    }
}