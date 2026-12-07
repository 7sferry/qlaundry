package com.ferry.order.gateway.storage;

import com.ferry.order.core.tools.OrderAttachmentStorage;
import com.ferry.order.domain.attachment.OrderAttachmentFile;
import com.ferry.order.domain.attachment.OrderAttachmentObject;
import com.ferry.order.domain.attachment.OrderAttachmentUpload;
import com.ferry.order.domain.common.exception.OrderAttachmentStorageException;
import com.ferry.utils.generator.IdGenerator;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public class B2OrderAttachmentStorage implements OrderAttachmentStorage{
	private static final Set<String> BROWSER_HEADERS = Set.of("host", "content-length");
	private final S3Client s3Client;
	private final S3Presigner s3Presigner;
	private final IdGenerator idGenerator;
	private final String bucket;
	private final Duration uploadTtl;
	private final Duration downloadTtl;
	private final String cacheControl;

	public B2OrderAttachmentStorage(S3Client s3Client, S3Presigner s3Presigner, IdGenerator idGenerator, String bucket,
	                                Duration uploadTtl, Duration downloadTtl){
		this.s3Client = s3Client;
		this.s3Presigner = s3Presigner;
		this.idGenerator = idGenerator;
		this.bucket = bucket;
		this.uploadTtl = uploadTtl;
		this.downloadTtl = downloadTtl;
		this.cacheControl = "private, max-age=" + downloadTtl.toSeconds();
	}

	@Override
	public OrderAttachmentUpload presignUpload(String folder, OrderAttachmentFile file){
		String objectKey = folder + idGenerator.generateId() + OrderAttachmentFile.EXTENSION;
		PutObjectRequest put = PutObjectRequest.builder()
				.bucket(bucket)
				.key(objectKey)
				.contentType(file.contentType())
				.contentLength(file.contentLength())
				.cacheControl(cacheControl)
				.build();
		try{
			PresignedPutObjectRequest presigned = s3Presigner.presignPutObject(r -> r.signatureDuration(uploadTtl)
					.putObjectRequest(put));
			Map<String, String> headers = new HashMap<>();
			presigned.signedHeaders().forEach((name, values) -> {
				if(!BROWSER_HEADERS.contains(name.toLowerCase())){
					headers.put(name, String.join(",", values));
				}
			});
			return new OrderAttachmentUpload(objectKey, presigned.url().toString(), headers, presigned.expiration());
		}catch(RuntimeException e){
			throw new OrderAttachmentStorageException("Failed to sign the photo upload", e);
		}
	}

	@Override
	public String presignDownload(String objectKey){
		try{
			return s3Presigner.presignGetObject(r -> r.signatureDuration(downloadTtl)
					.getObjectRequest(g -> g.bucket(bucket).key(objectKey))).url().toString();
		}catch(RuntimeException e){
			throw new OrderAttachmentStorageException("Failed to sign the photo download", e);
		}
	}

	@Override
	public Optional<OrderAttachmentObject> find(String objectKey){
		try{
			HeadObjectResponse head = s3Client.headObject(h -> h.bucket(bucket).key(objectKey));
			return Optional.of(new OrderAttachmentObject(head.contentType(), head.contentLength(), head.versionId()));
		}catch(NoSuchKeyException e){
			return Optional.empty();
		}catch(S3Exception e){
			if(e.statusCode() == 404){
				return Optional.empty();
			}
			throw new OrderAttachmentStorageException("Failed to read the photo upload", e);
		}catch(RuntimeException e){
			throw new OrderAttachmentStorageException("Failed to read the photo upload", e);
		}
	}

}
