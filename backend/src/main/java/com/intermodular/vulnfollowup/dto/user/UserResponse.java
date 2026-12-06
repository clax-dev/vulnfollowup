package com.intermodular.vulnfollowup.dto.user;

import com.intermodular.vulnfollowup.entity.RoleName;

public record UserResponse(
        Long id,
        String username,
        RoleName role // enum, igual que en LoginResponse: el cliente recibe ADMIN/ANALYST/VIEWER
) {
}
