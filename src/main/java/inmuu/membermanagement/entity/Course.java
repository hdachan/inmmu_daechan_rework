package inmuu.membermanagement.entity;

import inmuu.membermanagement.enums.CourseEnum;
import jakarta.persistence.*;
import lombok.*;

/**
 * [수강 과목 정보 테이블 - Course]
 *
 * 수강 가능한 과목 목록을 Enum(CourseEnum) 기반으로 테이블에 저장
 * 회원 - 체험 레슨 (User), 수업 과목(ClassEntity) 등에 연결되어 사용됨
 *
 * courseId와 과목은 절대값으로 변경되면 안됌
 *
 */
@Entity
@Table(name = "course")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CourseEnum courseName;

}
