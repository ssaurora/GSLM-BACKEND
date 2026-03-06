package com.datascenecontainer.identityaccount.application;

public interface PasswordResetService {
    void sendCode(String email);
    String validateCode(String email, String code);
    void resetPassword(String resetToken, String email, String newPassword);
}

