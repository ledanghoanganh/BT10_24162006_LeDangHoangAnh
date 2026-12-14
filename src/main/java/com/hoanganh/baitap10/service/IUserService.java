package com.hoanganh.baitap10.service;

import java.util.List;

import com.hoanganh.baitap10.dto.UserDTO;
import com.hoanganh.baitap10.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface IUserService {
    User login(String username, String password);
    User get(String username);
    User findById(int id);
    void insert(User user);
    void update(User user);
    void delete(int id);
    List<User> findAll();
    Page<User> findAll(Pageable pageable);
    Page<User> searchPaginated(String keyword, Pageable pageable);
    long count();
    boolean register(String username, String password, String email, String fullname, String phone);
    boolean checkExistEmail(String email);
    boolean checkExistUsername(String username);
    boolean checkExistEmailExceptUser(String email, int userId);
    User findByEmail(String email);
    User findByUsernameOrEmail(String keyword);
    boolean activateUser(String username);
    boolean updatePassword(String username, String newPassword);
    User updateProfile(int userId, String fullname, String phone, String avatar);
    User updateProfileWithEmail(int userId, String fullname, String phone, String newEmail, String avatar);
    User createByAdmin(String username, String password, String email, String fullname, String phone, String avatar, int roleid, int status);
    User updateByAdmin(int id, String fullname, String email, String phone, String newPassword, String avatar, int roleid, int status);
    UserDTO findUserDtoById(int id);
    Page<UserDTO> searchUsersDto(String keyword, Pageable pageable);
    long countProductsByUserId(int userId);
}