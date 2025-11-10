package inmuu.membermanagement.converter;


import jakarta.annotation.PostConstruct;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Converter
public class PhoneEncryptConverter implements AttributeConverter<String,String> {

    private TextEncryptor encryptor; // Jasypt, AES 키 등 초기화

    // @Value 로 주입
    @Value("${encryption.password}")
    private String encryptionPassword;

    @Value("${encryption.salt}")
    private String encryptionSalt;

    @PostConstruct
    public void init() {
        log.info("🔑 encryptionPassword={}, salt={}", encryptionPassword, encryptionSalt);
        this.encryptor = Encryptors.text(encryptionPassword, encryptionSalt);
    }


    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        // 간단하게 “ENC:” 같은 접두사를 붙였다면
        // if (!dbData.startsWith("ENC:")) return dbData;
        try {
            return encryptor.decrypt(dbData);
        } catch (IllegalArgumentException ex) {
            // 복호화 실패(plain 텍스트) 시는 평문 그대로 반환
            return dbData;
        }
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }
        String encrypted = encryptor.encrypt(attribute);
        // 원한다면 접두사를 붙여서 표시 가능
        // return "ENC:" + encrypted;
        return encrypted;
    }
}


