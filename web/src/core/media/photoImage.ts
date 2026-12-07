/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export const PHOTO_MAX_SIDE = 1024;
export const PHOTO_QUALITY = 0.75;
export const PHOTO_CONTENT_TYPE = 'image/webp';
export const PHOTO_MAX_BYTES = 400 * 1024;

export type PhotoConverter = (file: File) => Promise<Blob>;

export function fitWithin(width: number, height: number, maxSide: number): { width: number; height: number } {
	const scale = Math.min(1, maxSide / Math.max(width, height));
	return {
		width: Math.max(1, Math.round(width * scale)),
		height: Math.max(1, Math.round(height * scale)),
	};
}

export const toPhotoWebp: PhotoConverter = async (file) => {
	if (!file.type.startsWith('image/')) {
		throw new Error('Choose an image file.');
	}
	let bitmap: ImageBitmap;
	try {
		bitmap = await createImageBitmap(file);
	} catch {
		throw new Error('This image cannot be read. Try another file.');
	}
	const {width, height} = fitWithin(bitmap.width, bitmap.height, PHOTO_MAX_SIDE);
	const canvas = document.createElement('canvas');
	canvas.width = width;
	canvas.height = height;
	const context = canvas.getContext('2d');
	if (!context) {
		bitmap.close();
		throw new Error('This browser cannot process images.');
	}
	context.drawImage(bitmap, 0, 0, width, height);
	bitmap.close();
	const blob = await new Promise<Blob | null>((resolve) => canvas.toBlob(resolve, PHOTO_CONTENT_TYPE, PHOTO_QUALITY));
	if (!blob || blob.type !== PHOTO_CONTENT_TYPE) {
		throw new Error('This browser cannot save WebP images. Try Chrome, Edge or Firefox.');
	}
	return blob;
};
