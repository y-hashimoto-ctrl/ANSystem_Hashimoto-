package jp.co.ansystem.attendance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "DEMO_ACCOUNT")
public class DemoAccount {
    @Id
    @Column(name = "USER_KEY", length = 30)
    private String userKey;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "EMP_ID", nullable = false, unique = true)
    private Employee employee;

    @Column(name = "ROLE_KEY", nullable = false, length = 30)
    private String roleKey;

    protected DemoAccount() {
    }

    public String getUserKey() {
        return userKey;
    }

    public Employee getEmployee() {
        return employee;
    }

    public String getRoleKey() {
        return roleKey;
    }
}
