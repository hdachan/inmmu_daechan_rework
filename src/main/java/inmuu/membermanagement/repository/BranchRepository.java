package inmuu.membermanagement.repository;

import inmuu.membermanagement.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {

    @Query("SELECT b FROM Branch b WHERE b.branchId = :branchId")
    Optional<Branch> findBranchById(@Param("branchId") Long branchId);

    @Query("SELECT b.branchId FROM Branch b")
    List<Long> findAllBranchIds();
}
