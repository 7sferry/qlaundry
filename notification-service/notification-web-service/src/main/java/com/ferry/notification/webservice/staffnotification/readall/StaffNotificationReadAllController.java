package com.ferry.notification.webservice.staffnotification.readall;

import com.ferry.notification.core.staffnotification.readall.StaffNotificationReadAllUseCase;
import com.ferry.notification.domain.token.NotificationAuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RestController;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestController
@RequiredArgsConstructor
public class StaffNotificationReadAllController{
	private final StaffNotificationReadAllUseCase staffNotificationReadAllUseCase;

	@Transactional
	@PatchMapping("/notification/readAll")
	public ResponseEntity<?> readAll(@AuthenticationPrincipal NotificationAuthPrincipal principal){
		WebStaffNotificationReadAllPresenter presenter = new WebStaffNotificationReadAllPresenter();
		staffNotificationReadAllUseCase.execute(principal, presenter);
		return presenter.getResponseEntity();
	}

}
