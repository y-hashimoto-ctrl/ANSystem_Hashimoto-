package jp.co.ansystem.attendance.repository;

import jp.co.ansystem.attendance.domain.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    List<Employee> findByTeam_IdIn(Collection<String> teamIds);
}
