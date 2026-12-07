package com.ferry.user.core.staff.avatar.confirm;

import com.ferry.user.core.tools.UserValidation;
import jakarta.validation.constraints.NotBlank;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record StaffAvatarConfirmRequest(@NotBlank String objectKey) implements UserValidation{
}
