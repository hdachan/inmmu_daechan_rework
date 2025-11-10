package inmuu.membermanagement.dto;

import inmuu.membermanagement.enums.ClassDurationEnum;
import inmuu.membermanagement.enums.ClassStatusEnum;
import inmuu.membermanagement.enums.CourseEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserAttendListDTO {
    private String username;
    private String phone;
    private String secondPhone;

    private CourseEnum courseName;

    private Long classId;
    private ClassStatusEnum classStatus;
    private LocalDate startAt;
    private String classMemo;
    private ClassDurationEnum classDuration;
    private ClassStatusEnum status;

    private int balance;
    private long totalClassCount;
    private String round;
}
