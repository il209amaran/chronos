package com.ilamaran.chronos.ui;

import com.ilamaran.chronos.auth.*;
import com.ilamaran.chronos.job.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/ui")
public class UIAuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final JobService jobService;


    @PostMapping("/register")
    public String register(RegisterRequest req, Model model) {
        AuthResponse resp = authService.register(req);

        String username = req.getUsername();
        User user = userRepository.findByUsername(username).orElseThrow();

        model.addAttribute("username", username);
        model.addAttribute("role", user.getRole().name());

        model.addAttribute("jobs", jobService.listJobs(username));

        return "home";
    }


    @PostMapping("/login")
    public String login(LoginRequest req, Model model) {
        AuthResponse resp = authService.login(req);
        String username = jwtUtil.extractUsername(resp.getToken());

        User user = userRepository.findByUsername(username).orElseThrow();

        model.addAttribute("username", username);
        model.addAttribute("role", user.getRole().name());

        if (user.getRole() == Role.ADMIN) {
            model.addAttribute("jobs", jobService.listAllJobs());
        } else {
            model.addAttribute("jobs", jobService.listJobs(username));
        }

        return "home";
    }


    @PostMapping("/logout")
    public String logout() {
        return "redirect:/login";
    }

    @PostMapping("/activate/{username}")
    public String activateUser(@PathVariable String username, Model model) {
        User user = userRepository.findByUsername(username).orElseThrow();
        user.setActive(true);
        userRepository.save(user);

        // reload admin view
        model.addAttribute("username", "admin");
        model.addAttribute("role", "ADMIN");
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("token", "N/A");

        return "home";
    }
}
