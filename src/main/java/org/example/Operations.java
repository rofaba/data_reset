package org.example;

public class Operations {
    // CsvPersonOps.java
import java.nio.file.*; import java.nio.charset.StandardCharsets;
import java.io.*; import java.util.*; import java.util.function.*; import java.util.stream.*;

    public class CsvPersonOps {
        // ---- Modelo y helpers ----
        public static record Person(String name, int age) {}
        static Person parse(String line){ String[] a=line.split(",",-1); return new Person(a[0].trim(), Integer.parseInt(a[1].trim()));}
        static String serialize(Person p){ return p.name()+","+p.age(); }

        // Lectura completa
        public static List<Person> readAll(Path p) throws IOException {
            try (Stream<String> s = Files.lines(p, StandardCharsets.UTF_8)) {
                Iterator<String> it = s.iterator();
                List<Person> out = new ArrayList<>();
                boolean skipHeader=false;
                if (Files.size(p)>0) { // si hay cabecera "name,age" la saltamos
                    List<String> all = Files.readAllLines(p, StandardCharsets.UTF_8);
                    if (!all.isEmpty() && all.get(0).toLowerCase().startsWith("name,")) {
                        for (int i=1;i<all.size();i++) if(!all.get(i).isBlank()) out.add(parse(all.get(i)));
                        return out;
                    }
                }
                // sin cabecera
                try (BufferedReader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
                    String line; while((line=r.readLine())!=null) if(!line.isBlank()) out.add(parse(line));
                }
                return out;
            }
        }

        // Escritura completa con cabecera
        public static void writeAll(Path p, List<Person> people) throws IOException {
            Path tmp = p.resolveSibling(p.getFileName()+".tmp");
            try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                w.write("name,age\n");
                for (Person per: people) { w.write(serialize(per)); w.newLine(); }
            }
            Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }

        // ---- Operaciones comunes ----

        // 1) Filtrar por predicado → nuevo archivo
        public static void filterTo(Path in, Path out, Predicate<Person> pred) throws IOException {
            List<Person> data = readAll(in).stream().filter(pred).toList();
            writeAll(out, data);
        }

        // 2) Agregar (append seguro con cabecera si no existe)
        public static void append(Path p, Person newPerson) throws IOException {
            if (!Files.exists(p) || Files.size(p)==0) {
                writeAll(p, List.of(newPerson)); // crea con cabecera
                return;
            }
            try (BufferedWriter w = Files.newBufferedWriter(p, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
                w.write(serialize(newPerson)); w.newLine();
            }
        }

        // 3) Contar por condición
        public static long countWhere(Path in, Predicate<Person> pred) throws IOException {
            return readAll(in).stream().filter(pred).count();
        }

        // 4) Actualizar: map transform → nuevo archivo
        public static void mapTo(Path in, Path out, UnaryOperator<Person> fn) throws IOException {
            List<Person> data = readAll(in).stream().map(fn).toList();
            writeAll(out, data);
        }

        // 5) Eliminar según condición (deleteIf)
        public static void deleteIf(Path in, Path out, Predicate<Person> toDelete) throws IOException {
            List<Person> data = readAll(in).stream().filter(p -> !toDelete.test(p)).toList();
            writeAll(out, data);
        }

        // 6) Ordenar
        public static void sortTo(Path in, Path out, Comparator<Person> cmp) throws IOException {
            List<Person> data = readAll(in); data.sort(cmp); writeAll(out, data);
        }

        // 7) Deduplicar por clave (ej. name) conservando primero
        public static void dedupByName(Path in, Path out) throws IOException {
            Set<String> seen = new HashSet<>();
            List<Person> data = readAll(in).stream()
                    .filter(p -> seen.add(p.name().toLowerCase()))
                    .toList();
            writeAll(out, data);
        }

        // 8) Agrupar y contar por rango de edad
        public static Map<String, Long> groupCountByDecade(Path in) throws IOException {
            return readAll(in).stream().collect(Collectors.groupingBy(
                    p -> (p.age()/10*10) + "s", Collectors.counting()
            ));
        }

        // 9) Stats: promedio y máximo
        public static double avgAge(Path in) throws IOException {
            return readAll(in).stream().mapToInt(Person::age).average().orElse(0.0);
        }
        public static Optional<Person> maxAge(Path in) throws IOException {
            return readAll(in).stream().max(Comparator.comparingInt(Person::age));
        }

        // 10) Upsert por nombre (si existe actualiza, si no agrega)
        public static void upsertByName(Path inOut, Person p) throws IOException {
            List<Person> data = Files.exists(inOut) ? readAll(inOut) : new ArrayList<>();
            boolean updated = false;
            List<Person> mod = new ArrayList<>(data.size()+1);
            for (Person it : data) {
                if (it.name().equalsIgnoreCase(p.name())) { mod.add(p); updated=true; }
                else mod.add(it);
            }
            if (!updated) mod.add(p);
            writeAll(inOut, mod);
        }
    }
    Ejemplos de uso rápido
    java
    Copiar código
import java.nio.file.*; import java.util.*;

    public class Demo {
        public static void main(String[] args) throws Exception {
            Path in = Path.of("people.csv");
            CsvPersonOps.writeAll(in, List.of(
                    new CsvPersonOps.Person("Ana",30),
                    new CsvPersonOps.Person("Luis",25),
                    new CsvPersonOps.Person("Marta",41),
                    new CsvPersonOps.Person("Luis",27) // duplicado por nombre
            ));

            // Filtrar: edad >= 30
            CsvPersonOps.filterTo(in, Path.of("people_30plus.csv"), p -> p.age() >= 30);

            // Agregar
            CsvPersonOps.append(in, new CsvPersonOps.Person("Pablo",22));

            // Contar: menores de 30
            long c = CsvPersonOps.countWhere(in, p -> p.age() < 30);
            System.out.println("Menores de 30: " + c);

            // Eliminar por condición: borrar nombre "Luis"
            CsvPersonOps.deleteIf(in, Path.of("people_no_luis.csv"), p -> p.name().equalsIgnoreCase("Luis"));

            // Map: sumar 1 año a todos
            CsvPersonOps.mapTo(in, Path.of("people_plus1.csv"), p -> new CsvPersonOps.Person(p.name(), p.age()+1));

            // Ordenar por edad desc y luego nombre
            CsvPersonOps.sortTo(in, Path.of("people_sorted.csv"),
                    Comparator.comparingInt(CsvPersonOps.Person::age).reversed().thenComparing(CsvPersonOps.Person::name));

            // Deduplicar por nombre
            CsvPersonOps.dedupByName(in, Path.of("people_dedup.csv"));

            // Stats
            System.out.println("Edad promedio: " + CsvPersonOps.avgAge(in));
            System.out.println("Mayor: " + CsvPersonOps.maxAge(in).orElse(null));

            // Agrupar por década
            System.out.println(CsvPersonOps.groupCountByDecade(in));

            // Upsert
            CsvPersonOps.upsertByName(in, new CsvPersonOps.Person("Ana",35));
        }
    }
}
