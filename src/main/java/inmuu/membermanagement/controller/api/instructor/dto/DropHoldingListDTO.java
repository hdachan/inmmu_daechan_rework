package inmuu.membermanagement.controller.api.instructor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@Schema(description = "DROPHOLDING 회원 최종 DTO")
public class DropHoldingListDTO {

    private List<DropHoldingDTO> classes;
    private int totalCount;

}


