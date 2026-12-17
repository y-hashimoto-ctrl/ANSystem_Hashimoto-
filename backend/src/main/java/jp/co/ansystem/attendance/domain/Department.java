package jp.co.ansystem.attendance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "DEPARTMENT_MST")
public class Department {
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "DEPARTMENT_ID", columnDefinition = "char(1)")
    private String id;

    @Column(name = "DEPARTMENT_NAME", nullable = false, length = 20)
    private String name;

    protected Department() {
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
