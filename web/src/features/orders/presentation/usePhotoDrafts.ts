/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useCallback, useEffect, useRef, useState} from 'react';

export interface PhotoDraft {
	id: string;
	file: File;
	previewUrl: string;
}

export function usePhotoDrafts(max: number) {
	const [drafts, setDrafts] = useState<PhotoDraft[]>([]);
	const previewUrls = useRef(new Set<string>());

	useEffect(() => {
		const tracked = previewUrls.current;
		return () => {
			tracked.forEach((url) => URL.revokeObjectURL(url));
			tracked.clear();
		};
	}, []);

	const add = useCallback((files: File[]): number => {
		const room = Math.max(0, max - drafts.length);
		const accepted = files.filter((file) => file.type.startsWith('image/')).slice(0, room);
		const created = accepted.map((file) => {
			const previewUrl = URL.createObjectURL(file);
			previewUrls.current.add(previewUrl);
			return {id: crypto.randomUUID(), file, previewUrl};
		});
		if (created.length > 0) setDrafts((prev) => [...prev, ...created]);
		return files.length - accepted.length;
	}, [max, drafts.length]);

	const remove = useCallback((id: string) => {
		setDrafts((prev) => {
			const removed = prev.find((draft) => draft.id === id);
			if (removed) {
				URL.revokeObjectURL(removed.previewUrl);
				previewUrls.current.delete(removed.previewUrl);
			}
			return prev.filter((draft) => draft.id !== id);
		});
	}, []);

	const reset = useCallback(() => {
		previewUrls.current.forEach((url) => URL.revokeObjectURL(url));
		previewUrls.current.clear();
		setDrafts([]);
	}, []);

	return {drafts, files: drafts.map((draft) => draft.file), add, remove, reset};
}
