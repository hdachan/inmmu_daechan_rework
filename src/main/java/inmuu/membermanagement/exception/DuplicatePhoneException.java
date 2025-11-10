package inmuu.membermanagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicatePhoneException  extends BusinessException{
    public DuplicatePhoneException(String phone) {
        super("DUPLICATE_PHONE", "이미 등록된 전화번호 입니다: " + phone);
    }
}
