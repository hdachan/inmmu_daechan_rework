package inmuu.membermanagement.repository;

import inmuu.membermanagement.controller.api.management.classes.dto.PayHistoryDTO;
import inmuu.membermanagement.entity.PayHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PayHistoryRepository extends JpaRepository<PayHistory, Long> {


        @Query("""
        SELECT new inmuu.membermanagement.controller.api.management.classes.dto.PayHistoryDTO(
            p.count,
            p.payDate,
            p.payStatus,
            p.payMethod,
            p.payRefundDetail
            ) 
        FROM PayHistory p
        WHERE p.classEntity.classId = :classId
        ORDER BY p.payDate DESC
    """)
        List<PayHistoryDTO> findPayHistoryByClassId(@Param("classId") Long classId);


}
