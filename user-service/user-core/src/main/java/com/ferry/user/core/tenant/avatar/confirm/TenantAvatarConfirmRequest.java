package com.ferry.user.core.tenant.avatar.confirm;

import com.ferry.user.core.tools.UserValidation;
import jakarta.validation.constraints.NotBlank;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record TenantAvatarConfirmRequest(@NotBlank String objectKey) implements UserValidation{
}
