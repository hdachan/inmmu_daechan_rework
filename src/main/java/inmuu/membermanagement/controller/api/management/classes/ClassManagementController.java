package inmuu.membermanagement.controller.api.management.classes;

import inmuu.membermanagement.controller.api.management.classes.dto.ClassEditDTO;
import inmuu.membermanagement.controller.api.management.classes.dto.ClassRegisterDTO;
import inmuu.membermanagement.entity.ClassEntity;
import inmuu.membermanagement.enums.CourseEnum;
import inmuu.membermanagement.service.ClassService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassManagementController {

    public final ClassService classService;

    /**
     *
     * [클래스를 등록하는 api]
     *
     * 설명:
     * - 수강생의 클래스 등록 요청을 처리하는 API
     * - 수강 과목(courseName)이 ONEDAYCLASS인 경우, 수강 등록과 동시에 수강권 생성 및 출석 처리까지 자동 수행됨
     * - 그 외 과목은 일반 등록 로직(registerClass)만 수행
     *
     * 조건: 사용자가 수강과목을 ONEDAY로 선택하면 바로 출석 처리가 된다.
     * 그외는 registerClass 서비스
     *
     * @param dto
     * @return 승인시 200 ok 유효성 검사 실패 400 그외 에러 500
     */

    @PostMapping(value = "/addClass", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addClass(@RequestBody ClassRegisterDTO dto) {

        log.info("📌 수강 등록 요청 - userId: {}", dto.getUserId());
        log.info("✅ 들어온 classDuration = {}", dto.getClassDuration());

        try {

            ClassEntity saved;

            if (dto.getCourseName().equals(CourseEnum.ONEDAYCLASS)) {

                // ONEDAY면 수강권 충전 + 출석 처리 포함 플로우
                saved = classService.registerOneDayAndAttend(dto);

                log.info("💚💚💚💚💚 클래스 duration - {}",dto.getClassDuration());

            } else {
                // 그 외 기존 로직
                saved = classService.registerClass(dto);
            }

            return ResponseEntity.ok(Map.of(
                    "message", "✅ 클래스 등록이 완료되었습니다.",
                    "classId", saved.getClassId()
            ));

        } catch (IllegalArgumentException e) {

            log.error("❌ 클래스 등록 실패 - {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "❌ 등록 실패: " + e.getMessage()));

        } catch (Exception e) {
            log.error("❌ 알 수 없는 오류 발생", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "🚨 서버 내부 오류 발생"));
        }
    }


    /**
     * [클래스 조회시, 수정이 필요한 데이터를 모달안에서 조회(클래스 상태, 클래스 메모, 클래스 시수 유형)]
     * @param classId
     * @return classEditDTO 반환
     */
    //모달 데이터 로드(수강상태, 메모 ) (확인)
    @GetMapping("/{classId}")
    public ResponseEntity<ClassEditDTO> getClassEditDetails(@PathVariable Long classId){

        ClassEditDTO classEditDTO = classService.getClassMemoAndStatus(classId);

        return ResponseEntity.ok(classEditDTO);
    }

    /**
     * [클래스의 상태, 메모, 시수유형을 수정할 수 있는 API]
     *
     * @param classId
     * @param editDTO
     * @return 성공시 200 OK
     */

    // 수강상태, 메모 수정 (확인)
    @PatchMapping("/update/{classId}")
    public ResponseEntity<Map<String, Object>> updateClassEditDetails(
            @PathVariable Long classId,
            @RequestBody ClassEditDTO editDTO) {
        classService.updateClass(classId, editDTO);

        log.info("📌 수정 요청: classId={}, classMemo={}, classStatus={}",
                classId, editDTO.getClassMemo(), editDTO.getClassStatus());

        // ✅ JSON 응답 반환
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "클래스 정보가 수정되었습니다.");
        response.put("classId", classId);

        return ResponseEntity.ok(response);
    }

    /**
     * [클래스를 삭제하는 (softDelete) API]
     * 조건:
     * - 이번달에 출석 이력이 없는 경우에만 삭제 가능
     * - 출석 이력이 없을 경우에만 삭제 가능
     *
     * 예
     *
     * @param classId
     * @return
     */
    @DeleteMapping("/{classId}")
    public ResponseEntity<Map<String, String>> deleteClass(@PathVariable Long classId) {

        try {

            classService.deleteClass(classId);

            return ResponseEntity.ok(Map.of("message", "클래스가 삭제되었습니다."));

        } catch (IllegalStateException e) {

            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));

        }
    }
}
