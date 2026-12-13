package com.auth.auth.service;

import com.auth.auth.dto.AdminUserResponse;
import com.auth.auth.dto.CreateUserRequest;
import com.auth.auth.entity.Role;
import com.auth.auth.entity.Status;
import com.auth.auth.entity.User;
import com.auth.auth.repo.UserRepository;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Locale;

@Service
public class AdminService {
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;

    public AdminService(UserRepository repository, PasswordEncoder passwordEncoder, Validator validator) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
    }

    public Page<AdminUserResponse> listUsers(Role role, Status status, Pageable page) {
        Page<User> users;
        if (role != null && status != null) {
            users = repository.findAllByRoleAndStatus(role, status, page);
        } else if (role != null) {
            users = repository.findAllByRole(role, page);
        } else if (status != null) {
            users = repository.findAllByStatus(status, page);
        } else {
            users = repository.findAll(page);
        }
        return users.map(AdminUserResponse::from);
    }

    @Transactional
    public AdminUserResponse createUser(CreateUserRequest request, long adminId) {
        checkAdmin(adminId);
        User user = createAccount(request, request.role(), adminId);
        logger.info("Admin {} created user {} with role {}", adminId, user.getId(), user.getRole());
        return AdminUserResponse.from(user);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void bootstrapFirstAdmin(CreateUserRequest request) {
        if (repository.existsByRole(Role.ADMIN)) {
            return;
        }
        if (!validator.validate(request).isEmpty()) {
            throw new IllegalStateException("Invalid first admin settings");
        }

        User admin = createAccount(request, Role.ADMIN, null);
        logger.info("First admin created: {}", admin.getId());
    }

    private User createAccount(CreateUserRequest request, Role role, Long createdBy) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds 72 bytes");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(email);
        user.setPhone(request.phone());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setStatus(Status.ACTIVE);
        user.setCreatedBy(createdBy);

        try {
            return repository.saveAndFlush(user);
        } catch (DataIntegrityViolationException failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (cause instanceof SQLException sql
                        && (sql.getErrorCode() == 2601 || sql.getErrorCode() == 2627
                            || "23505".equals(sql.getSQLState()))) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists", failure);
                }
            }
            throw failure;
        }
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public AdminUserResponse changeRole(long userId, Role role, long adminId) {
        checkAdmin(adminId);
        User user = findUser(userId);
        Role oldRole = user.getRole();
        if (oldRole == role) {
            return AdminUserResponse.from(user);
        }

        checkLastAdmin(user);
        if (role == Role.ADMIN && user.getStatus() != Status.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Activate the account before promoting it to admin");
        }

        user.setRole(role);
        user.invalidateTokens();
        logger.info("Admin {} changed user {} role from {} to {}", adminId, userId, oldRole, role);
        return AdminUserResponse.from(user);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public AdminUserResponse changeStatus(long userId, Status status, long adminId) {
        checkAdmin(adminId);
        User user = findUser(userId);
        Status oldStatus = user.getStatus();
        if (oldStatus == status) {
            return AdminUserResponse.from(user);
        }

        checkLastAdmin(user);
        user.setStatus(status);
        user.invalidateTokens();
        logger.info("Admin {} changed user {} status from {} to {}", adminId, userId, oldStatus, status);
        return AdminUserResponse.from(user);
    }

    private User findUser(long userId) {
        return repository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private void checkAdmin(long adminId) {
        repository.findById(adminId)
            .filter(admin -> admin.getRole() == Role.ADMIN && admin.getStatus() == Status.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "An active admin is required"));
    }

    private void checkLastAdmin(User user) {
        if (user.getRole() == Role.ADMIN && user.getStatus() == Status.ACTIVE
                && repository.countByRoleAndStatus(Role.ADMIN, Status.ACTIVE) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "At least one active admin is required");
        }
    }
}
