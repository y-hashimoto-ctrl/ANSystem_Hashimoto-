package jp.co.ansystem.attendance.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jp.co.ansystem.attendance.api.ApiDtos.NoticeRequest;
import jp.co.ansystem.attendance.api.ApiDtos.NoticeResponse;
import jp.co.ansystem.attendance.service.NoticeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance-notices")
public class AttendanceController {
    private final NoticeService service;

    public AttendanceController(NoticeService service) {
        this.service = service;
    }

    @GetMapping
    public List<NoticeResponse> search(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String employee,
            @RequestParam(required = false) String route,
            @RequestParam(required = false) String reason) {
        return service.search(request, from, to, employee, route, reason);
    }

    @GetMapping("/{id}")
    public NoticeResponse get(HttpServletRequest request, @PathVariable long id) {
        return service.get(request, id);
    }

    @PostMapping
    public NoticeResponse create(HttpServletRequest request, @Valid @RequestBody NoticeRequest input) {
        return service.create(request, input);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            HttpServletRequest request,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) String employee,
            @RequestParam(required = false) String route,
            @RequestParam(required = false) String reason) {
        List<NoticeResponse> rows = service.search(request, from, to, employee, route, reason);
        StringBuilder csv = new StringBuilder("\uFEFF遅刻日,社員番号,氏名,所属,チーム,予定時刻,実際の時刻,理由,理由詳細,路線,備考,登録日時\r\n");
        for (NoticeResponse row : rows) {
            csv.append(String.join(",", List.of(
                    cell(row.lateDate().toString()), cell(row.employeeNumber()), cell(row.employeeName()),
                    cell(row.departmentName()), cell(row.teamName()), cell(row.scheduledTime().toString()),
                    cell(row.actualTime() == null ? "" : row.actualTime().toString()),
                    cell(row.reasonCategory()), cell(row.reasonDetail()), cell(row.routeName()),
                    cell(row.remarks()), cell(row.createdAt().toString())))).append("\r\n");
        }
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"attendance-notices.csv\"")
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String cell(String value) {
        String safe = value == null ? "" : value;
        if (safe.matches("^\\s*[=+\\-@].*")) safe = "'" + safe;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
