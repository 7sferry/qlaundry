package com.ferry.notification.webservice.staffnotification.stream;

import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class StaffNotificationStreamController{
	private final StaffNotificationSseHub staffNotificationSseHub;

	@GetMapping(value = "/notification/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public SseEmitter stream(@AuthenticationPrincipal NotificationAuthPrincipal principal){
		return staffNotificationSseHub.subscribe(principal.tenantId(), principal.userId());
	}

}
