package com.decoration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.decoration.common.PageResult;
import com.decoration.dto.LoginRequest;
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
    @CacheEvict(value = "user", key = "#userId")
    public UserDTO updateUserRole(Long userId, Integer role) {
        User user = this.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        user.setRole(role);
        this.updateById(user);
        return convertToDTO(user);
    }

    @Override
    public PageResult<UserDTO> getUserList(Integer current, Integer size, Integer role) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getCreateTime);
        if (role != null) {
            wrapper.eq(User::getRole, role);
        }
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
        return dto;
    }
}
