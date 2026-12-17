package jp.co.ansystem.attendance.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "TEAM_MST")
public class Team {
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "TEAM_ID", columnDefinition = "char(5)")
    private String id;

    @Column(name = "TEAM_NAME", nullable = false, length = 50)
    private String name;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "UNIT_NO", nullable = false, columnDefinition = "char(1)")
    private String unitNo;

    protected Team() {
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUnitNo() {
        return unitNo;
    }
}
