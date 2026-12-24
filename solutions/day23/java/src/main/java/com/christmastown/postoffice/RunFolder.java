package com.christmastown.postoffice;

import java.io.IOException;
import java.io.PrintStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Stream;

final class RunFolder {

    private final Path root;

    RunFolder(Path root) {
        this.root = root;
    }

    Path receipts() {
        return root.resolve("receipts");
    }

    Path slips() {
        return root.resolve("slips");
    }

    Path signatures() {
        return root.resolve("signatures");
    }

    Path elfPile() {
        return root.resolve("for-an-elf");
    }

    Path writeReceipt(Child child) {
        return write(receipts(), Names.key(child.name(), child.town()), """
                name=%s
                town=%s
                age=%d
                status=%s
                """.formatted(child.name(), child.town(), child.age(), child.status()));
    }

    Path write(Path folder, String key, String content) {
        try {
            Files.createDirectories(folder);
            Path file = folder.resolve(key + ".txt");
            Files.writeString(file, content, StandardCharsets.UTF_8);
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    Optional<Properties> read(Path folder, String key) {
        Path file = folder.resolve(key + ".txt");
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Properties properties = new Properties();
            properties.load(reader);
            return Optional.of(properties);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    List<String> keys(Path folder) {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(f -> f.getFileName().toString())
                    .filter(name -> name.endsWith(".txt"))
                    .map(name -> name.substring(0, name.length() - 4))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    String relative(Path file) {
        return root.getFileName() + "/" + root.relativize(file).toString().replace('\\', '/');
    }

    int reset(PrintStream out) {
        if (Files.exists(root)) {
            try (Stream<Path> files = Files.walk(root)) {
                files.sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        out.println("Run folder emptied. Fresh morning at the Post Office.");
        return 0;
    }
}
