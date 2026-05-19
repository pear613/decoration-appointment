package com.decoration.dto;

import javax.validation.constraints.NotBlank;

public class LoginRequest {
    @NotBlank(message = "code不能为空")
    private String code;
    private String nickname;
    private String avatar;
    private String phone;
    private String password;
    private Long userId;
    private Integer testRole;
    private Long testUserId;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Integer getTestRole() { return testRole; }
    public void setTestRole(Integer testRole) { this.testRole = testRole; }
    public Long getTestUserId() { return testUserId; }
    public void setTestUserId(Long testUserId) { this.testUserId = testUserId; }
}
