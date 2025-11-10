package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.api.instructor.dto.PayCountDTO;
import inmuu.membermanagement.util.AccountEncryptUtil;
import inmuu.membermanagement.dto.CourseDTO;
import inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO;
import inmuu.membermanagement.dto.StaffDTO;
import inmuu.membermanagement.dto.StaffRegisterDTO;
import inmuu.membermanagement.entity.*;
import inmuu.membermanagement.enums.BankNameEnum;
import inmuu.membermanagement.enums.StaffRoleEnum;
import inmuu.membermanagement.enums.StaffStatusEnum;
import inmuu.membermanagement.repository.BranchRepository;
import inmuu.membermanagement.repository.ClassRepository;
import inmuu.membermanagement.repository.CourseRepository;
import inmuu.membermanagement.repository.StaffRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.YearMonth;
import java.util.List;

@Slf4j
@Service
public class StaffService {

    private final StaffRepository staffRepository;
    private final BranchRepository branchRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;
    private final ClassRepository classRepository;

    public StaffService(StaffRepository staffRepository, BranchRepository branchRepository, CourseRepository courseRepository, PasswordEncoder passwordEncoder, ClassRepository classRepository) {
        this.staffRepository = staffRepository;
        this.branchRepository = branchRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
        this.classRepository = classRepository;
    }

    //지점 목록 조회
    public List<Branch> getAllBranches(){
        return branchRepository.findAll();
    }

    //과목 목록 조회
    public List<CourseDTO> getAllCourses(){
        return courseRepository.findAllCoursesAsDTO();
    }

    //BrnachId로 staff 조회
    public List<StaffDTO> getStaffByBranch(Long branchId) {
        return staffRepository.findStaffDTOByBranch(branchId);
    }

    //강사등록 (회원가입)
    @Transactional
    public Staff registerStaff(StaffRegisterDTO dto) {

        // 1) 로그인ID 중복 검사
        if (staffRepository.existsByLoginId(dto.getLoginId())) {
            throw new IllegalArgumentException( dto.getLoginId() + "이미 사용 중인 로그인 ID입니다: ");
        }

        // SHA-256 해시 계산 (16진수)
        String phoneHash = calculatePhoneHash(dto.getPhone());
        if (staffRepository.existsByPhoneHash(phoneHash)) {
            throw new IllegalArgumentException("이미 등록된 전화번호입니다: " + dto.getPhone());
        }
//        if (staffRepository.existsByPhone(dto.getPhone())) {
//            throw new IllegalArgumentException( dto.getLoginId() + "이미 등록된 핸드폰 번호 입니다: ");
//        }

        //지점 & 과목 찾기
        Branch branch = branchRepository.findById(dto.getBranchId()).orElseThrow(() -> new IllegalArgumentException("존재하지 않는 지점입니다."));
        Course course = courseRepository.findById(dto.getCourseId()).orElseThrow(() -> new IllegalArgumentException("존재하지 않는 과목입니다."));

        //비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(dto.getPassword());

        // 강사 엔티티 생성
        Staff staff = Staff.builder()
                .loginId(dto.getLoginId())
                .staffName(dto.getStaffName())
                .staffBirth(dto.getStaffBirth())
                .phone(dto.getPhone())
                .phoneHash(phoneHash)
                .passwordHash(encodedPassword)
                .branch(branch)
                .course(course)
                .role(StaffRoleEnum.INSTRUCTOR)
                .staffStatus(StaffStatusEnum.ACTIVE)
                .baseRate(17000)
                .build();

        Staff saved = staffRepository.save(staff);

        // DB 저장
        return staffRepository.save(saved);
    }

