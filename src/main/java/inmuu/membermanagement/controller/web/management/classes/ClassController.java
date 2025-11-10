package inmuu.membermanagement.controller.web.management.classes;

import inmuu.membermanagement.dto.CourseDTO;
import inmuu.membermanagement.dto.StaffDTO;
import inmuu.membermanagement.controller.web.management.classes.dto.SessionFormDTO;
import inmuu.membermanagement.controller.api.management.classes.dto.ClassRegisterDTO;
import inmuu.membermanagement.dto.UserProfileDTO;
import inmuu.membermanagement.entity.User;
import inmuu.membermanagement.enums.PayMethodNameEnum;
import inmuu.membermanagement.enums.PayRefundDetailEnum;
import inmuu.membermanagement.exception.InvalidSessionPurchaseException;
import inmuu.membermanagement.service.ClassService;
import inmuu.membermanagement.service.CustomUserDetails;
import inmuu.membermanagement.service.StaffService;
import inmuu.membermanagement.service.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RequestMapping("/manager/classes")
@Controller
@Slf4j
@AllArgsConstructor
public class ClassController {

    private final StaffService staffService;
    private final UserService userService;
    private final ClassService classService;



    //수강 등록
    //클래스 리스트 페이지
    @GetMapping(value = "/addClassForm")
    public String addClassForm(@RequestParam("userId") Long userId, Model model,
                                @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        log.info("클래스 등록 폼 userId" + userId);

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

        User user = userService.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("🚨 해당 유저를 찾을 수 없습니다. ID: " + userId);
        }

        List<CourseDTO> courseList = staffService.getAllCourses();
        List<StaffDTO> staffList = staffService.getStaffByBranch(branchId);

        model.addAttribute("courseList", courseList);
        model.addAttribute("staffList", staffList);
        model.addAttribute("user", user);
        model.addAttribute("branchId", branchId);
        model.addAttribute("classRegisterDTO", new ClassRegisterDTO());

        // 결제 수단 목록
        model.addAttribute("payMethodList", PayMethodNameEnum.values());
        // ONEDAYCLASS의 courseId (예: enum 상수나 DB에서 조회)
        model.addAttribute("oneDayCourseName","ONEDAYCLASS");

        return "pages/manager/addClassForm";
    }


    //수강 관리 목록
    @GetMapping(value = "/classManageList")
    public String classManageList() {

        System.out.println("classManageList controller");
        return "pages/manager/classManageList";
    }


    //결제 추가 폼
    @GetMapping(value = "/addSessionForm")
    public String courseReg(Model model, @RequestParam("classId") Long classId) {

        // 클래스 정보 조회 (예외 발생 가능성 있음)
        SessionFormDTO sessionFormDTO = classService.getSessionForm(classId);

        // 모델에 DTO 추가
        model.addAttribute("classId", classId);
        model.addAttribute("sessionFormDTO", sessionFormDTO);
        model.addAttribute("payMethodList", Arrays.asList(PayMethodNameEnum.values()));

        log.info("📌 addSessionForm 실행 - classId: " + classId);

        return "pages/manager/addSessionForm";
    }


    @PostMapping("/registerSession")
    public String registerSession(
            @RequestParam("classId") Long classId,
            @RequestParam("sessionCount") int sessionCount,
            @RequestParam("payMethod") PayMethodNameEnum payMethod,
            @RequestParam("purchaseDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate purchaseDate,
            RedirectAttributes redirectAttributes) {

        log.info("📌 수강권 등록 요청 - classId: {}, sessionCount: {}, payMethod: {}, purchaseDate: {}", classId, sessionCount, payMethod, purchaseDate);



        try {
            classService.registerSessionAndPayHistory(classId, sessionCount, payMethod, purchaseDate);
            redirectAttributes.addFlashAttribute("successMessage", "수강권이 성공적으로 등록되었습니다.");
        } catch (InvalidSessionPurchaseException e) {

            log.warn("❌ 수강권 등록 실패: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/manager/classes/classManageList";
    }


    //환불 폼
    @GetMapping(value = "/refundSessionForm")
    public String refundSessionForm(Model model
            , @RequestParam("classId") Long classId
    ) {
        // 클래스 정보 조회 (예외 발생 가능성 있음)
        SessionFormDTO sessionFormDTO = classService.getSessionForm(classId);
        int sessionBalance = classService.getSessionBalance(classId);

        // 모델에 DTO 추가
        model.addAttribute("classId", classId);
        model.addAttribute("sessionBalance", sessionBalance);
        model.addAttribute("sessionFormDTO", sessionFormDTO);
        model.addAttribute("payMethodList", Arrays.asList(PayMethodNameEnum.values()));
        model.addAttribute("payRefundDetailList", Arrays.asList(PayRefundDetailEnum.values()));

        //log.info("📌 addSessionForm 실행 - classId: " + classId);

        return "pages/manager/refundSessionForm";
    }

    //환불
    @PostMapping("/refundSession")
    public String refundSession(
            @RequestParam("classId") Long classId,
            @RequestParam("sessionCount") int sessionCount,
            @RequestParam("payMethod") PayMethodNameEnum payMethod,
            @RequestParam("payRefund") PayRefundDetailEnum payRefund,
            @RequestParam("refundDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate refundDate,
            RedirectAttributes redirectAttributes) {

        log.info("📌 수강권 환불 요청 - classId: {}, sessionCount: {}, payMethod: {}, payRefund: {}", classId, sessionCount, payMethod, payRefund);

        try {
            classService.refundSessionAndPayHistory(classId, sessionCount, payMethod, payRefund, refundDate);
            redirectAttributes.addFlashAttribute("successMessage", "✅ 환불이 성공적으로 등록되었습니다.");
        } catch (InvalidSessionPurchaseException e) {

            log.warn("❌ 수강권 등록 실패: {}", e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/manager/classes/classManageList";
    }



}
