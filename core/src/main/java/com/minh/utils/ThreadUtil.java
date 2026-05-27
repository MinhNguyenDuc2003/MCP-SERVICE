package com.minh.utils;

import lombok.extern.log4j.Log4j2;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Log4j2
public final class ThreadUtil {

    /**
     * Function for combine multiple future in parallel
     *
     * @param futuresList a list of completable future
     * @param <T> generic type
     * @return completable future of list generic type
     */
    public static <T> CompletableFuture<List<T>> allOf(List<CompletableFuture<T>> futuresList) {
        CompletableFuture<Void> allFuturesResult = CompletableFuture.allOf(futuresList.toArray(new CompletableFuture[0]));
        return allFuturesResult.thenApply(v -> futuresList.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.<T>toList()));
    }

}
