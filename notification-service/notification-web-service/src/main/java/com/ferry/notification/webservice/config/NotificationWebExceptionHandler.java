package com.ferry.notification.webservice.config;

import com.ferry.notification.domain.exception.InvalidaNotificationStateException;
import com.ferry.notification.domain.exception.NotificationNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@RestControllerAdvice
@Slf4j
public class NotificationWebExceptionHandler{

	@ExceptionHandler({InvalidaNotificationStateException.class, ConstraintViolationException.class})
	ProblemDetail handleBadRequest(RuntimeException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ProblemDetail handleUnreadableBody(HttpMessageNotReadableException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"Request body is malformed or carries a value outside the accepted set");
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	ProblemDetail handleParameterMismatch(MethodArgumentTypeMismatchException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
				"Parameter " + e.getName() + " carries a value outside the accepted set");
	}

	@ExceptionHandler(NotificationNotFoundException.class)
	ProblemDetail handleNotFound(NotificationNotFoundException e){
		log.atWarn().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
	}

	@ExceptionHandler(AsyncRequestNotUsableException.class)
	void handleClosedStream(AsyncRequestNotUsableException e){
		log.atDebug().log(() -> "Client went away from an async response: " + e.getMessage());
	}

	@ExceptionHandler(Throwable.class)
	ProblemDetail handleError(Throwable e){
		log.atError().setCause(e).log(e::getMessage);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Error");
	}

}
