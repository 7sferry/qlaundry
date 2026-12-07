package com.ferry.order.core.order.attachment.uploadurl;

import com.ferry.order.domain.token.OrderAuthPrincipal;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderAttachmentUploadUrlUseCase{
	void execute(OrderAttachmentUploadUrlRequest request, OrderAuthPrincipal principal,
	             OrderAttachmentUploadUrlPresenter presenter);
}
