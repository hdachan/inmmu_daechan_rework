package inmuu.membermanagement.service;

import inmuu.membermanagement.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import inmuu.membermanagement.entity.Branch;


import java.util.NoSuchElementException;

@Service
public class BranchService {

    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public String getBranchName(Long branchId) {
        return branchRepository.findBranchById(branchId)
                .map(Branch::getBranchName)
                .orElseThrow(() -> new NoSuchElementException("해당 ID의 지점이 없습니다: " + branchId));
    }
}
