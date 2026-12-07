package com.ferry.order.core.order.attachment.uploadurl;

import com.ferry.order.core.tools.OrderAttachmentStorage;
import com.ferry.order.domain.attachment.OrderAttachmentFile;
import com.ferry.order.domain.attachment.OrderAttachmentKey;
import com.ferry.order.domain.attachment.OrderAttachmentUpload;
import com.ferry.order.domain.token.OrderAuthPrincipal;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class DefaultOrderAttachmentUploadUrlUseCase implements OrderAttachmentUploadUrlUseCase{
	private final OrderAttachmentStorage attachmentStorage;

	@Override
	public void execute(OrderAttachmentUploadUrlRequest request, OrderAuthPrincipal principal,
	                    OrderAttachmentUploadUrlPresenter presenter){
		request.validate();
		OrderAttachmentFile file = new OrderAttachmentFile(request.contentType(), request.contentLength());
		OrderAttachmentUpload upload = attachmentStorage.presignUpload(OrderAttachmentKey.folder(principal.tenantId()),
				file);
		presenter.present(new OrderAttachmentUploadUrlResponse(upload));
	}

}
