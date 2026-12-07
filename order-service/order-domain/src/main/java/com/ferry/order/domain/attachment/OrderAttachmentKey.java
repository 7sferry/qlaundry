package com.ferry.order.domain.attachment;

import com.ferry.order.domain.common.exception.InvalidOrderAttachmentException;

import java.util.regex.Pattern;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public record OrderAttachmentKey(String value){
	public static final String FOLDER = "order/attachment/";
	private static final Pattern FILE_NAME = Pattern.compile("[0-9A-Za-z]{10,40}" + Pattern.quote(OrderAttachmentFile.EXTENSION));

	public OrderAttachmentKey{
		if(value == null || value.isBlank()){
			throw new InvalidOrderAttachmentException("Photo object key must not be blank");
		}
	}

	public static String folder(String tenantId){
		return FOLDER + tenantId + "/";
	}

	public static OrderAttachmentKey within(String folder, String value){
		if(value == null || !value.startsWith(folder) || !FILE_NAME.matcher(value.substring(folder.length())).matches()){
			throw new InvalidOrderAttachmentException("Photo object key does not belong to this tenant");
		}
		return new OrderAttachmentKey(value);
	}

}
