package inmuu.membermanagement.controller.common;

import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.repository.StaffRepository;
import inmuu.membermanagement.service.CustomUserDetails;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttributes;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
@Slf4j
@SessionAttributes("userInfo") // 최초 한 번만 실행 후 세션에서 관리
public class GlobalControllerAdvice {
    
    private final StaffRepository staffRepository;

    public GlobalControllerAdvice(StaffRepository staffRepository){
        this.staffRepository = staffRepository;
    }

    @ModelAttribute("userInfo")
    public Map<String, Object> addAttributes(@AuthenticationPrincipal CustomUserDetails userDetails, HttpSession session) {


        if(session.getAttribute("userInfo") != null){
            return (Map<String, Object>) session.getAttribute("userInfo");
        }

        Map<String, Object> userInfo = new HashMap<>();

        if (userDetails != null) { // 스프링 시큐리티에 인증 정보가 있는가?

            //login Id로 가져옴
            Staff staff = staffRepository.findByLoginId(userDetails.getUsername()).orElse(null);

            if (staff != null) { // 스프링 시큐리티에 스텝 정보가 있는지?

                Long branchId = (Long) session.getAttribute("branchId");

                //세션에 branchId가 없을 때만 저장
                if(branchId == null){
                    session.setAttribute("branchId", staff.getBranch().getBranchId());
                    log.info("✅ GlobalController-세션에 branchId 없음- 새로운 세션저장 branchId = {}", staff.getBranch().getBranchId());
                }

                userInfo.put("staffId", staff.getStaffId());
                userInfo.put("staffName", staff.getStaffName());
                userInfo.put("branchId", staff.getBranch().getBranchId());
                userInfo.put("branchName", staff.getBranch().getBranchName());
                userInfo.put("roleDisplayName", staff.getRole().getDisplayName());
                userInfo.put("roleName", staff.getRole().name());
                userInfo.put("isAuthenticated", true);

                // ✅ 세션에 저장 (이후 같은 요청에서는 DB 조회 없이 사용)
                session.setAttribute("userInfo", userInfo);
                log.info("✅ GlobalController 호출 branchId : {}", staff.getBranch().getBranchId(), staff.getRole());

            }
        } else {
            userInfo.put("isAuthenticated", false);
        }

        return userInfo;
    }

    }

