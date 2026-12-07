package com.ferry.order.webservice.order.attachment.uploadurl;

import com.ferry.order.core.order.attachment.uploadurl.OrderAttachmentUploadUrlRequest;
import com.ferry.order.core.order.attachment.uploadurl.OrderAttachmentUploadUrlUseCase;
import com.ferry.order.domain.token.OrderAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class OrderAttachmentUploadUrlController{
	private final OrderAttachmentUploadUrlUseCase orderAttachmentUploadUrlUseCase;

	@PostMapping("/order/attachment/uploadUrl")
	public ResponseEntity<?> uploadUrl(@RequestBody OrderAttachmentUploadUrlRequest request,
	                                   @AuthenticationPrincipal OrderAuthPrincipal principal){
		WebOrderAttachmentUploadUrlPresenter presenter = new WebOrderAttachmentUploadUrlPresenter();
		orderAttachmentUploadUrlUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}

}
