/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

import React, {useState} from 'react';

interface AvatarImageProps {
	src?: string | null;
	alt: string;
	fallback: React.ReactNode;
}

export function AvatarImage({src, alt, fallback}: AvatarImageProps) {
	const [failedSrc, setFailedSrc] = useState<string | null>(null);
	if (!src || failedSrc === src) return <>{fallback}</>;
	return <img className="avatar-image" src={src} alt={alt} onError={() => setFailedSrc(src)}/>;
}
