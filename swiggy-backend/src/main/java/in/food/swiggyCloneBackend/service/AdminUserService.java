package in.food.swiggyCloneBackend.service;

import in.food.swiggyCloneBackend.dto.AdminUserResponse;
import in.food.swiggyCloneBackend.dto.PageResponse;

import in.food.swiggyCloneBackend.entity.User;
import in.food.swiggyCloneBackend.enums.AccountStatus;

import in.food.swiggyCloneBackend.exception.ResourceNotFoundException;
import in.food.swiggyCloneBackend.repository.UserRepository;
import in.food.swiggyCloneBackend.util.PaginationUtils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    // GET ALL USERS
    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> getUsers(
            String search,
            AccountStatus status,
            Integer page,
            Integer size) {

        Pageable pageable =
                PaginationUtils.createPageable(page, size);

        pageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "userId")
        );

        String keyword = search == null
                ? ""
                : search.trim();

        Page<User> users = userRepository.searchUsers(
                status,
                keyword,
                pageable
        );

        return PageResponse.from(
                users.map(this::toResponse)
        );
    }

    // BLOCK USER
    @Transactional
    public AdminUserResponse blockUser(Long userId) {

        User user = findUser(userId);

        user.setStatus(AccountStatus.BLOCKED);

        return toResponse(
                userRepository.saveAndFlush(user)
        );
    }

    // UNBLOCK USER
    @Transactional
    public AdminUserResponse unblockUser(Long userId) {

        User user = findUser(userId);

        user.setStatus(AccountStatus.ACTIVE);

        return toResponse(
                userRepository.saveAndFlush(user)
        );
    }

    // FIND USER
    private User findUser(Long userId) {

        return userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );
    }

    // ENTITY TO DTO
    private AdminUserResponse toResponse(User user) {

        return new AdminUserResponse(

                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.isPhoneVerified(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}