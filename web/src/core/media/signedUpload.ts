/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

export interface SignedUploadTicket {
	objectKey: string;
	uploadUrl: string;
	headers: Record<string, string>;
	expiresAt: number;
}

export type SignedUploader = (ticket: SignedUploadTicket, image: Blob) => Promise<void>;

export const putToSignedUrl: SignedUploader = async (ticket, image) => {
	let response: Response;
	try {
		response = await fetch(ticket.uploadUrl, {method: 'PUT', headers: ticket.headers, body: image});
	} catch {
		throw new Error('Could not reach the photo storage. Check your connection and try again.');
	}
	if (!response.ok) {
		throw new Error(`Photo upload failed (${response.status}). Try again.`);
	}
};
