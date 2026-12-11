package com.ferry.notification.domain.staffnotification;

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
public enum StaffNotificationType{
	ORDER_STAFF_ASSIGNED((short) 1),
	ORDER_EXPORT_READY((short) 2),
	ORDER_EXPORT_FAILED((short) 3),
	PROMOTION_EXPORT_READY((short) 4),
	PROMOTION_EXPORT_FAILED((short) 5),
	;

	private static final Map<Short, StaffNotificationType> TYPE_MAP = Map.copyOf(Stream.of(StaffNotificationType.values())
			.collect(Collectors.toMap(o -> o.value, Function.identity())));

	private final short value;

	public static Optional<StaffNotificationType> fromValue(short value){
		return Optional.ofNullable(TYPE_MAP.get(value));
	}

}
