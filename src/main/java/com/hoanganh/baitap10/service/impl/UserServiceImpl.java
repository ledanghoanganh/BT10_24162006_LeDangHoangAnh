package com.hoanganh.baitap10.service.impl;

import java.util.Date;
import java.util.List;

import com.hoanganh.baitap10.dto.UserDTO;
import com.hoanganh.baitap10.entity.Role;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.mapper.UserMapper;
import com.hoanganh.baitap10.repository.RoleRepository;
import com.hoanganh.baitap10.repository.UserRepository;
import com.hoanganh.baitap10.service.IUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    private Role resolveRoleByRoleId(int roleid) {
        String roleName = switch (roleid) {
            case 1 -> "ROLE_ADMIN";
            case 2 -> "ROLE_MANAGER";
            default -> "ROLE_USER";
        };
        return roleRepo.findByNameIgnoreCase(roleName)
                .orElseGet(() -> roleRepo.save(new Role(roleName)));
    }

    @Override
    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        User user = userRepo.findByUsername(username.trim()).orElse(null);
        if (user == null) {
            return null;
        }

        String stored = user.getPassword();
        if (stored != null && (stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$"))) {
            return passwordEncoder.matches(password, stored) ? user : null;
        }
        if (password.equals(stored)) {
            user.setPassword(passwordEncoder.encode(password));
            return userRepo.save(user);
        }
        return null;
    }

    @Override
    public boolean register(String username, String password, String email, String fullname, String phone) {
        if (userRepo.existsByUsername(username) || userRepo.existsByEmail(email)) {
            return false;
        }
        User newUser = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .email(email)
                .fullname(fullname)
                .phone(phone)
                .roleid(5)
                .role(resolveRoleByRoleId(5))
                .status(0)
                .createddate(new Date())
                .build();
        userRepo.save(newUser);
        return true;
    }

    @Override
    public boolean activateUser(String username) {
        return userRepo.findByUsername(username).map(u -> {
            u.setStatus(1);
            userRepo.save(u);
            return true;
        }).orElse(false);
    }

    @Override
    public boolean updatePassword(String username, String newPassword) {
        return userRepo.findByUsername(username).map(u -> {
            u.setPassword(passwordEncoder.encode(newPassword));
            userRepo.save(u);
            return true;
        }).orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public User get(String username) {
        return userRepo.findByUsername(username).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(int id) {
        return userRepo.findById(id).orElse(null);
    }

    @Override
    public void insert(User user) {
        userRepo.save(user);
    }

    @Override
    public void update(User user) {
        userRepo.save(user);
    }

    @Override
    public void delete(int id) {
        userRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return userRepo.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> searchPaginated(String keyword, Pageable pageable) {
        return userRepo.searchPaginated(keyword, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return userRepo.count();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkExistEmail(String email) {
        return userRepo.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkExistUsername(String username) {
        return userRepo.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkExistEmailExceptUser(String email, int userId) {
        return userRepo.existsByEmailAndIdNot(email, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepo.findByEmail(email).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByUsernameOrEmail(String keyword) {
        return userRepo.findByUsernameOrEmail(keyword).orElse(null);
    }

    @Override
    public User updateProfile(int userId, String fullname, String phone, String avatar) {
        return userRepo.findById(userId).map(u -> {
            u.setFullname(fullname);
            u.setPhone(phone);
            if (avatar != null && !avatar.isBlank()) {
                u.setAvatar(avatar);
            }
            return userRepo.save(u);
        }).orElse(null);
    }

    @Override
    public User updateProfileWithEmail(int userId, String fullname, String phone, String newEmail, String avatar) {
        return userRepo.findById(userId).map(u -> {
            u.setFullname(fullname);
            u.setPhone(phone);
            u.setEmail(newEmail);
            if (avatar != null && !avatar.isBlank()) {
                u.setAvatar(avatar);
            }
            return userRepo.save(u);
        }).orElse(null);
    }

    @Override
    public User createByAdmin(String username, String password, String email, String fullname, String phone,
                              String avatar, int roleid, int status) {
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .email(email)
                .fullname(fullname)
                .phone(phone)
                .avatar(avatar)
                .roleid(roleid)
                .role(resolveRoleByRoleId(roleid))
                .status(status)
                .createddate(new Date())
                .build();
        return userRepo.save(user);
    }

    @Override
    public User updateByAdmin(int id, String fullname, String email, String phone, String newPassword,
                              String avatar, int roleid, int status) {
        return userRepo.findById(id).map(u -> {
            u.setFullname(fullname);
            u.setEmail(email);
            u.setPhone(phone);
            u.setRoleid(roleid);
            u.setRole(resolveRoleByRoleId(roleid));
            u.setStatus(status);
            if (newPassword != null && !newPassword.isBlank()) {
                u.setPassword(passwordEncoder.encode(newPassword));
            }
            if (avatar != null && !avatar.isBlank()) {
                u.setAvatar(avatar);
            }
            return userRepo.save(u);
        }).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO findUserDtoById(int id) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng #" + id));
        UserDTO dto = userMapper.toDto(user);
        dto.setProductCount(userRepo.countProductsByUserId(id));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> searchUsersDto(String keyword, Pageable pageable) {
        Page<User> page = (keyword != null && !keyword.isBlank())
                ? userRepo.searchPaginated(keyword.trim(), pageable)
                : userRepo.findAll(pageable);
        return page.map(u -> {
            UserDTO dto = userMapper.toDto(u);
            dto.setProductCount(userRepo.countProductsByUserId(u.getId()));
            return dto;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public long countProductsByUserId(int userId) {
        return userRepo.countProductsByUserId(userId);
    }
}
