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
public enum OrderEmailTriggerType{
	ORDER_COMPLETED((short) 1),
	;

	private static final Map<Short, OrderEmailTriggerType> TYPE_MAP = Map.copyOf(Stream.of(OrderEmailTriggerType.values())
			.collect(Collectors.toMap(o -> o.value, Function.identity())));

	private final short value;

	public static Optional<OrderEmailTriggerType> fromValue(short value){
		return Optional.ofNullable(TYPE_MAP.get(value));
	}

}
