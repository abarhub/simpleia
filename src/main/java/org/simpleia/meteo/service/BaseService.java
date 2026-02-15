package org.simpleia.meteo.service;


import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class BaseService {

    private final Path repertoireDonnees;

    private final ReentrantReadWriteLock lock;

    private final ObjectMapper objectMapper;

    public BaseService(String repertoireDonnees) {
        this.repertoireDonnees = Path.of(Objects.requireNonNull(repertoireDonnees, "Le répertoire de configuration est vide"));
        lock = new ReentrantReadWriteLock();
        objectMapper = new ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .findAndRegisterModules()
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public GlobalModel get() throws IOException {
        var readerLock = lock.readLock();
        try {
            readerLock.lock();
            var file = getFile();
            if (Files.exists(file)) {
                try (var reader = Files.newBufferedReader(file)) {
                    return objectMapper.readValue(reader, GlobalModel.class);
                }
            } else {
                return null;
            }
        } finally {
            readerLock.unlock();
        }
    }

    public void save(GlobalModel globalModel) throws IOException {
        var writeLock = lock.writeLock();
        try {
            writeLock.lock();
            objectMapper.writeValue(getFile().toFile(), globalModel);
        } finally {
            writeLock.unlock();
        }
    }

    private Path getFile() {
        return repertoireDonnees.resolve("data.json");
    }
}
