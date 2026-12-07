/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useRef} from 'react';
import {Button} from './Button';
import {AvatarImage} from './AvatarImage';

interface AvatarPickerProps {
	src?: string | null;
	alt: string;
	fallback: React.ReactNode;
	shape?: 'circle' | 'rounded';
	busy: boolean;
	onSelect: (file: File) => void;
	onRemove: () => void;
}

export function AvatarPicker({src, alt, fallback, shape = 'circle', busy, onSelect, onRemove}: AvatarPickerProps) {
	const inputRef = useRef<HTMLInputElement>(null);

	const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
		const file = e.target.files?.[0];
		e.target.value = '';
		if (file) onSelect(file);
	};

	return (
			<div className="avatar-picker">
				<span className={`avatar-picker__preview avatar-picker__preview--${shape}`}>
					<AvatarImage src={src} alt={alt} fallback={fallback}/>
				</span>
				<div className="avatar-picker__actions">
					<input ref={inputRef} type="file" accept="image/*" hidden onChange={handleChange}/>
					<Button type="button" variant="ghost" disabled={busy} onClick={() => inputRef.current?.click()}>
						{busy ? 'Saving…' : 'Change photo'}
					</Button>
					{src && (
							<Button type="button" variant="danger" disabled={busy} onClick={onRemove}>Remove</Button>
					)}
				</div>
			</div>
	);
}
