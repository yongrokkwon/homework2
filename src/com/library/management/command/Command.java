package com.library.management.command;

/**
 * Command 패턴의 기본 인터페이스
 * 모든 메뉴 명령은 이 인터페이스를 구현
 */
public interface Command {
    /**
     * 명령 실행
     */
    void execute();

    /**
     * 명령 설명 반환
     * @return 메뉴에 표시될 설명
     */
    String getDescription();
}