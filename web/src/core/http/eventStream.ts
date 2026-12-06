/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {env} from '@/core/config/env';
import {getAccessToken, isAccessTokenExpired} from '@/core/auth/tokenStore';
import {refreshAccessToken} from '@/core/auth/refreshAccessToken';
import {HttpError} from '@/core/http/HttpError';

export interface ServerSentEvent {
	event: string;
	data: string;
}

export interface EventStreamHandlers {
	onOpen?: () => void;
	onEvent: (event: ServerSentEvent) => void;
}

const DEFAULT_EVENT = 'message';

async function resolveAccessToken(): Promise<string | null> {
	const token = getAccessToken();
	if (token && !isAccessTokenExpired(token)) return token;
	return refreshAccessToken();
}

function parseFrame(frame: string): ServerSentEvent | null {
	let event = DEFAULT_EVENT;
	const data: string[] = [];
	for (const line of frame.split('\n')) {
		if (line === '' || line.startsWith(':')) continue;
		const colon = line.indexOf(':');
		const field = colon === -1 ? line : line.slice(0, colon);
		const value = colon === -1 ? '' : line.slice(colon + 1).replace(/^ /, '');
		if (field === 'event') event = value;
		else if (field === 'data') data.push(value);
	}
	return data.length === 0 ? null : {event, data: data.join('\n')};
}

async function connect(path: string, signal: AbortSignal, isRetry: boolean): Promise<NonNullable<Response['body']>> {
	const token = await resolveAccessToken();
	const headers: Record<string, string> = {Accept: 'text/event-stream'};
	if (token) headers.Authorization = `Bearer ${token}`;
	const response = await fetch(`${env.apiBaseUrl}${path}`, {headers, credentials: 'include', cache: 'no-store', signal});
	if (response.status === 401 && !isRetry) {
		const renewed = await refreshAccessToken();
		if (renewed) return connect(path, signal, true);
	}
	if (!response.ok || !response.body) {
		throw new HttpError(response.status, `Event stream failed (${response.status}).`);
	}
	return response.body;
}

export async function openEventStream(path: string, handlers: EventStreamHandlers, signal: AbortSignal): Promise<void> {
	const body = await connect(path, signal, false);
	handlers.onOpen?.();
	const reader = body.pipeThrough(new TextDecoderStream()).getReader();
	let buffer = '';
	for (;;) {
		const {value, done} = await reader.read();
		if (done) return;
		buffer += value.replace(/\r\n?/g, '\n');
		let boundary = buffer.indexOf('\n\n');
		while (boundary !== -1) {
			const event = parseFrame(buffer.slice(0, boundary));
			buffer = buffer.slice(boundary + 2);
			if (event) handlers.onEvent(event);
			boundary = buffer.indexOf('\n\n');
		}
	}
}
