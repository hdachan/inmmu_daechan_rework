package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.api.instructor.dto.AttendanceRequestDTO;
import inmuu.membermanagement.controller.api.management.classes.dto.ClassRegisterDTO;
import inmuu.membermanagement.dto.TrialListDTO;
import inmuu.membermanagement.dto.UserListModalDTO;
import inmuu.membermanagement.dto.UserRegisterDTO;
import inmuu.membermanagement.dto.UserUpdateDTO;
import inmuu.membermanagement.entity.*;
import inmuu.membermanagement.enums.AttendanceStatusEnum;
import inmuu.membermanagement.enums.RegStatusEnum;
import inmuu.membermanagement.exception.DuplicatePhoneException;
import inmuu.membermanagement.exception.ResourceNotFoundException;
import inmuu.membermanagement.projection.UserListProjection;
import inmuu.membermanagement.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final StaffRepository staffRepository;
    private final CourseRepository courseRepository;
    private final ClassRepository classRepository;


    //회원 등록
    @Transactional
    public User registerUser(UserRegisterDTO dto){

        log.info("회원 등록 서비스 호출 - 이름: {}, 지점ID: {}", dto.getUsername(), dto.getBranchId());
        Branch branch = branchRepository.getReferenceById(dto.getBranchId());

        Staff trialStaff = (dto.getTrialStaff() != null) ?
                staffRepository.getReferenceById(dto.getTrialStaff()) : null;

        Course trialCourse = courseRepository.findByCourseName(dto.getTrialCourse())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course", dto.getTrialCourse()));

        if (userRepository.existsByPhone(dto.getPhone())) {
            throw new DuplicatePhoneException(dto.getPhone());
        }

        User user = User.builder()

                .branch(branch)
                .regStatus(RegStatusEnum.NOT_REG)
                .username(dto.getUsername())
                .birth(dto.getBirth())
                .phone(dto.getPhone())
                .userRefer(dto.getUserRefer())
                .userReferDetail(dto.getUserReferDetail())
                .secondPhone(dto.getSecondPhone())
                .location(dto.getLocation())
                .locationDetail(dto.getLocationDetail())
                .joinAt(LocalDate.now())
                .aligo(false)
                .isTexted(false)
                .trialStaff(trialStaff)
                .trialCourse(trialCourse)
                .trialMemo(dto.getTrialMemo())
                .build();

            return userRepository.save(user);
    }

    //회원 목록 조회
    public Page<UserListProjection> getUserList(Long branchId, int page, String searchTerm, Long courseId, Long staffId) {

        PageRequest pageRequest = PageRequest.of(page, 50, Sort.by(Sort.Direction.DESC, "joinAt"));

        return userRepository.findFilteredUsers(branchId, searchTerm,
                (courseId != null && courseId > 0) ? courseId : null,  // courseId가 0 이하이면 NULL로 변환
                (staffId != null && staffId > 0) ? staffId : null,  // staffId도 동일 처리
                pageRequest);
    }

    @Transactional
    public void updateAligoStatus(Long userId, boolean aligo){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저를 찾을 수 없습니다. ID :" + userId));

        user.markAligo(aligo);

        //userRepository.save(user);

    }

    @Transactional
    public void updateIsTextedStatus(Long userId, boolean isTexted){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저를 찾을 수 없습니다. ID :" + userId));

        user.markTexted(isTexted);
    }

    @Transactional
    public UserListModalDTO getModalUserList(Long userId){

        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("해당 회원을 찾을 수 없습니다" + userId));

        return new UserListModalDTO(user.getUsername(), user.getPhone(), user.getSecondPhone(), user.getTrialStaff().getStaffId(), user.getTrialMemo(), user.getJoinAt());
    }

    @Transactional
    public void updateUser(Long userId, UserUpdateDTO updateDTO) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 회원을 찾을 수 없습니다. ID: " + userId));

        Staff staff = null;

        if (updateDTO.getTrialStaffId() != null) {
            staff = staffRepository.findById(updateDTO.getTrialStaffId())
                    .orElseThrow(() -> new IllegalArgumentException("해당 강사를 찾을 수 없습니다. ID: " + updateDTO.getTrialStaffId()));
        }

        user.updateUserInfo(updateDTO.getUsername(),updateDTO.getPhone(), updateDTO.getSecondPhone(), staff, updateDTO.getTrialMemo(), updateDTO.getTrialAt());
    }


    public User getUserById(Long userId){
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("회원을 찾을 수 없습니다. ID: " + userId));
    }


    public List<TrialListDTO> getTrialListForMonth(Long staffId, int year, int month) {
        return userRepository.findTrialUsersByStaffAndMonth(staffId, year, month);
    }


    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findUserEvenIfDeleted(userId)
                .orElseThrow(() -> new EntityNotFoundException("회원이 존재하지 않습니다."));

        if (user.getDeletedAt() != null) {
            throw new IllegalStateException("이미 삭제된 회원입니다.");
        }

        // 운영 중 클래스가 하나라도 있으면 삭제 금지
        if (classRepository.existsActiveClassByUserId(userId)) {
            throw new IllegalStateException("클래스가 존재하는 회원은 삭제할 수 없습니다.");
        }

        user.softDelete();
    }


}
