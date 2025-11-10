package inmuu.membermanagement.controller.api.management.users;

import inmuu.membermanagement.dto.UserUpdateDTO;
import inmuu.membermanagement.dto.UserListModalDTO;
import inmuu.membermanagement.dto.UserRegisterDTO;
import inmuu.membermanagement.entity.User;
import inmuu.membermanagement.enums.CourseEnum;
import inmuu.membermanagement.service.RegistrationService;
import inmuu.membermanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

//전체확인완료
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserApiController {

    private final UserService userService;
    private final RegistrationService registrationService;

    // 회원 등록 처리 (확인)
    @PostMapping(value = "/addUser")
    public ResponseEntity<?> addUser(@RequestBody @Valid UserRegisterDTO dto, BindingResult bindingResult) {

        log.info("회원 등록 요청 - 이름: {}", dto.getUsername());

        if (bindingResult.hasErrors()) {
            log.info(String.valueOf(bindingResult.getFieldError()));

            String msg = bindingResult.getFieldError().getDefaultMessage();

            // JSON 형태로 반환
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", msg));
        }
        try {

            User saved;

            if (dto.getTrialCourse().equals(CourseEnum.ONEDAYCLASS)) {

                // ONEDAY면 수강권 충전 + 출석 처리 포함 플로우
                saved = registrationService.registerClassOneDayAndAttend(dto);

            } else {
                // 그 외 기존 로직
                saved = userService.registerUser(dto);
            }

            log.info("회원 등록 성공 - 이름: {}", dto.getUsername());

            return ResponseEntity.ok(saved.getUserId()); // 성공 시 userId 반환

        }
                catch (IllegalArgumentException e) {
                    return ResponseEntity
                            .badRequest()
                            .body(Map.of("message", e.getMessage()));  // ← 마찬가지
                }
    }


    // ✅ 특정 유저 정보 가져오기 (확인)
    @GetMapping("/{userId}")
    public ResponseEntity<UserListModalDTO> getUser(@PathVariable Long userId) {
        UserListModalDTO user = userService.getModalUserList(userId);
        return ResponseEntity.ok(user);
    }

    // ✅ 유저 정보 업데이트(확인)
    @PatchMapping("/{userId}/update")
    public ResponseEntity<?> updateUser(@PathVariable Long userId, @RequestBody UserUpdateDTO updateDTO) {
        userService.updateUser(userId, updateDTO);
        return ResponseEntity.ok("회원 정보가 수정되었습니다.");
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Map<String, String>> deleteClass(@PathVariable Long userId) {
        try {
            userService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("message", "회원이 삭제되었습니다."));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

}
