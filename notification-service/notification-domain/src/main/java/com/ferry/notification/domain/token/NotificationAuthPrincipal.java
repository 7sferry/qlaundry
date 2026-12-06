package com.ferry.notification.domain.token;

import com.ferry.notification.domain.session.SessionType;
import com.ferry.notification.domain.staff.StaffRole;
import lombok.Builder;

import java.time.ZoneId;
import java.time.ZoneOffset;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Builder(toBuilder = true)
public record NotificationAuthPrincipal(
	String userId,
	String username,
	String fullName,
	String tenantName,
	String tenantId,
	ZoneId timeZone,
	SessionType sessionType,
	StaffRole role){

	public NotificationAuthPrincipal{
		timeZone = timeZone == null ? ZoneOffset.UTC : timeZone;
	}

}
