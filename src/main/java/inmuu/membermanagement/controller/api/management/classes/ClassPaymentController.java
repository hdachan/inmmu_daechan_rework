package inmuu.membermanagement.controller.api.management.classes;

import inmuu.membermanagement.controller.api.management.classes.dto.PayHistoryDTO;
import inmuu.membermanagement.service.ClassService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

//확인완료
@Slf4j
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassPaymentController {

    private final ClassService classService;

    /**
     * [ 클래스페이지 - 결제 모달 히스토리 조회 API ]
     * @param classId
     * @return
     */
    @GetMapping("/payHistory/{classId}")
    public ResponseEntity<?> getPayHistory(@PathVariable Long classId) {
        try {
            List<PayHistoryDTO> payHistoryList = classService.getPayHistory(classId);
            return ResponseEntity.ok(payHistoryList);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "서버 오류 발생"));
        }
    }
}
