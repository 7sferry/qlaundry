package com.ferry.user.gateway.storage;

import com.ferry.user.core.tools.AvatarStorage;
import com.ferry.user.domain.avatar.AvatarFile;
import com.ferry.user.domain.avatar.AvatarObject;
import com.ferry.user.domain.avatar.AvatarUpload;
import com.ferry.user.domain.common.exception.AvatarStorageException;
import com.ferry.utils.cache.CacheHandler;
import com.ferry.utils.generator.IdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Slf4j
public class B2AvatarStorage implements AvatarStorage{
	private static final String DOWNLOAD_URL_KEY = "user:avatar:url:";
	private static final Set<String> BROWSER_HEADERS = Set.of("host", "content-length");
	private final S3Client s3Client;
	private final S3Presigner s3Presigner;
	private final CacheHandler cacheHandler;
	private final IdGenerator idGenerator;
	private final String bucket;
	private final Duration uploadTtl;
	private final Duration downloadTtl;
	private final Duration downloadCacheTtl;
	private final String cacheControl;

	public B2AvatarStorage(S3Client s3Client, S3Presigner s3Presigner, CacheHandler cacheHandler,
	                       IdGenerator idGenerator, String bucket, Duration uploadTtl, Duration downloadTtl){
		this.s3Client = s3Client;
		this.s3Presigner = s3Presigner;
		this.cacheHandler = cacheHandler;
		this.idGenerator = idGenerator;
		this.bucket = bucket;
		this.uploadTtl = uploadTtl;
		this.downloadTtl = downloadTtl;
		this.downloadCacheTtl = downloadTtl.multipliedBy(23).dividedBy(24);
		this.cacheControl = "private, max-age=" + downloadTtl.toSeconds();
	}

	@Override
	public AvatarUpload presignUpload(String folder, AvatarFile file){
		String objectKey = folder + idGenerator.generateId() + AvatarFile.EXTENSION;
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
			String url = presigned.url().toString();
			Instant expiration = presigned.expiration();
			return new AvatarUpload(objectKey, url, headers, expiration);
		}catch(SdkException e){
			throw new AvatarStorageException("Failed to sign the avatar upload", e);
		}
	}

	@Override
	public String presignDownload(String objectKey){
		Optional<String> cached = readCachedUrl(objectKey);
		if(cached.isPresent()){
			return cached.get();
		}
		try{
			String url = s3Presigner.presignGetObject(r -> r.signatureDuration(downloadTtl)
					.getObjectRequest(g -> g.bucket(bucket).key(objectKey))).url().toString();
			cacheUrl(objectKey, url);
			return url;
		}catch(SdkException e){
			throw new AvatarStorageException("Failed to sign the avatar download", e);
		}
	}

	@Override
	public Optional<AvatarObject> find(String objectKey){
		try{
			HeadObjectResponse head = s3Client.headObject(h -> h.bucket(bucket).key(objectKey));
			return Optional.of(new AvatarObject(head.contentType(), head.contentLength(), head.versionId()));
		}catch(NoSuchKeyException e){
			return Optional.empty();
		}catch(S3Exception e){
			if(e.statusCode() == 404){
				return Optional.empty();
			}
			throw new AvatarStorageException("Failed to read the avatar upload", e);
		}catch(SdkException e){
			throw new AvatarStorageException("Failed to read the avatar upload", e);
		}
	}

	@Override
	public void delete(String objectKey, String versionId){
		if(TransactionSynchronizationManager.isSynchronizationActive()){
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){
				@Override
				public void afterCommit(){
					deleteNow(objectKey, versionId);
				}
			});
			return;
		}
		deleteNow(objectKey, versionId);
	}

	private void deleteNow(String objectKey, String versionId){
		evictCachedUrl(objectKey);
		try{
			s3Client.deleteObject(d -> {
				d.bucket(bucket).key(objectKey);
				if(versionId != null){
					d.versionId(versionId);
				}
			});
			log.info("Deleted avatar object {}", objectKey);
		}catch(SdkException e){
			log.atWarn().setCause(e).log(() -> "Failed to delete avatar object " + objectKey);
		}
	}

	private Optional<String> readCachedUrl(String objectKey){
		try{
			return cacheHandler.get(DOWNLOAD_URL_KEY + objectKey);
		}catch(RuntimeException e){
			log.atWarn().setCause(e).log(() -> "Failed to read the cached avatar url for " + objectKey);
			return Optional.empty();
		}
	}

	private void cacheUrl(String objectKey, String url){
		try{
			cacheHandler.set(DOWNLOAD_URL_KEY + objectKey, url, downloadCacheTtl);
		}catch(RuntimeException e){
			log.atWarn().setCause(e).log(() -> "Failed to cache the avatar url for " + objectKey);
		}
	}

	private void evictCachedUrl(String objectKey){
		try{
			cacheHandler.delete(DOWNLOAD_URL_KEY + objectKey);
		}catch(RuntimeException e){
			log.atWarn().setCause(e).log(() -> "Failed to evict the cached avatar url for " + objectKey);
		}
	}

}
