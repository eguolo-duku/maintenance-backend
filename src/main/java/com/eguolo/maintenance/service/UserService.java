package com.eguolo.maintenance.service;

import com.eguolo.maintenance.dto.response.PagedResponse;
import com.eguolo.maintenance.dto.response.UserResponse;
import com.eguolo.maintenance.entity.Role;
import com.eguolo.maintenance.entity.User;
import com.eguolo.maintenance.exception.BadRequestException;
import com.eguolo.maintenance.exception.ResourceNotFoundException;
import com.eguolo.maintenance.repository.UserRepository;
import com.eguolo.maintenance.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        return UserResponse.from(resolveCurrentUser());
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> listUsers(Role role, Pageable pageable) {
        var page = (role != null)
                ? userRepository.findByRole(role, pageable)
                : userRepository.findAll(pageable);
        return PagedResponse.from(page.map(UserResponse::from));
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return UserResponse.from(findById(id));
    }

    @Transactional
    public UserResponse toggleUserEnabled(Long id, boolean enabled) {
        User user = findById(id);
        user.setEnabled(enabled);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User", id);
        }
        userRepository.deleteById(id);
    }

    public User resolveCurrentUser() {
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new BadRequestException("Authenticated user no longer exists"));
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
