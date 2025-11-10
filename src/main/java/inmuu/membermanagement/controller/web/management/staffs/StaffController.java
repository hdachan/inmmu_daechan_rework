package inmuu.membermanagement.controller.web.management.staffs;

import inmuu.membermanagement.controller.api.management.staffs.dto.SalaryTotalSummaryDTO;
import inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO;
import inmuu.membermanagement.dto.StaffRegisterDTO;
import inmuu.membermanagement.dto.UserProfileDTO;
import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.enums.BankNameEnum;
import inmuu.membermanagement.service.CustomUserDetails;
import inmuu.membermanagement.service.InstructorMonthlyReportService;
import inmuu.membermanagement.service.ReportService;
import inmuu.membermanagement.service.StaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;

//완료
@RequestMapping("/manager/staffs")
@Controller
@Slf4j
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;
    private final InstructorMonthlyReportService instructorMonthlyReportService;
    private final ReportService reportService;

    //강사와 수강 과목 목록
    //컨트롤러의 모든 매핑에 공통 데이터가 자동으로 세팅된다.
    @ModelAttribute
    private void addStaffFormView(Model model) {

        model.addAttribute("branches", staffService.getAllBranches());
        model.addAttribute("courses", staffService.getAllCourses());
    }

    /**
     * [DTO 초기화] 뷰 바인딩용 DTO는 빈 객체로 미리 생성
     *  → GET/POST 모두 같은 이름으로 바인딩, 코드 일관성↑
     */
    @ModelAttribute("staffRegisterDTO")
    public StaffRegisterDTO staffRegisterDTO() {
        return new StaffRegisterDTO();
    }


    // 강사 등록 페이지 렌더링
    @GetMapping(value = "/addStaffForm")
    public String ShowAddStaffFormPage(Model model) {
        model.addAttribute("staffRegisterDTO", new StaffRegisterDTO());
        log.debug("강사 등록 폼 요청");

        return "pages/manager/addStaffForm";
    }

    // 강사 등록 처리
    @PostMapping("/addStaff")
    public String AddStaffPage(@Valid @ModelAttribute StaffRegisterDTO dto,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes rttr) {

        // 1) DTO 검증 실패 시
        if (bindingResult.hasErrors()) {
            // branches, courses 는 @ModelAttribute 메서드에서 이미 채워집니다
            return "pages/manager/addStaffForm";
        }

        try {
            // 2) 실제 저장 로직
            Staff saved = staffService.registerStaff(dto);
            rttr.addFlashAttribute("successMessage",
                    "강사가 성공적으로 등록되었습니다. (ID: " + saved.getLoginId() + ")");
            return "redirect:/manager/staffs/monthlyResult";

        }catch (IllegalArgumentException e) {
            // 3) 비즈니스 검증 실패(중복 등) 시에는 필드 에러로 추가
            bindingResult.rejectValue(
                    "loginId",              // 문제 필드
                    "duplicate.loginId",    // 메시지 코드
                    e.getMessage()          // 기본 메시지
            );
            // 폼에 다시 채워줄 공통 모델(branches, courses)은 @ModelAttribute 처리됨
            return "pages/manager/addStaffForm";
        }

//        if (bindingResult.hasErrors()) {
//
//            // 유효성 검증 실패 시, 입력했던 값과 오류 메시지를 함께 반환
//            log.debug("강사 등록 검증 실패:{}", bindingResult.getFieldErrors());
//            return "/pages/manager/addStaffForm";
//
//        }
//
//
//        //Service Layser DTO -> Entity 변환 저장 로직 모두 서비스로 위임
//        staffService.registerStaff(dto);
//
//        rttr.addFlashAttribute("successMessage", "강사가 성공적으로 등록되었습니다.");
//
//        return "redirect:/manager/staffs/monthlyResult";

    }


    @GetMapping("/monthlyResult")
    public String getInstructorList(
            @RequestParam(value = "yearMonth", required = false)
            @DateTimeFormat(pattern = "yyyy-MM") YearMonth yearMonth,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value="size", defaultValue = "30") int size,
            @RequestParam(value = "staffName", required = false) String staffName,
            Model model,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        // 현재 로그인한 사용자의 branchId 가져오기 (예제에서는 username을 ID로 가정)
        if (userDetails == null) {
            return "redirect:/login";
        }

        UserProfileDTO dto = new UserProfileDTO(
                userDetails.getUsername(),
                userDetails.getStaffId(),
                userDetails.getBranchId(),
                userDetails.getAuthorities().toString()
        );

        Long branchId = dto.getBranchId();

        Pageable pageable = PageRequest.of(page, size, Sort.by("staffName"));
        Page<InstructorManageListDTO> instructors;

        //1) yearMonth 파라미터가 있으면 월별 리포트 호출
        if(yearMonth != null){

            instructors = instructorMonthlyReportService.getInstructorMonthlyReport(branchId, staffName,yearMonth, pageable);
            SalaryTotalSummaryDTO summary = reportService.getSalarySummary(branchId, yearMonth);

            model.addAttribute("selectedYearMonth", yearMonth.toString());
            model.addAttribute("salarySummary", summary);

        }

        //2) 없으면 기존 기본 리스트 호출
        else{

            instructors = staffService.getInstructorList(branchId,staffName ,pageable);

        }

        model.addAttribute("bankNameList", BankNameEnum.values());
        model.addAttribute("instructors", instructors);
        model.addAttribute("currentPage", instructors.getNumber());
        model.addAttribute("totalPages", instructors.getTotalPages());
        //model.addAttribute("salarySummary", summary);

        // (월 선택 UI용) 최소/최대 연월도 넘겨주면 좋습니다
        YearMonth min = YearMonth.of(2025, 4);
        YearMonth max = YearMonth.now().minusMonths(1);

        model.addAttribute("minYearMonth", min.toString());
        model.addAttribute("maxYearMonth", max.toString());

        return "pages/manager/staffManageList"; // ✅ View 이름 (Thymeleaf 템플릿 파일: resources/templates/instructor/list.html)
    }
}
