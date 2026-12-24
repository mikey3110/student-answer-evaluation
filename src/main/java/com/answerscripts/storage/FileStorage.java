package com.answerscripts.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/** Stores uploaded page images and question papers in one local directory under generated names. */
@Component
public class FileStorage {

    private static final Pattern EXTENSION = Pattern.compile("\\.[a-z0-9]{1,10}");
    // No separators, drive letters or leading dots, so a name cannot leave the directory on any OS.
    private static final Pattern STORED_FILENAME = Pattern.compile("[A-Za-z0-9_-]+(\\.[A-Za-z0-9]+)?");

    private final Path directory;

    public FileStorage(@Value("${app.storage.directory:./storage}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    /** Saves the content and returns the generated filename to keep in the database. */
    public String store(InputStream input, String extension) throws IOException {
        if (extension == null || !EXTENSION.matcher(extension).matches()) {
            throw new IllegalArgumentException("Unsupported file extension.");
        }
        Files.createDirectories(directory);
        String filename = UUID.randomUUID() + extension;
        Path target = directory.resolve(filename);
        try {
            Files.copy(input, target);
        } catch (IOException | RuntimeException exception) {
            try {
                Files.deleteIfExists(target);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
        return filename;
    }

    /** Returns the stored file, or throws {@link NoSuchFileException} when it is missing. */
    public Resource load(String filename) throws IOException {
        Path file = resolve(filename);
        if (!Files.isRegularFile(file)) throw new NoSuchFileException(filename);
        return new FileSystemResource(file);
    }

    public void delete(String filename) throws IOException {
        Files.deleteIfExists(resolve(filename));
    }

    private Path resolve(String filename) throws NoSuchFileException {
        if (filename == null || !STORED_FILENAME.matcher(filename).matches()) {
            throw new NoSuchFileException(String.valueOf(filename));
        }
        return directory.resolve(filename);
    }
}
