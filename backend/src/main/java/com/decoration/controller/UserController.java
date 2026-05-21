package com.decoration.controller;

import com.decoration.common.PageResult;
import com.decoration.common.Result;
import com.decoration.dto.LoginRequest;
import com.decoration.dto.RegisterRequest;
import com.decoration.dto.UserDTO;
import com.decoration.service.UserService;
import com.decoration.service.impl.UserServiceImpl;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserServiceImpl userServiceImpl;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        UserDTO userDTO;
        
        if (request.getTestUserId() != null) {
            userDTO = userService.getUserInfo(request.getTestUserId());
            if (userDTO == null) {
                return Result.error(400, "用户不存在");
            }
            if (request.getTestRole() != null) {
                userService.updateUserRole(userDTO.getId(), request.getTestRole());
                userDTO = userService.getUserInfo(userDTO.getId());
            }
        } else {
            userDTO = userService.login(request);
            if (request.getTestRole() != null) {
                userService.updateUserRole(userDTO.getId(), request.getTestRole());
                userDTO = userService.getUserInfo(userDTO.getId());
            }
        }
        
        String token = userServiceImpl.generateToken(userDTO.getId(), userDTO.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("user", userDTO);
        data.put("token", token);
        return Result.success(data);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        UserDTO userDTO = userService.register(request);
        String token = userServiceImpl.generateToken(userDTO.getId(), userDTO.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("user", userDTO);
        data.put("token", token);
        return Result.success(data);
    }

    @GetMapping("/info")
    public Result<UserDTO> getUserInfo(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "无效的Token");
        }
        UserDTO userDTO = userService.getUserInfo(userId);
        return Result.success(userDTO);
    }

    @PutMapping("/info")
    public Result<UserDTO> updateUserInfo(HttpServletRequest request, @RequestBody UserDTO userDTO) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "无效的Token");
        }
        UserDTO result = userService.updateUserInfo(userId, userDTO);
        return Result.success(result);
    }

    @PostMapping("/admin")
    public Result<UserDTO> createUser(HttpServletRequest request, @RequestBody UserDTO userDTO) {
        Result<Void> auth = checkAdmin(request);
        if (auth != null) {
            return Result.error(auth.getCode(), auth.getMessage());
        }
        UserDTO result = userService.createUser(userDTO);
        return Result.success(result);
    }

    @PutMapping("/admin/{id}")
    public Result<UserDTO> updateUserByAdmin(HttpServletRequest request, @PathVariable Long id, @RequestBody UserDTO userDTO) {
        Result<Void> auth = checkAdmin(request);
        if (auth != null) {
            return Result.error(auth.getCode(), auth.getMessage());
        }
        UserDTO result = userService.updateUserByAdmin(id, userDTO);
        return Result.success(result);
    }

    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteUser(HttpServletRequest request, @PathVariable Long id) {
        Result<Void> auth = checkAdmin(request);
        if (auth != null) {
            return auth;
        }
        userService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/role")
    public Result<UserDTO> updateUserRole(HttpServletRequest request, @RequestBody Map<String, Object> params) {
        Long adminId = getUserId(request);
        if (adminId == null) {
            return Result.error(401, "无效的Token");
        }
        UserDTO admin = userService.getUserInfo(adminId);
        if (admin == null || admin.getRole() != 3) {
            return Result.error(403, "无权限，只有管理员可操作");
        }
        Long userId = Long.valueOf(params.get("userId").toString());
        Integer role = Integer.valueOf(params.get("role").toString());
        UserDTO result = userService.updateUserRole(userId, role);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<PageResult<UserDTO>> getUserList(HttpServletRequest request, 
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) String keyword) {
        Long adminId = getUserId(request);
        if (adminId == null) {
            return Result.error(401, "无效的Token");
        }
        UserDTO admin = userService.getUserInfo(adminId);
        if (admin == null || admin.getRole() != 3) {
            return Result.error(403, "无权限，只有管理员可操作");
        }
        PageResult<UserDTO> page = userService.getUserList(current, size, role, keyword);
        return Result.success(page);
    }

    @GetMapping("/login-options")
    public Result<PageResult<UserDTO>> getLoginOptions(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "100") Integer size) {
        PageResult<UserDTO> page = userService.getLoginOptions(current, size);
        return Result.success(page);
    }

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || token.isEmpty() || "undefined".equals(token) || "null".equals(token)) {
            return null;
        }
        
        try {
            if (userServiceImpl.validateToken(token)) {
                return userServiceImpl.getUserIdFromToken(token);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private Result<Void> checkAdmin(HttpServletRequest request) {
        Long adminId = getUserId(request);
        if (adminId == null) {
            return Result.error(401, "无效的Token");
        }
        UserDTO admin = userService.getUserInfo(adminId);
        if (admin == null || admin.getRole() != 3) {
            return Result.error(403, "无权限，只有管理员可操作");
        }
        return null;
    }
}
