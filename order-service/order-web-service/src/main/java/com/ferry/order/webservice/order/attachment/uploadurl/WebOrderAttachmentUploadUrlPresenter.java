package com.ferry.order.webservice.order.attachment.uploadurl;

import com.ferry.order.core.order.attachment.uploadurl.OrderAttachmentUploadUrlPresenter;
import com.ferry.order.core.order.attachment.uploadurl.OrderAttachmentUploadUrlResponse;
import com.ferry.order.domain.attachment.OrderAttachmentUpload;
import lombok.Getter;
import org.springframework.http.ResponseEntity;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class WebOrderAttachmentUploadUrlPresenter implements OrderAttachmentUploadUrlPresenter{
	private ResponseEntity<OrderAttachmentUploadUrlRestResponse> responseEntity;

	@Override
	public void present(OrderAttachmentUploadUrlResponse response){
		OrderAttachmentUpload upload = response.upload();
		responseEntity = ResponseEntity.ok(new OrderAttachmentUploadUrlRestResponse(upload.objectKey(), upload.url(),
				upload.headers(), upload.expiresAt().toEpochMilli()));
	}

}
