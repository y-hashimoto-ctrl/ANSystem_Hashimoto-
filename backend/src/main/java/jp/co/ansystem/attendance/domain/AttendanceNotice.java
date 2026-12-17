package jp.co.ansystem.attendance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "ATTENDANCE_NOTICE")
public class AttendanceNotice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "NOTICE_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "EMP_ID", nullable = false)
    private Employee employee;

    @Column(name = "LATE_DATE", nullable = false)
    private LocalDate lateDate;

    @Column(name = "SCHEDULED_TIME", nullable = false)
    private LocalTime scheduledTime;

    @Column(name = "ACTUAL_TIME")
    private LocalTime actualTime;

    @Column(name = "REASON_CATEGORY", nullable = false, length = 30)
    private String reasonCategory;

    @Column(name = "REASON_DETAIL", length = 500)
    private String reasonDetail;

    @Column(name = "ROUTE_NAME", length = 100)
    private String routeName;

    @Column(name = "REMARKS", length = 500)
    private String remarks;

    @Column(name = "CREATED_AT", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private OffsetDateTime updatedAt;

    protected AttendanceNotice() {
    }

    public AttendanceNotice(Employee employee, LocalDate lateDate, LocalTime scheduledTime,
                            LocalTime actualTime, String reasonCategory, String reasonDetail,
                            String routeName, String remarks) {
        this.employee = employee;
        this.lateDate = lateDate;
        this.scheduledTime = scheduledTime;
        this.actualTime = actualTime;
        this.reasonCategory = reasonCategory;
        this.reasonDetail = reasonDetail;
        this.routeName = routeName;
        this.remarks = remarks;
        this.createdAt = OffsetDateTime.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    void updateTimestamp() {
        updatedAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public Employee getEmployee() { return employee; }
    public LocalDate getLateDate() { return lateDate; }
    public LocalTime getScheduledTime() { return scheduledTime; }
    public LocalTime getActualTime() { return actualTime; }
    public String getReasonCategory() { return reasonCategory; }
    public String getReasonDetail() { return reasonDetail; }
    public String getRouteName() { return routeName; }
    public String getRemarks() { return remarks; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
