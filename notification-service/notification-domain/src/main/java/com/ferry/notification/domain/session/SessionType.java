package com.ferry.notification.domain.session;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
@RequiredArgsConstructor
public enum SessionType{
	STAFF((short) 1),
	CUSTOMER((short) 2),
	;

	private final short value;
}
