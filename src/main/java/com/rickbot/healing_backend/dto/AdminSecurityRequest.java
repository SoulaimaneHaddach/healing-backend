package com.rickbot.healing_backend.dto;

import java.util.Map;

public class AdminSecurityRequest {
    public Boolean twoFactorEnabled;
    public Boolean allowPasswordLogin;
    public Map<String, Object> extras;
}
