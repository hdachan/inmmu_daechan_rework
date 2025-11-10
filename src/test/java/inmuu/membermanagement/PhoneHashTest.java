package inmuu.membermanagement;

import inmuu.membermanagement.converter.PhoneEncryptConverter;
import org.apache.commons.codec.digest.DigestUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class PhoneHashTest {

    @Autowired
    private PhoneEncryptConverter converter;  // 앞서 만든 @Converter 빈

    @Test
    void testDecryptAndHash() {
        // 1) DB에서 꺼낸 암호화된 phone (예시)
        String encrypted = "4dfd47a3b44305782f8eadacc0a83428177b76dad928b38ff2d419c395ea61da";  // SELECT 했을 때 HEX가 아닌 Base64면, Base64 문자열
        // 만약 hex 문자열이라면, new String(Hex.decodeHex(encrypted)) 로 바이트 변환 후 converter.decrypt

        // 2) 복호화
        String plain = converter.convertToEntityAttribute(encrypted);
        System.out.println("평문 전화번호: " + plain);

        // 3) SHA-256 해시
        String hash = DigestUtils.sha256Hex(plain).toUpperCase();
        System.out.println("계산된 해시: " + hash);
    }
}
