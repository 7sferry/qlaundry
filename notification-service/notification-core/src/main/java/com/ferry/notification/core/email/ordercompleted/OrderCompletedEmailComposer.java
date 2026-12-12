package com.ferry.notification.core.email.ordercompleted;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public interface OrderCompletedEmailComposer{
	String compose(OrderCompletedEmailRequest request);
}
