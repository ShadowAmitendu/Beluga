package com.beluga.beluga.security;

import com.beluga.beluga.domain.entity.CourseProvider;
import com.beluga.beluga.domain.entity.Student;
import com.beluga.beluga.domain.entity.User;
import com.beluga.beluga.domain.enums.AccountStatus;
import com.beluga.beluga.domain.enums.ApprovalStatus;
import com.beluga.beluga.domain.enums.UserRole;
import com.beluga.beluga.exception.ApiException;
import com.beluga.beluga.repository.CourseProviderRepository;
import com.beluga.beluga.repository.StudentRepository;
import com.beluga.beluga.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CourseProviderRepository providerRepository;

    public User requireAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw ApiException.unauthorized("Authentication required.");
        }
        Long userId = Long.parseLong(jwt.getSubject());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.unauthorized("User account not found."));
        enforceActiveAccount(user);
        return user;
    }

    public void enforceActiveAccount(User user) {
        if (user.getStatus() == AccountStatus.KICKED) {
            throw ApiException.forbidden("ACCOUNT_KICKED", "Your account has been removed from the platform.");
        }
        if (user.getStatus() == AccountStatus.PENDING_REVIEW) {
            throw ApiException.forbidden("ACCOUNT_PENDING_REVIEW", "Your account is awaiting admin approval.");
        }
        if (user.getStatus() == AccountStatus.REJECTED) {
            throw ApiException.forbidden("ACCOUNT_REJECTED", "Your provider registration was rejected.");
        }
        if (user.getStatus() == AccountStatus.RESTRICTED) {
            throw ApiException.forbidden("ACCOUNT_RESTRICTED", "Your account is currently restricted.");
        }
    }

    public Student requireStudent() {
        User user = requireAuthenticatedUser();
        if (user.getRole() != UserRole.STUDENT) {
            throw ApiException.forbidden("FORBIDDEN_ROLE", "Student access required.");
        }
        return studentRepository.findById(user.getId())
                .orElseThrow(() -> ApiException.notFound("Student profile not found."));
    }

    public CourseProvider requireApprovedProvider() {
        User user = requireAuthenticatedUser();
        if (user.getRole() != UserRole.COURSE_PROVIDER) {
            throw ApiException.forbidden("FORBIDDEN_ROLE", "Course provider access required.");
        }
        CourseProvider provider = providerRepository.findById(user.getId())
                .orElseThrow(() -> ApiException.notFound("Provider profile not found."));
        if (provider.getApprovalStatus() == ApprovalStatus.PENDING_REVIEW) {
            throw ApiException.forbidden("ACCOUNT_PENDING_REVIEW", "Provider account is pending admin review.");
        }
        if (provider.getApprovalStatus() == ApprovalStatus.REJECTED) {
            throw ApiException.forbidden("ACCOUNT_REJECTED", "Provider account was rejected.");
        }
        return provider;
    }

    public User requireAdmin() {
        User user = requireAuthenticatedUser();
        if (user.getRole() != UserRole.ADMIN) {
            throw ApiException.forbidden("FORBIDDEN_ROLE", "Admin access required.");
        }
        return user;
    }
}
