package org.acme.utils;

import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.time.Duration;

@Provider
public class DurationParamConverter implements ParamConverterProvider {

    @Override
    @SuppressWarnings("unchecked")
    public <T> ParamConverter<T> getConverter(Class<T> rawType, Type genericType, Annotation[] annotations) {
        if (rawType.equals(Duration.class)) {
            return (ParamConverter<T>) new ParamConverter<Duration>() {
                @Override
                public Duration fromString(String value) {
                    if (value == null || value.isBlank()) {
                        return null;
                    }
                    // Parses ISO-8601 duration strings like "PT15M" or "PT1H30S"
                    return Duration.parse(value);
                }

                @Override
                public String toString(Duration value) {
                    return value != null ? value.toString() : null;
                }
            };
        }
        return null;
    }
}

