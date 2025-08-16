package com.crm_backend.crm.security;

import com.crm_backend.crm.user.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class CurrentUser {
    public static User get() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return (a!=null && a.getPrincipal() instanceof User u) ? u : null;
    }
}

