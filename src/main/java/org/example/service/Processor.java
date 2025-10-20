package org.example.service;



import org.example.domain.BaseRecord;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Procesador genérico con utilidades de agregación.
 * Adáptalo con mapeos y reductores según tu ejercicio.
 */
public class Processor {

    /**
     * Agrupa por clave y cuenta elementos.
     * @param keyExtractor cómo obtener la clave (p.ej. r -> r.appName)
     */
    public <T extends BaseRecord, K> Map<K, Long> countBy(List<T> data, Function<T, K> keyExtractor) {
        return data.stream().collect(Collectors.groupingBy(keyExtractor, Collectors.counting()));
    }

    /**
     * Agrupa por clave y acumula en listas.
     */
    public <T extends BaseRecord, K> Map<K, List<T>> groupBy(List<T> data, Function<T, K> keyExtractor) {
        return data.stream().collect(Collectors.groupingBy(keyExtractor));
    }

    /**
     * Proyecta a DTO/resultado final.
     * @param mapper mapeo de T -> R (p.ej. a métricas, resúmenes, etc.)
     */
    public <T extends BaseRecord, R> List<R> mapTo(List<T> data, Function<T, R> mapper) {
        return data.stream().map(mapper).collect(Collectors.toList());
    }

    /**
     * Combina dos mapas de contadores en un listado de resultados transformados.
     * Útil para tasas, ratios, totales cruzados, etc.
     */
    public <K, R> List<R> joinCounts(
            Map<K, Long> left,
            Map<K, Long> right,
            Function<K, R> emptyFactory, // cómo crear R si necesitas valores por defecto
            TriFunction<K, Long, Long, R> joiner // cómo combinar (k, leftCount, rightCount) -> R
    ) {
        Set<K> keys = new HashSet<>();
        keys.addAll(left.keySet());
        keys.addAll(right.keySet());

        List<R> out = new ArrayList<>();
        for (K k : keys) {
            long l = left.getOrDefault(k, 0L);
            long r = right.getOrDefault(k, 0L);
            out.add(joiner.apply(k, l, r));
        }
        return out;
    }

    /** Funcional simple de tres argumentos. */
    @FunctionalInterface
    public interface TriFunction<A,B,C,R> { R apply(A a, B b, C c); }
}
