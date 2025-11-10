package inmuu.membermanagement.converter;

import inmuu.membermanagement.repository.StaffRepository;
import jakarta.transaction.Transactional;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;


@Component
@Order(100)
public class StaffPhoneHashBackfill implements ApplicationRunner {

    private final StaffRepository staffRepo;
    private final PhoneEncryptConverter converter;  // javax.crypto 복호화 로직 포함

    public StaffPhoneHashBackfill(StaffRepository staffRepo,
                                  PhoneEncryptConverter converter) {
        this.staffRepo    = staffRepo;
        this.converter    = converter;
    }


    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // 이미 할당한 해시값을 기억할 Set
        Set<String> assignedHashes = new HashSet<>();

        staffRepo.findAll().stream()
                .filter(s -> s.getPhoneHash() == null || s.getPhoneHash().isEmpty())
                .forEach(s -> {
                    String plain = converter.convertToEntityAttribute(s.getPhone());
                    String hash  = DigestUtils.sha256Hex(plain).toUpperCase();
                    // 이미 같은 해시를 한 번이라도 세팅했다면 스킵
                    if (assignedHashes.add(hash)) {
                        s.setPhoneHash(hash);
                    }
                    // 아니면 그냥 leave null 상태로 놔둡니다.
                });

        staffRepo.flush();
    }
}

