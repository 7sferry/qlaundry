package com.ferry.order.domain.email;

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
public enum OrderEmailTriggerStatus{
	CREATED((short) 1),
	PUBLISHED((short) 2),
	;

	private static final Map<Short, OrderEmailTriggerStatus> STATUS_MAP = Map.copyOf(Stream.of(OrderEmailTriggerStatus.values())
			.collect(Collectors.toMap(o -> o.value, Function.identity())));

	private final short value;

	public static Optional<OrderEmailTriggerStatus> fromValue(short value){
		return Optional.ofNullable(STATUS_MAP.get(value));
	}

}
