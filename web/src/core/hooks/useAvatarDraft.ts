/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useEffect, useState} from 'react';

export type AvatarDraft =
		| {kind: 'keep'}
		| {kind: 'replace'; file: File; previewUrl: string}
		| {kind: 'remove'};

const KEEP: AvatarDraft = {kind: 'keep'};

export function useAvatarDraft() {
	const [draft, setDraft] = useState<AvatarDraft>(KEEP);
	const previewUrl = draft.kind === 'replace' ? draft.previewUrl : null;

	useEffect(() => {
		if (!previewUrl) return;
		return () => URL.revokeObjectURL(previewUrl);
	}, [previewUrl]);

	const previewSrc = (current?: string | null): string | null => {
		if (draft.kind === 'replace') return draft.previewUrl;
		if (draft.kind === 'remove') return null;
		return current ?? null;
	};

	return {
		draft,
		previewSrc,
		select: (file: File) => setDraft({kind: 'replace', file, previewUrl: URL.createObjectURL(file)}),
		remove: () => setDraft({kind: 'remove'}),
		reset: () => setDraft(KEEP),
	};
}
