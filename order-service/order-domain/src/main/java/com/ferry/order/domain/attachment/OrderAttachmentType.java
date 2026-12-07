package com.ferry.order.domain.attachment;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

@Getter
@RequiredArgsConstructor
public enum OrderAttachmentType{
	DROP_OFF((short) 1, 3),
	COMPLETION_PROOF((short) 2, 1),
	;

	private static final Map<Short,OrderAttachmentType> ATTACHMENT_TYPE_MAP = Map.copyOf(Stream.of(OrderAttachmentType.values())
			.collect(Collectors.toMap(o -> o.value, Function.identity())));

	private final short value;
	private final int maxPerOrder;

	public static Optional<OrderAttachmentType> fromValue(short value){
		return Optional.ofNullable(ATTACHMENT_TYPE_MAP.get(value));
	}

}
