package inmuu.membermanagement;

import inmuu.membermanagement.converter.PhoneEncryptConverter;
import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.repository.StaffRepository;
import jakarta.transaction.Transactional;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

//@Component
@Profile("dev")   // 로컬 테스트용 프로파일일 때만 동작
public class PhoneHashOneOffTester implements ApplicationRunner {

    private final StaffRepository staffRepo;
    private final PhoneEncryptConverter converter;

    public PhoneHashOneOffTester(StaffRepository staffRepo,
                                 PhoneEncryptConverter converter) {
        this.staffRepo  = staffRepo;
        this.converter  = converter;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        Long testId = 1L;  // 여기에 테스트할 staff_id 하나만
        Staff staff = staffRepo.findById(testId)
                .orElseThrow(() -> new IllegalStateException("해당 ID 없음: " + testId));

        String encrypted = staff.getPhone();
        String plain     = converter.convertToEntityAttribute(encrypted);
        String hash      = DigestUtils.sha256Hex(plain).toUpperCase();

        System.out.println("▶▶ staff_id=" + testId);
        System.out.println("   암호문(phone) : " + encrypted);
        System.out.println("   복호화(plain): " + plain);
        System.out.println("   SHA-256 해시 : " + hash);

        // DB에 직접 덮어쓰려면 uncomment
        // staff.setPhoneHash(hash);
        // staffRepo.flush();
    }
}
