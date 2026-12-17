package jp.co.ansystem.attendance.repository;

import jp.co.ansystem.attendance.domain.AttendanceNotice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AttendanceNoticeRepository extends JpaRepository<AttendanceNotice, Long> {
    List<AttendanceNotice> findByEmployee_IdInOrderByLateDateDescCreatedAtDesc(Collection<String> employeeIds);
    List<AttendanceNotice> findAllByOrderByLateDateDescCreatedAtDesc();
}
