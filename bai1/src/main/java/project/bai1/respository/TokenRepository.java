package project.bai1.respository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.bai1.entity.Token;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token , Long> {
    Optional<Token> findByTokenValue(String tokenValue);

    List<Token> findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(Long employeeId);
}
