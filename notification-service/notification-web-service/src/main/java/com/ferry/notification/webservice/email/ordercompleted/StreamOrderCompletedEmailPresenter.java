package com.ferry.notification.webservice.email.ordercompleted;

import com.ferry.notification.core.email.ordercompleted.OrderCompletedEmailPresenter;
import com.ferry.notification.core.email.ordercompleted.OrderCompletedEmailResponse;
import com.ferry.notification.domain.EmailNotification;
import lombok.Getter;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
public class StreamOrderCompletedEmailPresenter implements OrderCompletedEmailPresenter{
	private EmailNotification notification;

	@Override
	public void present(OrderCompletedEmailResponse response){
		notification = response.notification();
	}
}
