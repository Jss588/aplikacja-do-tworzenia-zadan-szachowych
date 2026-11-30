package goatChess.benchmark;

import goatChess.engine.GeneticAlghoritm;
import goatChess.engine.RandomFenGenerator;

import java.io.BufferedReader;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Zbiera informacje o środowisku (sprzęt, JVM, silniki, parametry AG, commit)
 * i zapisuje je w {@code environment.json}, żeby wyniki były powtarzalne.
 */
public final class BenchmarkEnvironment {
    private BenchmarkEnvironment() {
    }

    /**
     * Przełącza {@code System.out} i {@code System.err} na UTF-8. Bez tego Java na Windows
     * pisze w stronie kodowej konsoli (np. cp1252) i polskie znaki w logach zamieniają się w „?”.
     */
    public static void useUtf8Console() {
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));
    }

    /**
     * Sprawdza przed startem 21 procesów Maia, czy {@code PYTHON_PATH} wskazuje istniejący plik
     * i czy ten Python ma pakiet {@code maia3}.
     *
     * @throws IllegalStateException z opisem problemu i sposobem naprawy
     */
    public static void verifyMaiaPython() {
        String pythonPath = System.getenv("PYTHON_PATH");
        if (pythonPath == null || pythonPath.isBlank()) {
            throw new IllegalStateException("Zmienna PYTHON_PATH nie jest ustawiona. "
                    + "Ustaw ją na python.exe z pakietem maia3 albo uruchom benchmark z --maia false.");
        }
        if (!Files.isRegularFile(Path.of(pythonPath))) {
            throw new IllegalStateException("PYTHON_PATH wskazuje nieistniejący plik: " + pythonPath
                    + ". Ustaw prawdziwą ścieżkę, np. $env:PYTHON_PATH = (Get-Command python).Source");
        }
        try {
            ProcessBuilder pb = new ProcessBuilder(pythonPath, "-c", "import maia3").redirectErrorStream(true);
            pb.environment().put("PYTHONUTF8", "1");
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            if (process.waitFor() != 0) {
                throw new IllegalStateException("Python " + pythonPath + " nie ma pakietu maia3: " + output);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Nie można uruchomić " + pythonPath + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Przerwano sprawdzanie Pythona", e);
        }
    }

    /** @return skrócony hash bieżącego commita albo {@code unknown} */
    public static String gitCommit() {
        try {
            Process process = new ProcessBuilder("git", "rev-parse", "--short", "HEAD")
                    .redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line = reader.readLine();
                process.waitFor();
                return process.exitValue() == 0 && line != null ? line.trim() : "unknown";
            }
        } catch (IOException e) {
            return "unknown";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "unknown";
        }
    }

    public static void writeEnvironmentJson(Path outputDir, BenchmarkConfig config) throws IOException {
        Map<String, Object> env = new LinkedHashMap<>();
        env.put("timestamp", Instant.now().toString());
        env.put("git_commit", gitCommit());
        env.put("os_name", System.getProperty("os.name"));
        env.put("os_version", System.getProperty("os.version"));
        env.put("os_arch", System.getProperty("os.arch"));
        env.put("cpu", cpuName());
        env.put("available_processors", Runtime.getRuntime().availableProcessors());
        env.put("max_heap_mb", Runtime.getRuntime().maxMemory() / (1024 * 1024));
        env.put("java_version", System.getProperty("java.version"));
        env.put("java_vm", System.getProperty("java.vm.name"));
        env.put("stockfish_path", System.getenv("STOCKFISH_PATH"));
        env.put("python_path", System.getenv("PYTHON_PATH"));
        env.put("ga_population", readStatic(GeneticAlghoritm.class, "POPULATION_SIZE"));
        env.put("ga_new_population", readStatic(GeneticAlghoritm.class, "NEW_POPULATION"));
        env.put("ga_mutation_chance", readStatic(GeneticAlghoritm.class, "MUTATION_CHANCE"));
        env.put("ga_acceptable_fitness", readStatic(GeneticAlghoritm.class, "ACCEPTABLE_FITNESS"));
        env.put("ga_fitness_depth", readStatic(GeneticAlghoritm.class, "FITNESS_DEPTH"));
        env.put("is_a_puzzle_depth", readStatic(RandomFenGenerator.class, "DEPTH"));
        env.put("config_puzzles", config.puzzles());
        env.put("config_threads", config.threads());
        env.put("config_repeats", config.repeats());
        env.put("config_warmup", config.warmupPuzzles());
        env.put("config_maia_enabled", config.maiaEnabled());
        env.put("config_quiet_ga", config.quietGa());
        env.put("config_timeout_min", config.timeoutMinutes());

        Files.createDirectories(outputDir);
        Files.writeString(outputDir.resolve("environment.json"), toJson(env), StandardCharsets.UTF_8);
    }

    private static Object readStatic(Class<?> type, String name) {
        try {
            Field field = type.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static String cpuName() {
        String identifier = System.getenv("PROCESSOR_IDENTIFIER");
        if (identifier != null) {
            return identifier;
        }
        try {
            Path cpuInfo = Path.of("/proc/cpuinfo");
            if (Files.exists(cpuInfo)) {
                return Files.readAllLines(cpuInfo).stream()
                        .filter(l -> l.startsWith("model name"))
                        .map(l -> l.substring(l.indexOf(':') + 1).trim())
                        .findFirst().orElse("unknown");
            }
        } catch (IOException ignored) {
        }
        return "unknown";
    }

    private static String toJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{\n");
        int i = 0;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            sb.append("  \"").append(e.getKey()).append("\": ");
            Object v = e.getValue();
            if (v == null) {
                sb.append("null");
            } else if (v instanceof Number || v instanceof Boolean) {
                sb.append(v);
            } else {
                sb.append('"').append(v.toString().replace("\\", "\\\\").replace("\"", "\\\"")).append('"');
            }
            sb.append(++i < map.size() ? ",\n" : "\n");
        }
        return sb.append("}\n").toString();
    }
}
