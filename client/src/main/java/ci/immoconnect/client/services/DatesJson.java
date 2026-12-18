package ci.immoconnect.client.services;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class DatesJson {
    private DatesJson() { }

    @SuppressWarnings("unchecked")
    static Object normaliser(Object valeur, Type type) {
        if (valeur == null || type == null) return valeur;
        if (type == OffsetDateTime.class) return dateHeure(valeur);
        if (type == LocalDate.class) return jour(valeur);
        if (type instanceof ParameterizedType p && p.getRawType() == List.class && valeur instanceof List<?> l) {
            Type element = p.getActualTypeArguments()[0];
            List<Object> r = new ArrayList<>();
            for (Object o : l) r.add(normaliser(o, element));
            return r;
        }
        if (type instanceof Class<?> c && c.isRecord() && valeur instanceof Map<?, ?> m) {
            Map<String, Object> r = new LinkedHashMap<>((Map<String, Object>) m);
            for (RecordComponent rc : c.getRecordComponents()) {
                if (r.containsKey(rc.getName())) r.put(rc.getName(), normaliser(r.get(rc.getName()), rc.getGenericType()));
            }
            return r;
        }
        return valeur;
    }

    private static Object dateHeure(Object v) {
        if (v instanceof Number n) {
            BigDecimal b = new BigDecimal(n.toString());
            Instant i;
            if (b.scale() <= 0 && b.abs().compareTo(new BigDecimal("100000000000")) > 0) {
                i = Instant.ofEpochMilli(b.longValue());
            } else {
                long s = b.longValue();
                long nanos = b.subtract(BigDecimal.valueOf(s)).movePointRight(9).longValue();
                i = Instant.ofEpochSecond(s, nanos);
            }
            return OffsetDateTime.ofInstant(i, ZoneOffset.UTC).toString();
        }
        return v;
    }

    private static Object jour(Object v) {
        if (v instanceof List<?> l && l.size() >= 3 && l.get(0) instanceof Number a && l.get(1) instanceof Number b && l.get(2) instanceof Number c) {
            return LocalDate.of(a.intValue(), b.intValue(), c.intValue()).toString();
        }
        if (v instanceof Number n) return LocalDate.ofEpochDay(n.longValue()).toString();
        return v;
    }
}
