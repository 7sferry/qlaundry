package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.OrderExportStorage;
import com.ferry.analytics.domain.common.exception.OrderExportUnavailableException;
import com.ferry.analytics.domain.export.OrderExportDownload;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.nio.file.Path;
import java.time.Duration;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class B2OrderExportStorage implements OrderExportStorage{
	private static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

	private final S3Client s3Client;
	private final S3Presigner s3Presigner;
	private final String bucket;
	private final Duration downloadTtl;

	@Override
	public void upload(String objectKey, Path file){
		PutObjectRequest put = PutObjectRequest.builder()
				.bucket(bucket)
				.key(objectKey)
				.contentType(CONTENT_TYPE)
				.cacheControl("private, no-store")
				.build();
		try{
			s3Client.putObject(put, RequestBody.fromFile(file));
		}catch(RuntimeException e){
			throw new OrderExportUnavailableException("Could not upload the order export", e);
		}
	}

	@Override
	public OrderExportDownload presignDownload(String objectKey, String fileName){
		try{
			PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(r -> r.signatureDuration(downloadTtl)
					.getObjectRequest(g -> g.bucket(bucket)
							.key(objectKey)
							.responseContentType(CONTENT_TYPE)
							.responseContentDisposition("attachment; filename=\"" + fileName + '"')));
			return new OrderExportDownload(presigned.url().toString(), presigned.expiration());
		}catch(RuntimeException e){
			throw new OrderExportUnavailableException("Could not sign the order export download", e);
		}
	}
}
