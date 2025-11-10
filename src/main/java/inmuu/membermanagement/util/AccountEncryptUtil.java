package inmuu.membermanagement.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class AccountEncryptUtil {

    private static final String SECRET_KEY = "aesEncryptionKey"; // 16바이트
    private static final String INIT_VECTOR = "encryptionIntVec"; // 16바이트

    public static String decrypt(String encrypted) {
        if (encrypted == null || encrypted.isBlank()) return null;
        try {

            Base64.Decoder decoder = Base64.getDecoder();
            byte[] decoded = decoder.decode(encrypted);

            IvParameterSpec iv = new IvParameterSpec(INIT_VECTOR.getBytes());
            SecretKeySpec skeySpec = new SecretKeySpec(SECRET_KEY.getBytes(), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);

            byte[] original = cipher.doFinal(decoded);
            return new String(original, StandardCharsets.UTF_8);

        } catch (IllegalArgumentException e) {
            System.err.println("❌ Base64 디코딩 실패: 유효하지 않은 암호문일 수 있음 → 값: " + encrypted);
            return null;
        } catch (Exception e) {
            throw new IllegalStateException("계좌번호 복호화 실패", e);
        }
    }

}
