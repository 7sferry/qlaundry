package com.ferry.notification.webservice.staffnotification.read;

import com.ferry.notification.core.staffnotification.read.StaffNotificationReadRequest;
import com.ferry.notification.core.staffnotification.read.StaffNotificationReadUseCase;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class StaffNotificationReadController{
	private final StaffNotificationReadUseCase staffNotificationReadUseCase;

	@Transactional
	@PatchMapping("/notification/read")
	public ResponseEntity<?> read(@RequestBody StaffNotificationReadRequest request,
	                              @AuthenticationPrincipal NotificationAuthPrincipal principal){
		WebStaffNotificationReadPresenter presenter = new WebStaffNotificationReadPresenter();
		staffNotificationReadUseCase.execute(request, principal, presenter);
		return presenter.getResponseEntity();
	}

}
