package jp.co.ansystem.attendance.repository;

import jp.co.ansystem.attendance.domain.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, String> {
    List<Team> findByUnitNo(String unitNo);
}
