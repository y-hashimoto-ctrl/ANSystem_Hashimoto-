package jp.co.ansystem.attendance.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jp.co.ansystem.attendance.api.ApiDtos.DemoLoginRequest;
import jp.co.ansystem.attendance.api.ApiDtos.DemoUser;
import jp.co.ansystem.attendance.api.ApiDtos.UserResponse;
import jp.co.ansystem.attendance.domain.DemoAccount;
import jp.co.ansystem.attendance.repository.DemoAccountRepository;
import jp.co.ansystem.attendance.service.CurrentUserService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@Profile("dev")
@Transactional(readOnly = true)
public class DemoAuthController {
    private final DemoAccountRepository accounts;

    public DemoAuthController(DemoAccountRepository accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/demo-users")
    public List<DemoUser> demoUsers() {
        return accounts.findAllByOrderByUserKey().stream()
                .map(account -> new DemoUser(account.getUserKey(),
                        account.getEmployee().getName() + " (" + roleLabel(account.getRoleKey()) + ")"))
                .toList();
    }

    @PostMapping("/demo-login")
    public UserResponse demoLogin(@Valid @RequestBody DemoLoginRequest input, HttpServletRequest request) {
        DemoAccount account = accounts.findByUserKey(input.userKey())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "デモユーザーが見つかりません"));
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(CurrentUserService.SESSION_USER_KEY, account.getUserKey());
        return new UserResponse(account.getEmployee().getId(), account.getEmployee().getEmployeeNumber(),
                account.getEmployee().getName(), account.getRoleKey());
    }

    private String roleLabel(String role) {
        return switch (role) {
            case "TEAM_LEAD" -> "リーダー/チーフ";
            case "MANAGER" -> "マネージャー";
            case "HEAD_OFFICE" -> "本社営業";
            case "PRESIDENT" -> "社長";
            default -> "社員";
        };
    }
}
