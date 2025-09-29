package sar.hrservice.job.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sar.hrservice.job.model.Employer;
import sar.hrservice.job.model.Role;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployerRepository extends JpaRepository<Employer, UUID> {
    Optional<Employer> findByEmail(String email);
    @Query("SELECT e FROM Employer e JOIN FETCH e.company WHERE e.username = :username")
    Optional<Employer> findByUsername(@Param("username") String username);
    Optional<Employer> findByUsernameOrEmail(String username, String email);
    List<Employer> findByCompany_CompanyId(UUID companyId);
    List<Employer> findByRole(Role role);  
    List<Employer> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);

}
