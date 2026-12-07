/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import {useState} from 'react';
import {ImageOff} from 'lucide-react';

interface OrderPhotoImageProps {
	src: string | null;
	alt: string;
	className?: string;
}

export default function OrderPhotoImage({src, alt, className}: OrderPhotoImageProps) {
	const [failedSrc, setFailedSrc] = useState<string | null>(null);

	if (!src || failedSrc === src) {
		return (
				<span className={`photo-missing ${className ?? ''}`} title="This photo cannot be shown right now">
					<ImageOff size={18}/>
				</span>
		);
	}
	return <img className={className} src={src} alt={alt} onError={() => setFailedSrc(src)}/>;
}
