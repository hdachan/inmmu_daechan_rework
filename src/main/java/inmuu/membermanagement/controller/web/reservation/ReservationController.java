package inmuu.membermanagement.controller.web.reservation;


import inmuu.membermanagement.service.CustomUserDetails;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

//완료
//http://localhost:8080/reservation/reservationForm

@RequestMapping("/reservation")
@Controller
@AllArgsConstructor
@Slf4j
public class ReservationController {

    //http://localhost:8080/reservation/reservationForm
    @GetMapping(value = "/reservationForm")
    public String reservationView(@AuthenticationPrincipal CustomUserDetails userDetails,
    Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        model.addAttribute("staffId", userDetails.getStaffId());
        model.addAttribute("role", userDetails.getStaffRoleEnum()); // HEADOFFICE / MANAGER / INSTRUCTOR

        return "pages/reservation/reservationForm";
    }

    //http://localhost:8080/reservation/todayReservationView
    @GetMapping(value = "/todayReservationView")
    public String todayReservationView(@AuthenticationPrincipal CustomUserDetails userDetails,
                                  Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        model.addAttribute("staffId", userDetails.getStaffId());
        model.addAttribute("role", userDetails.getStaffRoleEnum()); // HEADOFFICE / MANAGER / INSTRUCTOR

        return "pages/reservation/todayReservationView";
    }

}
