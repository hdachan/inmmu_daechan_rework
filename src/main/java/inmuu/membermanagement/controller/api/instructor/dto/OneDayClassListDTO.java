package inmuu.membermanagement.controller.api.instructor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@Schema(description = "ONEDAY CLASS 조회 DTO")
public class OneDayClassListDTO {

    private Long staffId;

    @Schema(description = "수강생 이름")
    private String username;

    @Schema(description = "수강일 (원데이 클래스 날짜)")
    private LocalDate joinAt;
}
