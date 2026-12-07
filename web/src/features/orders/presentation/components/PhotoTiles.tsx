/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useRef} from 'react';
import {ImagePlus, X} from 'lucide-react';
import type {PhotoDraft} from '../usePhotoDrafts';

interface PhotoTilesProps {
	photos: PhotoDraft[];
	max: number;
	disabled?: boolean;
	onAdd: (files: File[]) => void;
	onRemove: (id: string) => void;
}

export default function PhotoTiles({photos, max, disabled = false, onAdd, onRemove}: PhotoTilesProps) {
	const inputRef = useRef<HTMLInputElement>(null);

	const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
		const files = Array.from(e.target.files ?? []);
		e.target.value = '';
		if (files.length > 0) onAdd(files);
	};

	return (
			<div className="photo-tiles">
				{photos.map((photo, index) => (
						<div key={photo.id} className="photo-tile">
							<img src={photo.previewUrl} alt={`Photo ${index + 1}`}/>
							<button
									type="button"
									className="photo-tile__remove"
									aria-label={`Remove photo ${index + 1}`}
									disabled={disabled}
									onClick={() => onRemove(photo.id)}
							>
								<X size={14}/>
							</button>
						</div>
				))}
				{photos.length < max && (
						<button
								type="button"
								className="photo-tile photo-tile--add"
								disabled={disabled}
								onClick={() => inputRef.current?.click()}
						>
							<ImagePlus size={20}/>
							<span>Add photo</span>
						</button>
				)}
				<input
						ref={inputRef}
						type="file"
						accept="image/*"
						multiple={max - photos.length > 1}
						hidden
						onChange={handleChange}
				/>
			</div>
	);
}
