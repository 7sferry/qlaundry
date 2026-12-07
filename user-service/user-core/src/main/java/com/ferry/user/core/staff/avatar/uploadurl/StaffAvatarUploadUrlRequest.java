package com.ferry.user.core.staff.avatar.uploadurl;

import com.ferry.user.core.tools.UserValidation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffAvatarUploadUrlRequest(@NotBlank String contentType, @NotNull Long contentLength) implements UserValidation{
}
