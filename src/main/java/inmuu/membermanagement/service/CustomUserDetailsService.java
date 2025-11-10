package inmuu.membermanagement.service;

import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.repository.StaffRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final StaffRepository staffRepository;

    public CustomUserDetailsService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        Staff staff = staffRepository.findByLoginId(loginId)
                .orElseThrow(() -> {
                    logger.warn("🚨 사용자 없음: " + loginId);
                    return new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + loginId);
                });

        logger.info("🔍 로그인 시도 ): " + staff.getStaffName());

        return new CustomUserDetails(staff);
    }
}

