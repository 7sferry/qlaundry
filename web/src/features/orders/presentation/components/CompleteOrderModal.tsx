/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {Button, Modal, useToast} from '@/core/ui';
import type {Order} from '../../domain/Order';
import {usePhotoDrafts} from '../usePhotoDrafts';
import PhotoTiles from './PhotoTiles';

interface CompleteOrderModalProps {
	order: Order;
	submitting: boolean;
	onClose: () => void;
	onConfirm: (proof: File | null) => void;
}

export default function CompleteOrderModal({order, submitting, onClose, onConfirm}: CompleteOrderModalProps) {
	const photos = usePhotoDrafts(1);
	const toast = useToast();

	const handleAdd = (files: File[]) => {
		if (photos.add(files) > 0) toast.error('Some files were skipped. The proof takes one image.');
	};

	return (
			<Modal open onClose={() => !submitting && onClose()} title="Complete order" subtitle={order.orderNumber}
			       size="sm">
				<p className="photo-field__label">Proof photo <span className="muted">(optional)</span></p>
				<PhotoTiles photos={photos.drafts} max={1} disabled={submitting} onAdd={handleAdd}
				            onRemove={photos.remove}/>
				<div className="row" style={{gap: 8, justifyContent: 'flex-end', marginTop: 16}}>
					<Button type="button" variant="ghost" disabled={submitting} onClick={onClose}>Back</Button>
					<Button type="button" disabled={submitting} onClick={() => onConfirm(photos.files[0] ?? null)}>
						{submitting ? 'Completing…' : 'Complete order'}
					</Button>
				</div>
			</Modal>
	);
}
