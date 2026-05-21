package com.decoration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.decoration.common.PageResult;
import com.decoration.dto.LoginRequest;
import com.decoration.dto.RegisterRequest;
import com.decoration.dto.UserDTO;
import com.decoration.entity.User;

public interface UserService extends IService<User> {
    UserDTO login(LoginRequest request);
    UserDTO register(RegisterRequest request);
    UserDTO getUserInfo(Long userId);
    UserDTO updateUserInfo(Long userId, UserDTO userDTO);
    UserDTO createUser(UserDTO userDTO);
    UserDTO updateUserByAdmin(Long userId, UserDTO userDTO);
    UserDTO updateUserRole(Long userId, Integer role);
    void deleteUser(Long userId);
    PageResult<UserDTO> getUserList(Integer current, Integer size, Integer role, String keyword);
    PageResult<UserDTO> getLoginOptions(Integer current, Integer size);
}
