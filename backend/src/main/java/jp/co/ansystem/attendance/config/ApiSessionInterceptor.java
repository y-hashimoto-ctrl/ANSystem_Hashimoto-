package jp.co.ansystem.attendance.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jp.co.ansystem.attendance.service.CurrentUserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiSessionInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        if (!path.startsWith("/api/")) return true;

        if (!"GET".equals(request.getMethod()) && !"HEAD".equals(request.getMethod())) {
            var session = request.getSession(false);
            String expectedToken = session == null ? null : (String) session.getAttribute("csrfToken");
            String suppliedToken = request.getHeader("X-CSRF-TOKEN");
            if (expectedToken == null || !expectedToken.equals(suppliedToken)) {
                response.setStatus(HttpStatus.FORBIDDEN.value());
                return false;
            }
        }

        boolean publicPath = path.equals("/api/auth/csrf")
                || path.equals("/api/auth/demo-users")
                || path.equals("/api/auth/demo-login");
        if (publicPath) return true;

        if (request.getSession(false) == null
                || request.getSession(false).getAttribute(CurrentUserService.SESSION_USER_KEY) == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }
        return true;
    }
}
