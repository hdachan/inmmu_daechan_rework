package inmuu.membermanagement.service;


import inmuu.membermanagement.controller.api.instructor.dto.AttendanceRequestDTO;
import inmuu.membermanagement.controller.api.management.classes.dto.ClassRegisterDTO;
import inmuu.membermanagement.dto.UserRegisterDTO;
import inmuu.membermanagement.entity.ClassEntity;
import inmuu.membermanagement.entity.User;
import inmuu.membermanagement.enums.AttendanceStatusEnum;
import inmuu.membermanagement.enums.ClassDurationEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final UserService  userService;
    private final ClassService classService;
    private final AttendanceService attendanceService;

    @Transactional
    public User registerClassOneDayAndAttend(UserRegisterDTO dto){

        User user = userService.registerUser(dto);


        ClassRegisterDTO classRegisterDTO = new ClassRegisterDTO(user.getUserId(),dto.getTrialCourse(),dto.getOneDayStaff(),dto.getBranchId(), ClassDurationEnum.ONEDAY,dto.getPayMethod());
        ClassEntity classEntity = classService.registerClass(classRegisterDTO);

        classService.registerSessionAndPayHistory(
                classEntity.getClassId(),
                1,
                dto.getPayMethod(),
                LocalDate.now()
        );

        AttendanceRequestDTO attendanceReq = new AttendanceRequestDTO();
        attendanceReq.setClassId(classEntity.getClassId());
        attendanceReq.setStatus(AttendanceStatusEnum.ATTENDANCE);

        // round 는 서비스가 자동 계산하므로 넘어가지 않아도 됩니다
        attendanceService.MarkAttendance(attendanceReq);

        return user;
    }

}
