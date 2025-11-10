package inmuu.membermanagement.service;

import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.enums.StaffRoleEnum;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails, Serializable {

    private static final long serialVersionUID = 1L;

    private final String loginId;
    private final String passwordHash;
    private final String role;
    private final Long staffId;
    private final Long branchId;

    public CustomUserDetails(Staff staff) {
        this.loginId = staff.getLoginId();
        this.passwordHash = staff.getPasswordHash();
        this.role = "ROLE_" + staff.getRole(); // ✅ ROLE_ 접두사 추가
        this.staffId = staff.getStaffId();
        this.branchId = staff.getBranch() != null ? staff.getBranch().getBranchId() : null;
    }

    public Long getStaffId() {
        return staffId; // ✅ SecurityContext에서 바로 staffId 가져올 수 있음
    }


    public Long getBranchId() {     // ✅ branchId Getter 추가
        return branchId;}


    // ▶ Role 문자열("ROLE_INSTRUCTOR" 등)을 StaffRoleEnum으로 바로 변환하는 편의 메서드
    public StaffRoleEnum getStaffRoleEnum() {
        // "ROLE_INSTRUCTOR" → "INSTRUCTOR" 부분만 잘라서 enum으로 변환
        String raw = this.role.replaceFirst("ROLE_", "");
        return StaffRoleEnum.valueOf(raw);
    }

    public boolean isHeadoffice() {
        return getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_HEADOFFICE"));
    }

    public boolean isBranchManager() {
        return getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_MANAGER"));
    }


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return loginId;
    }


    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}
