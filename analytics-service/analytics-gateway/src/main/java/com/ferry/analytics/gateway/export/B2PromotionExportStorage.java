package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.PromotionExportStorage;
import com.ferry.analytics.domain.common.exception.PromotionExportUnavailableException;
import com.ferry.analytics.domain.export.PromotionExportDownload;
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
public class B2PromotionExportStorage implements PromotionExportStorage{
	private final S3Client s3Client;
	private final S3Presigner s3Presigner;
	private final String bucket;
	private final Duration downloadTtl;

	@Override
	public void upload(String objectKey, Path file, String contentType){
		PutObjectRequest put = PutObjectRequest.builder()
				.bucket(bucket)
				.key(objectKey)
				.contentType(contentType)
				.cacheControl("private, no-store")
				.build();
		try{
			s3Client.putObject(put, RequestBody.fromFile(file));
		}catch(RuntimeException e){
			throw new PromotionExportUnavailableException("Could not upload the promotion export", e);
		}
	}

	@Override
	public PromotionExportDownload presignDownload(String objectKey, String fileName, String contentType){
		try{
			PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(r -> r.signatureDuration(downloadTtl)
					.getObjectRequest(g -> g.bucket(bucket)
							.key(objectKey)
							.responseContentType(contentType)
							.responseContentDisposition("attachment; filename=\"" + fileName + '"')));
			return new PromotionExportDownload(presigned.url().toString(), presigned.expiration());
		}catch(RuntimeException e){
			throw new PromotionExportUnavailableException("Could not sign the promotion export download", e);
		}
	}
}
