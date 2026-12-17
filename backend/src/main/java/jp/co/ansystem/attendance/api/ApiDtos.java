package jp.co.ansystem.attendance.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record DemoUser(String userKey, String label) {}
    public record DemoLoginRequest(@NotBlank String userKey) {}
    public record UserResponse(String employeeId, String employeeNumber, String name, String roleKey) {}
    public record NoticeRequest(
            @NotNull @PastOrPresent LocalDate lateDate,
            @NotNull LocalTime scheduledTime,
            LocalTime actualTime,
            @NotBlank @Size(max = 30) String reasonCategory,
            @Size(max = 500) String reasonDetail,
            @Size(max = 100) String routeName,
            @Size(max = 500) String remarks
    ) {}
    public record NoticeResponse(
            long id,
            LocalDate lateDate,
            String employeeId,
            String employeeNumber,
            String employeeName,
            String departmentName,
            String teamName,
            LocalTime scheduledTime,
            LocalTime actualTime,
            String reasonCategory,
            String reasonDetail,
            String routeName,
            String remarks,
            OffsetDateTime createdAt
    ) {}
}
