package com.ferry.analytics.domain.export;

import java.math.BigDecimal;
import java.time.Instant;

/************************
 * Made by [MR Ferry™]  *
 * on Desember 2026     *
 ************************/

public sealed interface ExportCell{
	Empty EMPTY = new Empty();

	static ExportCell text(String value){
		return value == null || value.isBlank() ? EMPTY : new Text(value);
	}

	static ExportCell number(long value){
		return new WholeNumber(value);
	}

	static ExportCell decimal(Double value, int scale){
		return value == null ? EMPTY : new Decimal(value, scale);
	}

	static ExportCell money(BigDecimal value){
		return value == null ? EMPTY : new Money(value);
	}

	static ExportCell dateTime(Instant value){
		return value == null ? EMPTY : new DateTime(value);
	}

	static ExportCell yesNo(boolean value){
		return new YesNo(value);
	}

	static ExportCell empty(){
		return EMPTY;
	}

	record Text(String value) implements ExportCell{
	}

	record WholeNumber(long value) implements ExportCell{
	}

	record Decimal(double value, int scale) implements ExportCell{
	}

	record Money(BigDecimal value) implements ExportCell{
	}

	record DateTime(Instant value) implements ExportCell{
	}

	record YesNo(boolean value) implements ExportCell{
	}

	record Empty() implements ExportCell{
	}
}
