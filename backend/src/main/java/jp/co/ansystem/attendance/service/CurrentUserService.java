package jp.co.ansystem.attendance.service;

import jakarta.servlet.http.HttpServletRequest;
import jp.co.ansystem.attendance.domain.DemoAccount;
import jp.co.ansystem.attendance.repository.DemoAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CurrentUserService {
    public static final String SESSION_USER_KEY = "demoUserKey";

    private final DemoAccountRepository accounts;

    public CurrentUserService(DemoAccountRepository accounts) {
        this.accounts = accounts;
    }

    public DemoAccount get(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "ログインしてください");
        }
        var userKey = (String) session.getAttribute(SESSION_USER_KEY);
        return accounts.findByUserKey(userKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "ログインしてください"));
    }
}
