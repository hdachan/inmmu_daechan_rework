package inmuu.membermanagement.controller.web.instructor;

import inmuu.membermanagement.controller.api.instructor.dto.ClassHistoryListDTO;
import inmuu.membermanagement.dto.UserProfileDTO;
import inmuu.membermanagement.service.ClassHistoryService;
import inmuu.membermanagement.service.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

//SSR 컨트롤러
@Controller
@RequestMapping("/instructor")
public class InstructorViewController {

    private final ClassHistoryService classHistoryService;

    public InstructorViewController(ClassHistoryService classHistoryService) {
        this.classHistoryService = classHistoryService;
    }

    //학생 목록
    @GetMapping(value = "/userAttendList")
    public String userAttendList(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        UserProfileDTO dto = new UserProfileDTO(
                userDetails.getUsername(),
                userDetails.getStaffId(),
                userDetails.getBranchId(),
                userDetails.getAuthorities().toString()

        );

        model.addAttribute("userDetails", dto.getUsername());
        System.out.println("userAttendList controller");

        return "pages/instructor/userAttendList";
    }

    //수강이력
    @GetMapping(value = "/classHistoryList/{classId}")
    public String getClassHistoryPage(
            @PathVariable Long classId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model) {

        // 파라미터가 없으면 현재 연·월을 기본값으로 사용

        YearMonth now = YearMonth.now();
        int selYear  = (year  != null ? year  : now.getYear());
        int selMonth = (month != null ? month : now.getMonthValue());

        List<ClassHistoryListDTO> historyList = classHistoryService.getClassHistory(classId, selYear, selMonth);
        model.addAttribute("classId", classId);
        model.addAttribute("historyList", historyList);

        // 뷰에서 선택된 연·월을 유지하기 위해 추가
        model.addAttribute("selectedYear", selYear);
        model.addAttribute("selectedMonth", selMonth);

        return "pages/instructor/classHistoryList"; // Thymeleaf 뷰
    }


    @GetMapping("/trialUsers")
    public String trialUserListPage(Model model) {
        LocalDate now = LocalDate.now();
        model.addAttribute("selectedYear", now.getYear());
        model.addAttribute("selectedMonth", now.getMonthValue());
        return "pages/instructor/trialUserList";
    }

    @GetMapping("/oneDayClassList")
    public String oneDayClassListPage(Model model) {
        LocalDate now = LocalDate.now();
        model.addAttribute("selectedYear", now.getYear());
        model.addAttribute("selectedMonth", now.getMonthValue());
        return "pages/instructor/oneDayClassList";
    }

    // 회원 등록 폼
    @GetMapping(value = "/reservationForm")
    public String reservationView() {

        return "pages/reservation/reservationForm";
    }


}
