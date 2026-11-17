package com.etnalink.documentazione.repository;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;

/**
 * Implementazione concreta su FileSystem di IDocumentazioneLineaRepository.
 * Gestisce il salvataggio fisico di cartelle e documenti informativi all'interno
 * della directory radice 'documentazione_linee/', includendo controlli di sicurezza
 * contro attacchi di Path Traversal.
 */
public class FileSystemDocumentazioneLineaRepository implements IDocumentazioneLineaRepository {

    private final Path rootPath;

    public FileSystemDocumentazioneLineaRepository() {
        this(Paths.get("documentazione_linee"));
    }

    public FileSystemDocumentazioneLineaRepository(Path customRoot) {
        this.rootPath = customRoot.toAbsolutePath().normalize();
    }

    private Path resolveSafePath(String pathRelativo) {
        if (pathRelativo == null || pathRelativo.trim().isEmpty()) {
            return rootPath;
        }
        String sanitized = pathRelativo.replace("\\", "/");
        while (sanitized.startsWith("/")) {
            sanitized = sanitized.substring(1);
        }
        Path target = rootPath.resolve(sanitized).normalize();
        if (!target.startsWith(rootPath)) {
            throw new SecurityException("Tentativo di Path Traversal rilevato fuori dalla directory documentazione: " + pathRelativo);
        }
        return target;
    }

    @Override
    public void salvaFile(String pathRelativo, byte[] contenuto) throws IOException {
        Path target = resolveSafePath(pathRelativo);
        if (target.getParent() != null && !Files.exists(target.getParent())) {
            Files.createDirectories(target.getParent());
        }
        Files.write(target, contenuto != null ? contenuto : new byte[0],
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
    }

    @Override
    public byte[] leggiFile(String pathRelativo) throws IOException {
        Path target = resolveSafePath(pathRelativo);
        if (!Files.exists(target)) {
            throw new NoSuchFileException("Documento non trovato su disco: " + pathRelativo);
        }
        return Files.readAllBytes(target);
    }

    @Override
    public boolean eliminaFile(String pathRelativo) {
        try {
            Path target = resolveSafePath(pathRelativo);
            return Files.deleteIfExists(target);
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public void creaDirectory(String pathRelativo) {
        try {
            Path target = resolveSafePath(pathRelativo);
            if (!Files.exists(target)) {
                Files.createDirectories(target);
            }
        } catch (IOException e) {
            throw new RuntimeException("Errore nella creazione della directory " + pathRelativo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminaDirectory(String pathRelativo) {
        try {
            Path target = resolveSafePath(pathRelativo);
            if (!Files.exists(target)) {
                return false;
            }
            try (var walk = Files.walk(target)) {
                walk.sorted(Comparator.reverseOrder())
                        .forEach(p -> {
                            try {
                                Files.deleteIfExists(p);
                            } catch (IOException ignored) {
                            }
                        });
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public boolean esiste(String pathRelativo) {
        Path target = resolveSafePath(pathRelativo);
        return Files.exists(target);
    }

    @Override
    public long getDimensioneFile(String pathRelativo) {
        try {
            Path target = resolveSafePath(pathRelativo);
            if (Files.exists(target) && Files.isRegularFile(target)) {
                return Files.size(target);
            }
        } catch (IOException ignored) {
        }
        return 0L;
    }

    @Override
    public Path getRootPath() {
        return rootPath;
    }
}
