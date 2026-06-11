package org.example.plus;

import com.querydsl.jpa.impl.JPAQueryFactory;
import org.example.plus.common.entity.Comment;
import org.example.plus.common.entity.Post;
import org.example.plus.common.entity.User;
import org.example.plus.common.enums.UserRoleEnum;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.example.plus.common.entity.QComment.comment;
import static org.example.plus.common.entity.QPost.post;
import static org.example.plus.common.entity.QUser.user;

@SpringBootTest
@Transactional
public class QueryDSLSearchTest {

    @Autowired
    JPAQueryFactory jpaQueryFactory;


    // 기본 검색 쿼리 작성
    @Test
    @DisplayName("NORMAL사용자 중 gmail.com 이메일을 가진 사용자 조회")
    void test_case01() {
        List<User> result = jpaQueryFactory
                .selectFrom(user)
                .where(
                        user.roleEnum.eq(UserRoleEnum.NORMAL),
                        user.email.endsWith("gmail.com")
                )
                .fetch();

        // 앨리스 (alice@gmail.com)
        // 찰리 (charlie@gmail.com)
        System.out.println("검색완료");
    }

    // 정렬
    @Test
    @DisplayName("사용자 이름 오름차순, ID 내림차순 정렬 후 3명만 조회")
    void test_case02() {
        List<User> result = jpaQueryFactory
                .selectFrom(user)
                .orderBy(user.username.asc(), user.id.desc())
                .limit(3)
                .fetch();

        // 관리자
        // 밥
        // 앨리스
        System.out.println("검색완료");

        // offset()은 시작 위치
        // limit() 은 개수
    }

    // 문자열 검색
    @Test
    @DisplayName("“여행” 키워드가 포함된 게시글(Post) 조회")
    void test_case03() {
        List<Post> result = jpaQueryFactory
                .selectFrom(post)
                .where(post.content.contains("여행"))
                .fetch();

        // 후쿠오카 여행 후기  (작성자: 앨리스)
        System.out.println("검색완료");

        // contains() 는 LIKE'%keyword%'와 동일한 동작
    }

    // 논리 조합
    @Test
    @DisplayName("ADMIN 사용자 또는 이름에 “밥”이 포함된 사용자 조회")
    void test_case04() {
        List<User> result = jpaQueryFactory
                .selectFrom(user)
                .where(
                        user.roleEnum.eq(UserRoleEnum.ADMIN)
                                .or(user.username.contains("밥"))
                )
                .fetch();

        // 관리자 (ADMIN)
        // 밥 (NORMAL)
        System.out.println("검색완료");
    }

    // 조인 검색
    @Test
    @DisplayName("“앨리스”가 작성한 게시글(Post) 조회")
    void test_case05() {
        List<Post> result =jpaQueryFactory
                .selectFrom(post)
                .join(post.user, user)
                .where(user.username.eq("앨리스"))
                .fetch();

        // 후쿠오카 여행 후기
        // 조호바루 맛집 탐방
        // 싱가포르 출퇴근 일상
        System.out.println("검섹완료");
    }

    // Fetch Join
    @Test
    @DisplayName("게시글과 작성자 정보를 한 번에 로딩")
    void test_case06() {
        List<Post> result = jpaQueryFactory
                .selectFrom(post)
                .join(post.user, user).fetchJoin()
                .fetch();

        // N+1 문제 방지
        // 그냥 조인했을 때 null값이 들어온다
        // Fetch join을 했을 때 제대로 된 값이 들어온다.
        System.out.println("검색완료");
    }

    // 댓금(Comment) 검색
    @Test
    @DisplayName("리제로 3기 감상평 게시글의 모든 댓글 조회")
    void test_case07() {
        List<Comment> comments = jpaQueryFactory
                .selectFrom(comment)
                .join(comment.post, post)
                .where(post.content.eq("리제로 3기 감상평"))
                .fetch();

        // 리제로 명작이죠
        System.out.println("검색완료");
    }

    // 페이징 실습
    @Test
    @DisplayName("게시글 목록을 5개씩 조회 (2페이지: 6~10번 게시글)")
    void test_case08() {
        List<Post> page2 = jpaQueryFactory
                .selectFrom(post)
                .orderBy(post.id.asc())  // 디폴트값응로 들어가 있어 굳이 안적어도 됨
                .offset(5)  // 인덱스 5자리부터 가져오겠다.
                .limit(5)   // 5개 조회하겠다.
                .fetch();

        // 6. QueryDSL 실무 적용기
        // 7. JPA 성능 튜닝 방법
        // 8. Docker로 배포 환경 만들기
        // 9. 리제로 3기 감상평
        // 10. 롤체 시즌10 덱 분석
        System.out.println("검색완료");

    }

}
