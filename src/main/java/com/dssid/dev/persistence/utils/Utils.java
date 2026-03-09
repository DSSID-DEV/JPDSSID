package com.dssid.dev.persistence.utils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Utils {

    public static Object convertValue(Object value, Class<?> type) {
        if (type.equals(Long.class) || type.equals(long.class)) {
            var cast = (value instanceof BigInteger) ? ((BigInteger) value).longValue() : value;
            return value != null ? ((Number) cast).longValue() : null;
        } else if (type.equals(BigDecimal.class)) {
            return value != null ? new BigDecimal(value.toString()) :  null;
        } else if (type.equals(Double.class) || type.equals(double.class)) {
            return value != null ? ((Number) value).doubleValue() : null;
        } else if (type.equals(Float.class) || type.equals(float.class)) {
            return value != null ? ((Number) value).floatValue() : null;
        } else if (type.equals(Integer.class) || type.equals(int.class)) {
            return value != null ? ((Number) value).intValue() : null;
        } else if(type.equals(LocalDate.class)) {
            return value != null ? LocalDate.parse(value.toString()) : null;
        } else if(type.equals(LocalDateTime.class)) {
            return value != null ? LocalDateTime.parse(value.toString()) : null;
        } else if(type.equals(LocalTime.class)) {
            return value != null ? LocalTime.parse(value.toString()) : null;
        } else if(type.equals(String.class) || type.equals(Character.class) || type.equals(char.class)) {
            return value != null ? String.valueOf(value) : null;
        } else if(type.equals(Boolean.class) || type.equals(boolean.class)) {
            return value != null ? Boolean.parseBoolean(value.toString()) : Boolean.FALSE;
        } else if(type.isEnum()) {
            return value != null ? Enum.valueOf((Class<Enum>) type, value.toString()) : null;
        } else {
            throw new RuntimeException("O tipo %s não está no escopo dessa persistência, reajustar código!".formatted(type.getName()));
        }
    }
}
