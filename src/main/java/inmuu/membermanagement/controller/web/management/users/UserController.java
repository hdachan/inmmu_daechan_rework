package inmuu.membermanagement.controller.web.management.users;


import inmuu.membermanagement.dto.CourseDTO;
import inmuu.membermanagement.dto.StaffDTO;
import inmuu.membermanagement.dto.UserProfileDTO;
import inmuu.membermanagement.dto.UserRegisterDTO;
import inmuu.membermanagement.enums.PayMethodNameEnum;
import inmuu.membermanagement.enums.UserReferEnum;
import inmuu.membermanagement.projection.UserListProjection;
import inmuu.membermanagement.service.CustomUserDetails;
import inmuu.membermanagement.service.StaffService;
import inmuu.membermanagement.service.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.List;

//완료
@RequestMapping("/manager/users")
@Controller
@AllArgsConstructor
@Slf4j
public class UserController {

    private final StaffService staffService;
    private final UserService userService;


    // 회원 등록 폼
    @GetMapping(value = "/addUserForm")
    public String addUserForm(Model model,
                              @AuthenticationPrincipal CustomUserDetails userDetails) {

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

        model.addAttribute("staffList", staffService.getStaffByBranch(branchId));
        model.addAttribute("userReferList", Arrays.asList(UserReferEnum.values()));
        model.addAttribute("courseList", staffService.getAllCourses());
        model.addAttribute("userRegisterDTO", new UserRegisterDTO());
        model.addAttribute("branchId", branchId);


        //course를 ONEDAYCLASS로 선택한 경우


        //ONEDAYCLASS 관련 추가

        // 결제 수단 목록
        model.addAttribute("payMethodList", PayMethodNameEnum.values());
        // ONEDAYCLASS의 courseId (예: enum 상수나 DB에서 조회)
        model.addAttribute("oneDayCourseName","ONEDAYCLASS");

        return "pages/manager/addUserForm";
    }

    //회원 목록 조회
    @GetMapping(value = "/userList")
    public String userList(@RequestParam(value = "page", defaultValue = "0") int page,
                           @RequestParam(value = "searchTerm", required = false) String searchTerm,
                           @RequestParam(value = "courseId", required = false) Long courseId,
                           @RequestParam(value = "staffId", required = false) Long staffId,
                           Model model,
                           @AuthenticationPrincipal CustomUserDetails userDetails) {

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

        //과목 목록 & 강사 목록을 DB에서 가져오기
        List<CourseDTO> courseList = staffService.getAllCourses();
        List<StaffDTO> staffList = staffService.getStaffByBranch(branchId);

        //회원 목록 조회 (NULL 값 허용)
        Page<UserListProjection> userPage = userService.getUserList(branchId, page, searchTerm,
                (courseId != null && courseId > 0) ? courseId : null,
                (staffId != null && staffId > 0) ? staffId : null);

        int blockSize   = 5;                            // 한 블록에 표시할 페이지 버튼 수
        int totalPages  = userPage.getTotalPages();     // 전체 페이지 수
        int currentPage = page;                         // 0-based 현재 페이지
        int currentBlock= currentPage / blockSize;      // 0-based 블록 인덱스
        int startPage   = currentBlock * blockSize;     // 블록의 시작 페이지 (0-based)
        int endPage     = Math.min(startPage + blockSize, totalPages); // 블록의 끝 +1

        //모델에 데이터 추가
        model.addAttribute("userPage", userPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("courseId", courseId);
        model.addAttribute("staffId", staffId);
        model.addAttribute("courseList", courseList);
        model.addAttribute("staffList", staffList);
        model.addAttribute("blockSize",   blockSize);
        model.addAttribute("startPage",   startPage);
        model.addAttribute("endPage",     endPage);

        return "pages/manager/userList";
    }
}
