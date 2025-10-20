package org.example;

public class Skeleton {
    // Person.java
import java.io.Serializable;

    public class Person implements Serializable {
        private String name;
        private int age;

        public Person() {}                       // necesario p/ JSON
        public Person(String name, int age) { this.name = name; this.age = age; }

        public String getName() { return name; }
        public int getAge() { return age; }
        public void setName(String n) { this.name = n; }
        public void setAge(int a) { this.age = a; }

        @Override public String toString() { return name + " (" + age + ")"; }
    }
1) TXT — escribir y leer
            java
    Copiar código
import java.nio.file.*; import java.nio.charset.*; import java.io.*;
import java.util.*;

    public class TxtIO {
        static Path path = Path.of("people.txt");

        public static void writeTxt(List<Person> people) throws IOException {
            try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                for (Person p : people) w.write(p.getName() + "," + p.getAge() + "\n");
            }
        }

        public static List<Person> readTxt() throws IOException {
            List<Person> out = new ArrayList<>();
            try (BufferedReader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                String line;
                while ((line = r.readLine()) != null) {
                    if (line.isBlank()) continue;
                    String[] a = line.split(",", -1);
                    out.add(new Person(a[0].trim(), Integer.parseInt(a[1].trim())));
                }
            }
            return out;
        }
    }
2) CSV — escribir y leer (idéntico a arriba pero con cabecera)
    java
    Copiar código
    public class CsvIO {
        static Path path = Path.of("people.csv");

        public static void writeCsv(List<Person> people) throws IOException {
            try (BufferedWriter w = Files.newBufferedWriter(path)) {
                w.write("name,age\n");
                for (Person p : people) w.write(p.getName() + "," + p.getAge() + "\n");
            }
        }

        public static List<Person> readCsv() throws IOException {
            List<Person> out = new ArrayList<>();
            try (BufferedReader r = Files.newBufferedReader(path)) {
                String line = r.readLine(); // cabecera
                while ((line = r.readLine()) != null) {
                    if (line.isBlank()) continue;
                    String[] a = line.split(",", -1);
                    out.add(new Person(a[0].trim(), Integer.parseInt(a[1].trim())));
                }
            }
            return out;
        }
    }
3) JSON — escribir y leer (Jackson)
    java
    Copiar código
// deps: com.fasterxml.jackson.core:jackson-databind
import com.fasterxml.jackson.databind.*; import com.fasterxml.jackson.core.type.TypeReference.*;
import java.nio.file.*; import java.io.*; import java.util.*;

    public class JsonIO {
        static ObjectMapper M = new ObjectMapper().findAndRegisterModules();
        static Path path = Path.of("people.json");

        public static void writeJson(List<Person> people) throws IOException {
            try (Writer w = Files.newBufferedWriter(path)) { M.writerWithDefaultPrettyPrinter().writeValue(w, people); }
        }

        public static List<Person> readJson() throws IOException {
            try (Reader r = Files.newBufferedReader(path)) {
                return M.readValue(r, new ListTypeReference());
            }
        }
        static class ListTypeReference extends TypeReference<List<Person>> {}
    }
4) Scanner — leer rápido desde archivo o consola
    java
    Copiar código
import java.util.*; import java.nio.file.*; import java.io.*;

    public class ScannerIO {
        public static List<Person> readWithScanner(Path p) throws IOException {
            List<Person> out = new ArrayList<>();
            try (Scanner sc = new Scanner(Files.newBufferedReader(p))) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] a = line.split(",", -1);
                    out.add(new Person(a[0], Integer.parseInt(a[1])));
                }
            }
            return out;
        }

        public static Person readFromConsole() {
            try (Scanner sc = new Scanner(System.in)) {
                System.out.print("Name: "); String n = sc.nextLine();
                System.out.print("Age: "); int a = Integer.parseInt(sc.nextLine());
                return new Person(n, a);
            }
        }
    }
5) Binario — DataOutputStream/DataInputStream
            java
    Copiar código
