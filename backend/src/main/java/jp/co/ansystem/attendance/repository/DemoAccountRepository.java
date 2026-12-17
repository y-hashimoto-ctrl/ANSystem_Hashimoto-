package jp.co.ansystem.attendance.repository;

import jp.co.ansystem.attendance.domain.DemoAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DemoAccountRepository extends JpaRepository<DemoAccount, String> {
    Optional<DemoAccount> findByUserKey(String userKey);
    List<DemoAccount> findAllByOrderByUserKey();
}
