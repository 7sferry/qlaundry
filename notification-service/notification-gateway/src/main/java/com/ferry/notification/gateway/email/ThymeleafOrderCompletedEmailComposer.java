package com.ferry.notification.gateway.email;

import com.ferry.notification.core.email.ordercompleted.OrderCompletedEmailComposer;
import com.ferry.notification.core.email.ordercompleted.OrderCompletedEmailRequest;
import lombok.RequiredArgsConstructor;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RequiredArgsConstructor
public class ThymeleafOrderCompletedEmailComposer implements OrderCompletedEmailComposer{
	private static final String TEMPLATE_NAME = "order-completed";
	private static final String DEFAULT_TENANT_NAME = "QLaundry";
	private static final Locale LOCALE = Locale.of("id", "ID");
	private static final DateTimeFormatter COMPLETED_AT_FORMATTER = DateTimeFormatter
			.ofPattern("d MMMM yyyy, HH:mm z", LOCALE);

	private final ITemplateEngine templateEngine;

	@Override
	public String compose(OrderCompletedEmailRequest request){
		DecimalFormat moneyFormatter = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(LOCALE));
		Context context = new Context(LOCALE);
		context.setVariable("tenantName", request.tenantName() == null || request.tenantName().isBlank()
				? DEFAULT_TENANT_NAME : request.tenantName());
		context.setVariable("customerName", request.customerName());
		context.setVariable("orderNumber", request.orderNumber());
		context.setVariable("serviceName", request.serviceName());
		context.setVariable("totalPrice", "Rp " + moneyFormatter.format(request.totalPrice()));
		context.setVariable("completedAt", COMPLETED_AT_FORMATTER.format(
				request.completedAt().atZone(request.timeZone())));
		return templateEngine.process(TEMPLATE_NAME, context);
	}

}
