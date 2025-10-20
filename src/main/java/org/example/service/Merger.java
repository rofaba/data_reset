package org.example.service;

// service/Merger.java


import org.example.pipeline.domain.BaseRecord;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Unifica colecciones heterogéneas en una sola lista de BaseRecord,
 * o devuelve la misma lista si ya es homogénea. Puedes especializarlo.
 */
public class Merger {

    /** Unifica sin transformar. Útil si luego aplicas un Processor específico. */
    public <T extends BaseRecord> List<T> merge(List<T> a, List<T> b) {
        List<T> out = new ArrayList<>(a.size() + b.size());
        out.addAll(a);
        out.addAll(b);
        return out;
    }

    /** Variante para N colecciones. */
    public <T extends BaseRecord> List<T> mergeMany(List<? extends Collection<T>> many) {
        List<T> out = new ArrayList<>();
        for (Collection<T> c : many) out.addAll(c);
        return out;
    }
}
