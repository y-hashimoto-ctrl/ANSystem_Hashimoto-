package jp.co.ansystem.attendance.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jp.co.ansystem.attendance.api.ApiDtos.UserResponse;
import jp.co.ansystem.attendance.domain.DemoAccount;
import jp.co.ansystem.attendance.service.CurrentUserService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Transactional(readOnly = true)
public class AuthController {
    @GetMapping("/csrf")
    public Map<String, String> csrf(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute("csrfToken");
        if (token == null) {
            token = java.util.UUID.randomUUID().toString();
            session.setAttribute("csrfToken", token);
        }
        return Map.of("token", token);
    }

    @GetMapping("/me")
    public UserResponse me(HttpServletRequest request, CurrentUserService currentUser) {
        return toUser(currentUser.get(request));
    }

    @PostMapping("/logout")
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    private UserResponse toUser(DemoAccount account) {
        return new UserResponse(account.getEmployee().getId(), account.getEmployee().getEmployeeNumber(),
                account.getEmployee().getName(), account.getRoleKey());
    }
}
