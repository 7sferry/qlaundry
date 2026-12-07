/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import type {SignedUploader, SignedUploadTicket} from './signedUpload';

export {putToSignedUrl} from './signedUpload';

export const AVATAR_SIZE = 256;
export const AVATAR_QUALITY = 0.8;
export const AVATAR_CONTENT_TYPE = 'image/webp';
export const AVATAR_MAX_BYTES = 200 * 1024;

export type AvatarUploadTicket = SignedUploadTicket;

export type AvatarConverter = (file: File) => Promise<Blob>;
export type AvatarUploader = SignedUploader;

export const toAvatarWebp: AvatarConverter = async (file) => {
	if (!file.type.startsWith('image/')) {
		throw new Error('Choose an image file.');
	}
	let bitmap: ImageBitmap;
	try {
		bitmap = await createImageBitmap(file);
	} catch {
		throw new Error('This image cannot be read. Try another file.');
	}
	const side = Math.min(bitmap.width, bitmap.height);
	const canvas = document.createElement('canvas');
	canvas.width = AVATAR_SIZE;
	canvas.height = AVATAR_SIZE;
	const context = canvas.getContext('2d');
	if (!context) {
		bitmap.close();
		throw new Error('This browser cannot process images.');
	}
	context.drawImage(bitmap, (bitmap.width - side) / 2, (bitmap.height - side) / 2, side, side, 0, 0, AVATAR_SIZE, AVATAR_SIZE);
	bitmap.close();
	const blob = await new Promise<Blob | null>((resolve) => canvas.toBlob(resolve, AVATAR_CONTENT_TYPE, AVATAR_QUALITY));
	if (!blob || blob.type !== AVATAR_CONTENT_TYPE) {
		throw new Error('This browser cannot save WebP images. Try Chrome, Edge or Firefox.');
	}
	return blob;
};
