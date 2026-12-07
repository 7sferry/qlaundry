package com.ferry.user.core.tenant.avatar.uploadurl;

import com.ferry.user.core.tools.UserValidation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record TenantAvatarUploadUrlRequest(@NotBlank String contentType, @NotNull Long contentLength) implements UserValidation{
}
