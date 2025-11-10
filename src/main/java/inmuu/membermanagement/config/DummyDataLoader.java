//package inmuu.membermanagement.config;
//
//import inmuu.membermanagement.entity.Branch;
//import inmuu.membermanagement.entity.Course;
//import inmuu.membermanagement.entity.Staff;
//import inmuu.membermanagement.enums.StaffRoleEnum;
//import inmuu.membermanagement.enums.StaffStatusEnum;
//import inmuu.membermanagement.repository.BranchRepository;
//import inmuu.membermanagement.repository.CourseRepository;
//import inmuu.membermanagement.repository.StaffRepository;
//import inmuu.membermanagement.repository.UserRepository;
//import jakarta.transaction.Transactional;
//import jakarta.xml.bind.DatatypeConverter;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
//import java.nio.charset.StandardCharsets;
//import java.security.MessageDigest;
//import java.security.NoSuchAlgorithmException;
//import java.time.LocalDate;
//
//@Component
//public class DummyDataLoader implements CommandLineRunner {
//
//    private final UserRepository userRepository;
//    private final BranchRepository branchRepository;
//    private final StaffRepository staffRepository;
//    private final CourseRepository courseRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    public DummyDataLoader(UserRepository userRepository,
//                           BranchRepository branchRepository,
//                           StaffRepository staffRepository,
//                           CourseRepository courseRepository,
//                           PasswordEncoder passwordEncoder) {
//        this.userRepository = userRepository;
//        this.branchRepository = branchRepository;
//        this.staffRepository = staffRepository;
//        this.courseRepository = courseRepository;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    @Override
//    @Transactional
//    public void run(String... args) throws Exception {
//
//        // 1) 지점과 과목 필수 조회
//        Branch branch = branchRepository.findById(2L)
//                .orElseThrow(() -> new RuntimeException("지점(branchId=2)이 존재하지 않습니다."));
//        Course course = courseRepository.findById(1L)
//                .orElseThrow(() -> new RuntimeException("과목(courseId=1)이 존재하지 않습니다."));
//
//        // 2) 비밀번호 암호화 (비밀번호: 1234)
//        String rawPassword = "1234";
//        String encodedPassword = passwordEncoder.encode(rawPassword);
//
//        // 3) 운영자 스태프 생성
//        Staff staff = Staff.builder()
//                .loginId("test0728")
//                .staffName("test0728")
//                .staffBirth(LocalDate.of(1996, 7, 13))
//                .phone("01152525252")
//                .phoneHash(calculatePhoneHash("01152525252"))
//                .passwordHash(encodedPassword)
//                .branch(branch)
//                .course(course)
//                .role(StaffRoleEnum.HEADOFFICE)
//                .staffStatus(StaffStatusEnum.ACTIVE)
//                .baseRate(17000)
//                .joinAt(LocalDate.now())
//                .build();
//
//        staffRepository.save(staff);
//
//        System.out.println("HEADOFFICE 계정 생성 완료 (loginId = test0728, pw = 1234)");
//    }
//
//    private String calculatePhoneHash(String phone) {
//        try {
//            MessageDigest digest = MessageDigest.getInstance("SHA-256");
//            byte[] hashBytes = digest.digest(phone.getBytes(StandardCharsets.UTF_8));
//            return DatatypeConverter.printHexBinary(hashBytes).toLowerCase();
//        } catch (NoSuchAlgorithmException e) {
//            throw new RuntimeException("SHA-256 해시 계산 실패", e);
//        }
//    }
//}