import java.io.*; import java.nio.file.*; import java.util.*;

    public class BinaryIO {
        static Path path = Path.of("people.bin");

        public static void writeBin(List<Person> people) throws IOException {
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(path)))) {
                out.writeInt(people.size());
                for (Person p : people) {
                    out.writeUTF(p.getName());
                    out.writeInt(p.getAge());
                }
            }
        }

        public static List<Person> readBin() throws IOException {
            List<Person> out = new ArrayList<>();
            try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))) {
                int n = in.readInt();
                for (int i = 0; i < n; i++) out.add(new Person(in.readUTF(), in.readInt()));
            }
            return out;
        }
    }
6) Serialización — ObjectOutputStream/ObjectInputStream
            java
    Copiar código
import java.io.*; import java.nio.file.*; import java.util.*;

    public class SerIO {
        static Path path = Path.of("people.ser");

        public static void writeSer(List<Person> people) throws IOException {
            try (ObjectOutputStream o = new ObjectOutputStream(Files.newOutputStream(path))) { o.writeObject(people); }
        }

        @SuppressWarnings("unchecked")
        public static List<Person> readSer() throws IOException, ClassNotFoundException {
            try (ObjectInputStream i = new ObjectInputStream(Files.newInputStream(path))) { return (List<Person>) i.readObject(); }
        }
    }
7) RandomAccessFile — registro fijo simple
            java
    Copiar código
import java.io.*;

    public class RAFIO {
        // Registro fijo: name 30 chars (UTF-16 no sirve fijo). Usamos ISO-8859-1 y rellenamos a 30 bytes.
        static final int NAME_LEN = 30; // bytes
        static final int REC_SIZE = NAME_LEN + 4; // + age(int)

        static byte[] fixed(String s) throws UnsupportedEncodingException {
            byte[] raw = s.getBytes("ISO-8859-1");
            byte[] out = new byte[NAME_LEN];
            int n = Math.min(raw.length, NAME_LEN);
            System.arraycopy(raw, 0, out, 0, n);
            return out;
        }

        public static void writeAt(File f, int index, Person p) throws IOException {
            try (RandomAccessFile raf = new RandomAccessFile(f, "rw")) {
                raf.seek((long) index * REC_SIZE);
                raf.write(fixed(p.getName()));
                raf.writeInt(p.getAge());
            }
        }

        public static Person readAt(File f, int index) throws IOException {
            try (RandomAccessFile raf = new RandomAccessFile(f, "r")) {
                raf.seek((long) index * REC_SIZE);
                byte[] name = new byte[NAME_LEN];
                raf.readFully(name);
                int age = raf.readInt();
                String n = new String(name, "ISO-8859-1").trim();
                return new Person(n, age);
            }
        }
    }
8) Properties — config rápida
    java
    Copiar código
import java.util.*; import java.io.*; import java.nio.file.*;

    public class PropsIO {
        static Path path = Path.of("app.properties");

        public static void writeProps() throws IOException {
            Properties p = new Properties();
            p.setProperty("env", "DEV");
            p.setProperty("itemsPerPage", "20");
            try (Writer w = Files.newBufferedWriter(path)) { p.store(w, "App config"); }
        }

        public static Properties readProps() throws IOException {
            Properties p = new Properties();
            try (Reader r = Files.newBufferedReader(path)) { p.load(r); }
            return p;
        }
    }
    Uso mínimo de prueba
    java
    Copiar código
import java.util.*;

    public class Main {
        public static void main(String[] args) throws Exception {
            List<Person> people = List.of(new Person("Ana", 30), new Person("Luis", 25));

            TxtIO.writeTxt(people);
            System.out.println(TxtIO.readTxt());

            CsvIO.writeCsv(people);
            System.out.println(CsvIO.readCsv());

            JsonIO.writeJson(people);
            System.out.println(JsonIO.readJson());

            BinaryIO.writeBin(people);
            System.out.println(BinaryIO.readBin());

            SerIO.writeSer(people);
            System.out.println(SerIO.readSer());
        }
    }
}
