package com.ferry.order.core.order.attachment.uploadurl;

import com.ferry.order.core.tools.OrderValidation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderAttachmentUploadUrlRequest(@NotBlank String contentType, @NotNull Long contentLength) implements OrderValidation{
}
