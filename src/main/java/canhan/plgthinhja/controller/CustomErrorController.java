package canhan.plgthinhja.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CustomErrorController {

    @GetMapping("/403")
    public String accessDenied() {
        return "403"; // Trả về file templates/403.html
    }
}