package inmuu.membermanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * [지점 정보 엔티티]
 *
 * - 각 지점의 고유 ID와 지점명을 관리하는 테이블
 * 본사/지점 단위 운영을 위한 기본 단위이며, 운영 여부(isActive)로 활성 상태 관리
 *
 * 연관 엔티티
 * User- 해당 지점에 등록된 수강생 목록
 * Staff - 해당 지점에서 근무하는 강사 및 운영자
 * ClassEntity: 해당 지점에서 진행되는 수업
 */

@Entity
@Table(name = "branch", indexes = {
        @Index(name = "idx_branch_name", columnList = "branch_name")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long branchId;

    @Column(nullable = false, length = 100, unique = true)
    private String branchName;

    @Column(nullable = false)
    private boolean isActive = true;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<User> users = new ArrayList<>();

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Staff> staff = new ArrayList<>();

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ClassEntity> classes = new ArrayList<>();
}
