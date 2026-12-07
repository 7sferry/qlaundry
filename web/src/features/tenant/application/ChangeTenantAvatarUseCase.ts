/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {
	AVATAR_CONTENT_TYPE,
	AVATAR_MAX_BYTES,
	type AvatarConverter,
	type AvatarUploader,
	putToSignedUrl,
	toAvatarWebp,
} from '@/core/media/avatarImage';
import type {TenantRepository} from '../domain/TenantRepository';

export class ChangeTenantAvatarUseCase {
	private readonly repository: TenantRepository;
	private readonly convert: AvatarConverter;
	private readonly upload: AvatarUploader;

	constructor(repository: TenantRepository, convert: AvatarConverter = toAvatarWebp, upload: AvatarUploader = putToSignedUrl) {
		this.repository = repository;
		this.convert = convert;
		this.upload = upload;
	}

	async execute(file: File): Promise<string> {
		const image = await this.convert(file);
		if (image.size > AVATAR_MAX_BYTES) {
			throw new Error('The logo is still too large after resizing. Try another image.');
		}
		const ticket = await this.repository.requestAvatarUpload(AVATAR_CONTENT_TYPE, image.size);
		await this.upload(ticket, image);
		return this.repository.confirmAvatar(ticket.objectKey);
	}
}
