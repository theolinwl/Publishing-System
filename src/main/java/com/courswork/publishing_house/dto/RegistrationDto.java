package com.courswork.publishing_house.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationDto {
    @Email(message = "Неверный Email")
    @NotBlank(message = "Email обязателен")
    private String email;

    @NotBlank(message = "ФИО обязательно")
    private String fullName;

    @NotBlank(message = "Пароль обязателен")
    @Size(min = 6, message = "Пароль должен быть минимум 6 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    private String confirmPassword;

    @NotBlank(message = "Роль обязательна")
    private String roleChoice;

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getRoleChoice() {
        return roleChoice;
    }

    public void setRoleChoice(String role) {
        this.roleChoice = role;
    }
}
