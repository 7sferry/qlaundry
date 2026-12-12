package com.ferry.analytics.gateway.export;

import com.ferry.analytics.core.tools.ExportStorage;
import com.ferry.analytics.domain.common.exception.ExportUnavailableException;
import com.ferry.analytics.domain.export.Export;
import com.ferry.analytics.domain.export.ExportDownload;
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
public class B2ExportStorage implements ExportStorage{
	private final S3Client s3Client;
	private final S3Presigner s3Presigner;
	private final String bucket;
	private final Duration downloadTtl;

	@Override
	public void upload(Export export, Path file){
		PutObjectRequest put = PutObjectRequest.builder()
				.bucket(bucket)
				.key(export.objectKey())
				.contentType(export.format().getContentType())
				.cacheControl("private, no-store")
				.build();
		try{
			s3Client.putObject(put, RequestBody.fromFile(file));
		}catch(RuntimeException e){
			throw new ExportUnavailableException(export.kind(), "Could not upload the " + export.kind().label(), e);
		}
	}

	@Override
	public ExportDownload presignDownload(Export export){
		try{
			PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(r -> r.signatureDuration(downloadTtl)
					.getObjectRequest(g -> g.bucket(bucket)
							.key(export.objectKey())
							.responseContentType(export.format().getContentType())
							.responseContentDisposition("attachment; filename=\"" + export.fileName() + '"')));
			return new ExportDownload(presigned.url().toString(), presigned.expiration());
		}catch(RuntimeException e){
			throw new ExportUnavailableException(export.kind(),
					"Could not sign the " + export.kind().label() + " download", e);
		}
	}
}
