package jp.co.ansystem.attendance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "EMPLOYEE_MST")
public class Employee {
    @Id
    @Column(name = "EMP_ID", length = 10)
    private String id;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "EMP_NO", columnDefinition = "char(4)")
    private String employeeNumber;

    @Column(name = "EMP_LNAME", nullable = false, length = 10)
    private String lastName;

    @Column(name = "EMP_FNAME", nullable = false, length = 10)
    private String firstName;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "EMP_STATUS", nullable = false, columnDefinition = "char(1)")
    private String status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JdbcTypeCode(SqlTypes.CHAR)
    @JoinColumn(name = "DEPARTMENT_ID", nullable = false, columnDefinition = "char(1)")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.CHAR)
    @JoinColumn(name = "TEAM_ID", columnDefinition = "char(5)")
    private Team team;

    protected Employee() {
    }

    public String getId() {
        return id;
    }

    public String getEmployeeNumber() {
        return employeeNumber == null ? "" : employeeNumber.trim();
    }

    public String getName() {
        return lastName + " " + firstName;
    }

    public String getStatus() {
        return status;
    }

    public Department getDepartment() {
        return department;
    }

    public Team getTeam() {
        return team;
    }
}
