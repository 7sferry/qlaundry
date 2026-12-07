/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useEffect} from 'react';
import {ChevronLeft, ChevronRight} from 'lucide-react';
import {Modal} from '@/core/ui';
import type {OrderAttachment} from '../../domain/Order';
import {ORDER_ATTACHMENT_TYPE_LABELS} from '../../domain/Order';
import OrderPhotoImage from './OrderPhotoImage';

interface PhotoLightboxProps {
	photos: OrderAttachment[];
	index: number | null;
	onClose: () => void;
	onNavigate: (index: number) => void;
}

export default function PhotoLightbox({photos, index, onClose, onNavigate}: PhotoLightboxProps) {
	const count = photos.length;
	const open = index !== null && index >= 0 && index < count;

	useEffect(() => {
		if (!open || index === null || count < 2) return;
		const current = index;
		const handler = (e: KeyboardEvent) => {
			if (e.key === 'ArrowLeft') onNavigate((current - 1 + count) % count);
			if (e.key === 'ArrowRight') onNavigate((current + 1) % count);
		};
		document.addEventListener('keydown', handler);
		return () => document.removeEventListener('keydown', handler);
	}, [open, index, count, onNavigate]);

	if (!open || index === null) return null;
	const photo = photos[index];
	const label = ORDER_ATTACHMENT_TYPE_LABELS[photo.type];

	return (
			<Modal open onClose={onClose} title={label} subtitle={`${index + 1} of ${count}`} size="lg">
				<div className="photo-lightbox">
					{count > 1 && (
							<button type="button" className="photo-lightbox__nav photo-lightbox__nav--prev"
							        aria-label="Previous photo" onClick={() => onNavigate((index - 1 + count) % count)}>
								<ChevronLeft size={20}/>
							</button>
					)}
					<OrderPhotoImage key={photo.id} className="photo-lightbox__image" src={photo.url} alt={label}/>
					{count > 1 && (
							<button type="button" className="photo-lightbox__nav photo-lightbox__nav--next"
							        aria-label="Next photo" onClick={() => onNavigate((index + 1) % count)}>
								<ChevronRight size={20}/>
							</button>
					)}
				</div>
			</Modal>
	);
}
