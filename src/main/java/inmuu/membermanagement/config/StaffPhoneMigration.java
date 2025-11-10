package inmuu.membermanagement.config;

import inmuu.membermanagement.converter.PhoneEncryptConverter;
import inmuu.membermanagement.repository.StaffRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
//@Component
@Order(100)
public class StaffPhoneMigration implements ApplicationRunner {
    private final StaffRepository staffRepo;
    private final PhoneEncryptConverter converter;

    public StaffPhoneMigration(StaffRepository staffRepo,
                               PhoneEncryptConverter converter) {
        this.staffRepo = staffRepo;
        this.converter  = converter;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        staffRepo.findAll().stream()
                .filter(s -> !isEncrypted(s.getPhone()))
                .forEach(s -> s.setPhone(converter.convertToDatabaseColumn(s.getPhone())));
        staffRepo.flush();
    }

    private boolean isEncrypted(String v) {
        return v != null && v.startsWith("ENC:");
    }
}

