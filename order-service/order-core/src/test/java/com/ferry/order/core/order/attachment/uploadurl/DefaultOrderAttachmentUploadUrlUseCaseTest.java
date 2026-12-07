package com.ferry.order.core.order.attachment.uploadurl;

import com.ferry.order.core.tools.OrderAttachmentStorage;
import com.ferry.order.domain.attachment.OrderAttachmentFile;
import com.ferry.order.domain.attachment.OrderAttachmentUpload;
import com.ferry.order.domain.common.exception.InvalidOrderAttachmentException;
import com.ferry.order.domain.staff.StaffRole;
import com.ferry.order.domain.token.OrderAuthPrincipal;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.BDDSoftAssertions.thenSoftly;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@ExtendWith(MockitoExtension.class)
class DefaultOrderAttachmentUploadUrlUseCaseTest{

	private static final String TENANT_ID = "tnt-cempaka-23";
	private static final String STAFF_ID = "stf-robert-04";
	private static final String FOLDER = "order/attachment/tnt-cempaka-23/";

	@Mock
	OrderAttachmentStorage attachmentStorage;
	@Mock
	OrderAttachmentUploadUrlPresenter presenter;
	@InjectMocks
	DefaultOrderAttachmentUploadUrlUseCase useCase;
	@Captor
	ArgumentCaptor<OrderAttachmentUploadUrlResponse> responseCaptor;

	@Test
	void givenMissingContentLength_whenRequestingUploadUrl_thenThrowsConstraintViolationException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderAttachmentUploadUrlRequest request = new OrderAttachmentUploadUrlRequest("image/webp", null);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(ConstraintViolationException.class));

		then(attachmentStorage).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenJpegContentType_whenRequestingUploadUrl_thenThrowsInvalidOrderAttachmentException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderAttachmentUploadUrlRequest request = new OrderAttachmentUploadUrlRequest("image/jpeg", 120_000L);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderAttachmentException.class)
				.hasMessage("Photo must be a WebP image"));

		then(attachmentStorage).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenFileLargerThanTheLimit_whenRequestingUploadUrl_thenThrowsInvalidOrderAttachmentException(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderAttachmentUploadUrlRequest request = new OrderAttachmentUploadUrlRequest("image/webp",
				OrderAttachmentFile.MAX_BYTES + 1);

		thenSoftly(softly -> softly.thenThrownBy(() -> useCase.execute(request, principal, presenter))
				.isInstanceOf(InvalidOrderAttachmentException.class)
				.hasMessage("Photo must be between 1 byte and 400 KB"));

		then(attachmentStorage).shouldHaveNoInteractions();
		then(presenter).shouldHaveNoInteractions();
	}

	@Test
	void givenWebpFileWithinTheLimit_whenRequestingUploadUrl_thenSignsAnUploadInsideTheTenantFolder(){
		OrderAuthPrincipal principal = OrderAuthPrincipal.builder()
				.userId(STAFF_ID)
				.tenantId(TENANT_ID)
				.role(StaffRole.STAFF)
				.build();
		OrderAttachmentUploadUrlRequest request = new OrderAttachmentUploadUrlRequest("image/webp", 231_400L);
		OrderAttachmentUpload upload = new OrderAttachmentUpload(FOLDER + "01JROBERT000000000000000000.webp",
				"https://b2.example/put?sig=robert", Map.of("content-type", "image/webp"),
				Instant.parse("2026-12-07T10:15:00Z"));
		willReturn(upload).given(attachmentStorage)
				.presignUpload(FOLDER, new OrderAttachmentFile("image/webp", 231_400L));

		useCase.execute(request, principal, presenter);

		then(presenter).should()
				.present(responseCaptor.capture());

		thenSoftly(softly -> softly.then(responseCaptor.getValue().upload()).isEqualTo(upload));
	}

}
