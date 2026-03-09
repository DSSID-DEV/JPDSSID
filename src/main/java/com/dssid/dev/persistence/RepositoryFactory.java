package com.dssid.dev.persistence;

import com.dssid.dev.persistence.config.annotation.Id;
import com.dssid.dev.persistence.impl.RepositoryImpl;

import java.lang.reflect.Proxy;
import java.util.Arrays;

public class RepositoryFactory {

    @SuppressWarnings("unchecked")
    public static <T> T createRepository(Class<T> repositoryInterface) {

        return (T) Proxy.newProxyInstance(
                repositoryInterface.getClassLoader(),
                new Class[]{repositoryInterface},
                (proxy, method, args) -> {

                    Class<?> entityType =
                            (Class<?>) ((java.lang.reflect.ParameterizedType)
                                    repositoryInterface.getGenericInterfaces()[0])
                                    .getActualTypeArguments()[0];
                    Class<?> id = Arrays.stream(entityType.getDeclaredFields())
                            .filter(field -> field.isAnnotationPresent(Id.class))
                            .getClass();
                    RepositoryImpl<?, ?> impl =
                            new RepositoryImpl<>(entityType, id);

                    return method.invoke(impl, args);
                }
        );
    }

}