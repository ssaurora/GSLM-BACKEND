package com.datascenecontainer.identityaccount.application;

public interface RegistrationService {
    RegistrationResult register(String email, String password);
}

