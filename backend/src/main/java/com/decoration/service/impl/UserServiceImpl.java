package com.decoration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.decoration.common.PageResult;
import com.decoration.dto.LoginRequest;
import com.decoration.dto.RegisterRequest;
import com.decoration.dto.UserDTO;
import com.decoration.entity.User;
import com.decoration.mapper.UserMapper;
import com.decoration.service.UserService;
import com.decoration.util.JwtUtil;
import com.decoration.util.WeChatUtil;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final WeChatUtil weChatUtil;
    private final JwtUtil jwtUtil;

    public UserServiceImpl(WeChatUtil weChatUtil, JwtUtil jwtUtil) {
        this.weChatUtil = weChatUtil;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public UserDTO login(LoginRequest request) {
        if (request.getUserId() != null) {
            return loginByUserId(request);
        }

        if (StrUtil.isNotBlank(request.getPhone())) {
            return loginByPhone(request);
        }

        if (StrUtil.isBlank(request.getCode())) {
            throw new IllegalArgumentException("code不能为空");
        }

        String openid = weChatUtil.getOpenid(request.getCode());
        if (StrUtil.isBlank(openid)) {
            throw new IllegalArgumentException("微信登录失败");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        User user = this.getOne(wrapper);

        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname(request.getNickname() != null ? request.getNickname() : "微信用户");
            user.setAvatar(request.getAvatar());
            user.setRole(0);
            user.setStatus(1);
            this.save(user);
        }

        user = this.getById(user.getId());
        return convertToDTO(user);
    }

    @Override
    public UserDTO register(RegisterRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("注册信息不能为空");
        }
        if (StrUtil.isBlank(request.getNickname())) {
            throw new IllegalArgumentException("请输入昵称");
        }
        if (StrUtil.isBlank(request.getPhone())) {
            throw new IllegalArgumentException("请输入手机号");
        }
        if (StrUtil.isBlank(request.getPassword())) {
            throw new IllegalArgumentException("请输入密码");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, request.getPhone());
        if (this.count(wrapper) > 0) {
            throw new IllegalArgumentException("手机号已注册，请直接登录");
        }

        User user = new User();
        user.setOpenid("local_" + System.currentTimeMillis() + "_" + Math.round(Math.random() * 100000));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword());
        user.setAvatar(request.getAvatar());
        user.setRole(1);
        user.setStatus(1);
        this.save(user);
        return convertToDTO(user);
    }

    private UserDTO loginByUserId(LoginRequest request) {
        if (StrUtil.isBlank(request.getPassword())) {
            throw new IllegalArgumentException("请输入密码");
        }
        User user = this.getById(request.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (StrUtil.isBlank(user.getPassword()) || !request.getPassword().equals(user.getPassword())) {
            throw new IllegalArgumentException("密码错误");
        }
        if (StrUtil.isNotBlank(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StrUtil.isNotBlank(request.getAvatar())) {
            user.setAvatar(request.getAvatar());
        }
        if (StrUtil.isNotBlank(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        this.updateById(user);
        return convertToDTO(user);
    }

    private UserDTO loginByPhone(LoginRequest request) {
        if (StrUtil.isBlank(request.getPassword())) {
            throw new IllegalArgumentException("请输入密码");
        }
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, request.getPhone());
        User user = this.getOne(wrapper);
        if (user == null) {
            throw new IllegalArgumentException("账号不存在，请先注册");
        }
        if (StrUtil.isBlank(user.getPassword()) || !request.getPassword().equals(user.getPassword())) {
            throw new IllegalArgumentException("密码错误");
        }
        return convertToDTO(user);
    }

    private Integer normalizeRole(Integer role) {
        if (role == null) {
            return 1;
        }
        if (role == 2 || role == 3) {
            return role;
        }
        return 1;
    }

    @Override
    @Cacheable(value = "user", key = "#userId", unless = "#result == null or #result.id == null")
    public UserDTO getUserInfo(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return convertToDTO(user);
    }

    @Override
    @CacheEvict(value = "user", key = "#userId")
    public UserDTO updateUserInfo(Long userId, UserDTO userDTO) {
        User user = this.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        if (StrUtil.isNotBlank(userDTO.getNickname())) {
            user.setNickname(userDTO.getNickname());
        }
        if (StrUtil.isNotBlank(userDTO.getAvatar())) {
            user.setAvatar(userDTO.getAvatar());
        }
        if (StrUtil.isNotBlank(userDTO.getPhone())) {
            user.setPhone(userDTO.getPhone());
        }

        this.updateById(user);
        return convertToDTO(user);
    }

    @Override
    public UserDTO createUser(UserDTO userDTO) {
        if (userDTO == null) {
            throw new IllegalArgumentException("用户信息不能为空");
        }
        if (StrUtil.isBlank(userDTO.getNickname())) {
            throw new IllegalArgumentException("请输入用户昵称");
        }
        if (StrUtil.isNotBlank(userDTO.getPhone())) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getPhone, userDTO.getPhone());
            if (this.count(wrapper) > 0) {
                throw new IllegalArgumentException("手机号已存在");
            }
        }

        User user = new User();
        user.setOpenid(StrUtil.isNotBlank(userDTO.getOpenid()) ? userDTO.getOpenid() : "admin_" + System.currentTimeMillis());
        user.setNickname(userDTO.getNickname());
        user.setAvatar(userDTO.getAvatar());
        user.setPhone(userDTO.getPhone());
        user.setPassword(StrUtil.isNotBlank(userDTO.getPassword()) ? userDTO.getPassword() : "123456");
        user.setRole(normalizeRole(userDTO.getRole()));
        user.setStatus(userDTO.getStatus() == null ? 1 : userDTO.getStatus());
        this.save(user);
        return convertToDTO(user);
    }

    @Override
    @CacheEvict(value = "user", key = "#userId")
    public UserDTO updateUserByAdmin(Long userId, UserDTO userDTO) {
        User user = this.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (StrUtil.isNotBlank(userDTO.getNickname())) {
            user.setNickname(userDTO.getNickname());
        }
        if (StrUtil.isNotBlank(userDTO.getAvatar())) {
            user.setAvatar(userDTO.getAvatar());
        }
        if (StrUtil.isNotBlank(userDTO.getPhone())) {
            user.setPhone(userDTO.getPhone());
        }
        if (StrUtil.isNotBlank(userDTO.getPassword())) {
            user.setPassword(userDTO.getPassword());
        }
        if (userDTO.getRole() != null) {
            user.setRole(normalizeRole(userDTO.getRole()));
        }
        if (userDTO.getStatus() != null) {
            user.setStatus(userDTO.getStatus());
        }
        this.updateById(user);
        return convertToDTO(user);
    }

    @Override
    @CacheEvict(value = "user", key = "#userId")
    public UserDTO updateUserRole(Long userId, Integer role) {
        User user = this.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setRole(normalizeRole(role));
        this.updateById(user);
        return convertToDTO(user);
    }

    @Override
    @CacheEvict(value = "user", key = "#userId")
    public void deleteUser(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        this.removeById(userId);
    }

    @Override
    public PageResult<UserDTO> getUserList(Integer current, Integer size, Integer role, String keyword) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getCreateTime);
        if (role != null) {
            wrapper.eq(User::getRole, role);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(User::getNickname, keyword).or().like(User::getPhone, keyword));
        }
        IPage<User> pageResult = this.page(page, wrapper);
        List<UserDTO> records = pageResult.getRecords().stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
        return new PageResult<>(pageResult.getTotal(), records, pageResult.getCurrent(), pageResult.getSize());
    }

    @Override
    public PageResult<UserDTO> getLoginOptions(Integer current, Integer size) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(User::getPassword)
                .ne(User::getPassword, "")
                .and(w -> w.ne(User::getRole, 1).or().isNull(User::getNickname).or().ne(User::getNickname, "微信用户"))
                .orderByDesc(User::getCreateTime);
        IPage<User> pageResult = this.page(page, wrapper);
        List<UserDTO> records = pageResult.getRecords().stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
        return new PageResult<>(pageResult.getTotal(), records, pageResult.getCurrent(), pageResult.getSize());
    }

    public String generateToken(Long userId, Integer role) {
        return jwtUtil.generateToken(userId, role);
    }

    public Long getUserIdFromToken(String token) {
        return jwtUtil.getUserIdFromToken(token);
    }

    public Integer getUserRoleFromToken(String token) {
        return jwtUtil.getUserRoleFromToken(token);
    }

    public boolean validateToken(String token) {
        return jwtUtil.validateToken(token);
    }

    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        BeanUtil.copyProperties(user, dto);
        dto.setPassword(null);
        return dto;
    }
}
