package inmuu.membermanagement.controller.web.reservation;

import inmuu.membermanagement.service.CustomUserDetails;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

//밴드 합주실 예약
@RequestMapping("/reservation")
@Controller
@AllArgsConstructor
@Slf4j
public class GuestReservationController {

    //밴드 합주실 예약
    //http://192.168.0.4:8080/reservation/guest-reservation
    @GetMapping(value = "/guest-reservation")
    public String reservationView(@AuthenticationPrincipal CustomUserDetails userDetails,
                                  Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        model.addAttribute("staffId", userDetails.getStaffId());
        model.addAttribute("role", userDetails.getStaffRoleEnum()); // HEADOFFICE / MANAGER / INSTRUCTOR
        
        return "pages/reservation/guestReservationView";
    }
}
