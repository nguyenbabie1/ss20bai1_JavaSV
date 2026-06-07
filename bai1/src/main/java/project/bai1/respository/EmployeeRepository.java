package project.bai1.respository;

import org.springframework.data.jpa.repository.JpaRepository;
import project.bai1.entity.Employee;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee , Long> {
    Optional<Employee> findByUsername(String username);
}
