package inmuu.membermanagement.controller.api.management.users;


import inmuu.membermanagement.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

//확인 완료
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserpreferencesApiController {

    private final UserService userService;


    //알리고 체크박스
    @PatchMapping("/{userId}/update-aligo")
    public ResponseEntity<?> updateAligo(@PathVariable Long userId, @RequestBody Map<String, Boolean> request) {
        Boolean aligo = request.get("aligo");
        if (aligo == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "aligo 값이 null입니다."));
        }
        userService.updateAligoStatus(userId, aligo);
        return ResponseEntity.ok().body(Map.of("message", "알리고 상태 업데이트 완료"));
    }
    //텍스트 체크박스
    @PatchMapping("/{userId}/update-texted")
    public ResponseEntity<?> updateIsTexted(@PathVariable Long userId, @RequestBody Map<String, Boolean> request) {
        Boolean isTexted = request.get("isTexted");
        if (isTexted == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "isTexted 값이 null입니다."));
        }
        userService.updateIsTextedStatus(userId, isTexted);
        return ResponseEntity.ok().body(Map.of("message", "문자 상태 업데이트 완료"));
    }

}
