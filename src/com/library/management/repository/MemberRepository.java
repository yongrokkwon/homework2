package com.library.management.repository;

import com.library.management.model.Member;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Member 엔티티의 데이터 접근을 담당하는 Repository 클래스
 * Repository 패턴을 통해 회원 데이터 관리 로직을 캡슐화
 */
public class MemberRepository {
    private List<Member> members;

    public MemberRepository() {
        this.members = new ArrayList<>();
        initializeSampleData();
    }

    /**
     * 샘플 데이터 초기화
     */
    private void initializeSampleData() {
        save(new Member("M001", "김철수"));
        save(new Member("M002", "이영희"));
        save(new Member("M003", "박민수"));
    }

    /**
     * 회원 저장
     * @param member 저장할 회원
     * @return 저장된 회원
     */
    public Member save(Member member) {
        if (!existsById(member.getMemberId())) {
            members.add(member);
        }
        return member;
    }

    /**
     * 회원 ID로 회원 검색
     * @param memberId 검색할 회원 ID
     * @return 회원 Optional
     */
    public Optional<Member> findById(String memberId) {
        return members.stream()
                .filter(member -> member.getMemberId().equals(memberId))
                .findFirst();
    }

    /**
     * 모든 회원 조회
     * @return 전체 회원 목록
     */
    public List<Member> findAll() {
        return new ArrayList<>(members);
    }

    /**
     * 대출 가능한 회원 조회 (대출 한도 미만인 회원)
     * @return 대출 가능한 회원 목록
     */
    public List<Member> findMembersWithAvailableBorrowSlots() {
        List<Member> availableMembers = new ArrayList<>();
        for (Member member : members) {
            if (member.getBorrowedCount() < 3) { // MAX_BORROW_LIMIT = 3
                availableMembers.add(member);
            }
        }
        return availableMembers;
    }

    /**
     * 회원 삭제
     * @param member 삭제할 회원
     * @return 삭제 성공 여부
     */
    public boolean delete(Member member) {
        return members.remove(member);
    }

    /**
     * 회원 ID로 회원 삭제
     * @param memberId 삭제할 회원 ID
     * @return 삭제 성공 여부
     */
    public boolean deleteById(String memberId) {
        return members.removeIf(member -> member.getMemberId().equals(memberId));
    }

    /**
     * 회원 존재 여부 확인
     * @param member 확인할 회원
     * @return 존재 여부
     */
    public boolean exists(Member member) {
        return members.contains(member);
    }

    /**
     * 회원 ID 존재 여부 확인
     * @param memberId 확인할 회원 ID
     * @return 존재 여부
     */
    public boolean existsById(String memberId) {
        return members.stream()
                .anyMatch(member -> member.getMemberId().equals(memberId));
    }

    /**
     * 전체 회원 수
     * @return 회원 수
     */
    public int count() {
        return members.size();
    }

    /**
     * 현재 도서를 대출 중인 회원 수
     * @return 대출 중인 회원 수
     */
    public int countMembersWithLoans() {
        return (int) members.stream()
                .filter(member -> member.getBorrowedCount() > 0)
                .count();
    }

    /**
     * 이름으로 회원 검색
     * @param name 검색할 이름
     * @return 검색된 회원 목록
     */
    public List<Member> findByName(String name) {
        List<Member> foundMembers = new ArrayList<>();
        for (Member member : members) {
            if (member.getName().contains(name)) {
                foundMembers.add(member);
            }
        }
        return foundMembers;
    }
}