    //년/월 파라미터 없는 기본호출(현재 월/년 기준)
    @Transactional(readOnly = true)
    public Page<InstructorManageListDTO> getInstructorList(Long branchId, String staffName ,Pageable pageable) {

        YearMonth now = YearMonth.now();

        int year = now.getYear();
        int month = now.getMonthValue();

        Page<InstructorManageListDTO> page = staffRepository.findAllStaffManagement(branchId, year, month, staffName ,pageable);

//        // 계좌번호 복호화 처리
        page.getContent().forEach(dto -> {
            String encrypted = dto.getAccountNumber();
            if (encrypted != null && !encrypted.isBlank()) {
                try {
                    if (isEncrypted(encrypted)) {
                        String decrypted = AccountEncryptUtil.decrypt(encrypted);
                        dto.setAccountNumber(decrypted);
                        log.info("복호화 성공: {}", decrypted);
                    } else {
                        dto.setAccountNumber(encrypted); // 이미 평문이면 그대로 사용
                    }
                } catch (Exception e) {
                    log.warn("❌ 계좌번호 복호화 실패: {}", encrypted, e);
                    dto.setAccountNumber("");
                }
            }
        });

        return page;
    }

    private boolean isEncrypted(String value) {
        // 예시: AES로 암호화된 문자열은 Base64이거나 길이 제한이 있음
        return value.length() > 20 && !value.matches("\\d{4,}"); // "123456" 같은 숫자만 구성된 값은 평문
    }

    @Transactional
    public void resetPasswordByAdmin(Long staffId, String newRawPassword) {

        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException("해당 강사를 찾을 수 없습니다."));

        //강사의 비밀번호만 변경할 수 있음
//        if(staff.getRole() != StaffRoleEnum.INSTRUCTOR) {
//            throw new IllegalStateException("강사의 비밀번호만 변경이 가능합니다.");
//        }

        String encodedPassword = passwordEncoder.encode(newRawPassword);
        staff.PasswordReset(encodedPassword);

        log.info("🔐 관리자에 의해 비밀번호 재설정: staffId={}, newPassword(HASHED)", staffId);

    }

    public String calculatePhoneHash(String phone) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(phone.getBytes(StandardCharsets.UTF_8));
            // 바이트 배열을 16진수 문자열로 변환
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 알고리즘을 찾을 수 없습니다.", e);
        }
    }

    /**
     * [운영자가 강사의 아이디를 삭제할 수 있다]
     *
     * 조건: 수강중인 학생이 없을때 삭제할 수 있다
     *
     * 예외: 본사직원의 계정은 삭제할 수 없음
     *
     * @param staffId
     */

    @Transactional
    public void deleteStaff(Long staffId){

        Staff staffEntity = staffRepository.findById(staffId)
                .orElseThrow(()-> new EntityNotFoundException("삭제하려는 CLASS가 없습니다"));

        if(staffEntity.isDeleted()){
            throw new IllegalArgumentException("이미 삭제된 강사입니다.");
        }

        if (staffEntity.getRole() == StaffRoleEnum.HEADOFFICE) {
            throw new IllegalStateException("본사 직원은 삭제할 수 없습니다.");
        }

        // 진행 중 클래스가 하나라도 있으면 삭제 차단
        boolean hasActiveClasses = classRepository.existsActiveClassByStaffId(staffId);

        if (hasActiveClasses) {
            throw new IllegalStateException("수강 중인 학생이 있어 강사를 삭제할 수 없습니다.");
        }

        //class 소프트 삭제 처리
        staffEntity.softDelete();

    }

    //강사로그인 > 시수 카운트 테이블
    @Transactional(readOnly = true)
    public PayCountDTO getInstructorPayCount (Long staffId){

        return staffRepository
                .getInstructorPayCountForCurrentMonth(staffId)
                .orElseThrow(()-> new IllegalArgumentException("해당 강사의 시수 데이터를 찾을 수 없습니다"));
    }

    public void updateBankInfo(Long staffId, BankNameEnum bankName, String accountNumber){
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new EntityNotFoundException("강사를 찾을 수 없습니다."));

            staff.updateBankName(bankName);
            staff.updateAccountNumber(accountNumber);
    }

}
