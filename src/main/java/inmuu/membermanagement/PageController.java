package inmuu.membermanagement;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/manager/notice")
    public String noticePage() {
        // templates/pages/notice.html 로 이동
        return "pages/notice";
    }
}
