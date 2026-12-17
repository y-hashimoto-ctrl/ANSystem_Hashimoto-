package jp.co.ansystem.attendance.service;

import jakarta.servlet.http.HttpServletRequest;
import jp.co.ansystem.attendance.api.ApiDtos.NoticeRequest;
import jp.co.ansystem.attendance.api.ApiDtos.NoticeResponse;
import jp.co.ansystem.attendance.domain.AttendanceNotice;
import jp.co.ansystem.attendance.domain.DemoAccount;
import jp.co.ansystem.attendance.domain.Employee;
import jp.co.ansystem.attendance.repository.AttendanceNoticeRepository;
import jp.co.ansystem.attendance.repository.EmployeeRepository;
import jp.co.ansystem.attendance.repository.TeamRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class NoticeService {
    private static final Set<String> ALL_ACCESS = Set.of("HEAD_OFFICE", "PRESIDENT");

    private final CurrentUserService currentUser;
    private final EmployeeRepository employees;
    private final TeamRepository teams;
    private final AttendanceNoticeRepository notices;

    public NoticeService(CurrentUserService currentUser, EmployeeRepository employees,
                         TeamRepository teams, AttendanceNoticeRepository notices) {
        this.currentUser = currentUser;
        this.employees = employees;
        this.teams = teams;
        this.notices = notices;
    }

    @Transactional(readOnly = true)
    public List<NoticeResponse> search(HttpServletRequest request, LocalDate from, LocalDate to,
                                       String employee, String route, String reason) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "開始日は終了日以前の日付を指定してください");
        }
        DemoAccount account = currentUser.get(request);
        List<NoticeResponse> result = visibleNotices(account).stream()
                .map(this::toResponse)
                .filter(row -> from == null || !row.lateDate().isBefore(from))
                .filter(row -> to == null || !row.lateDate().isAfter(to))
                .filter(row -> employee == null || employee.isBlank()
                        || row.employeeName().contains(employee) || row.employeeNumber().contains(employee))
                .filter(row -> route == null || route.isBlank() || contains(row.routeName(), route))
                .filter(row -> reason == null || reason.isBlank() || contains(row.reasonCategory(), reason))
                .toList();
        return result;
    }

    @Transactional
    public NoticeResponse create(HttpServletRequest request, NoticeRequest input) {
        DemoAccount account = currentUser.get(request);
        Employee employee = account.getEmployee();
        if (!"0".equals(employee.getStatus())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "在籍中の社員のみ登録できます");
        }
        AttendanceNotice saved = notices.save(new AttendanceNotice(
                employee, input.lateDate(), input.scheduledTime(), input.actualTime(),
                input.reasonCategory(), input.reasonDetail(), input.routeName(), input.remarks()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public NoticeResponse get(HttpServletRequest request, long id) {
        DemoAccount account = currentUser.get(request);
        return visibleNotices(account).stream()
                .filter(row -> row.getId() == id)
                .findFirst()
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "勤怠連絡が見つかりません"));
    }

    @Transactional(readOnly = true)
    public List<NoticeResponse> visibleNotices(HttpServletRequest request) {
        return visibleNotices(currentUser.get(request)).stream().map(this::toResponse).toList();
    }

    private List<AttendanceNotice> visibleNotices(DemoAccount account) {
        Employee employee = account.getEmployee();
        if (ALL_ACCESS.contains(account.getRoleKey())) {
            return notices.findAllByOrderByLateDateDescCreatedAtDesc();
        }
        if ("MANAGER".equals(account.getRoleKey())) {
            if (employee.getTeam() == null) return List.of();
            var teamIds = teams.findByUnitNo(employee.getTeam().getUnitNo()).stream()
                    .map(team -> team.getId()).toList();
            var employeeIds = employees.findByTeam_IdIn(teamIds).stream().map(Employee::getId).toList();
            return employeeIds.isEmpty() ? List.of()
                    : notices.findByEmployee_IdInOrderByLateDateDescCreatedAtDesc(employeeIds);
        }
        if ("TEAM_LEAD".equals(account.getRoleKey())) {
            if (employee.getTeam() == null) return List.of();
            var employeeIds = employees.findByTeam_IdIn(List.of(employee.getTeam().getId()))
                    .stream().map(Employee::getId).toList();
            return notices.findByEmployee_IdInOrderByLateDateDescCreatedAtDesc(employeeIds);
        }
        return notices.findByEmployee_IdInOrderByLateDateDescCreatedAtDesc(List.of(employee.getId()));
    }

    private NoticeResponse toResponse(AttendanceNotice notice) {
        Employee employee = notice.getEmployee();
        return new NoticeResponse(notice.getId(), notice.getLateDate(), employee.getId(),
                employee.getEmployeeNumber(), employee.getName(),
                employee.getDepartment().getName(),
                employee.getTeam() == null ? "" : employee.getTeam().getName(),
                notice.getScheduledTime(), notice.getActualTime(), notice.getReasonCategory(),
                notice.getReasonDetail(), notice.getRouteName(), notice.getRemarks(), notice.getCreatedAt());
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query.toLowerCase());
    }
}
