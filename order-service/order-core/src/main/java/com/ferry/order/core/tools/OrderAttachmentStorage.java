package com.ferry.order.core.tools;

import com.ferry.order.domain.attachment.OrderAttachmentFile;
import com.ferry.order.domain.attachment.OrderAttachmentObject;
import com.ferry.order.domain.attachment.OrderAttachmentUpload;

import java.util.Optional;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderAttachmentStorage{
	OrderAttachmentUpload presignUpload(String folder, OrderAttachmentFile file);

	String presignDownload(String objectKey);

	Optional<OrderAttachmentObject> find(String objectKey);
}
