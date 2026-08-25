package com.example.demo.service;

import com.example.demo.model.Driver;
import com.example.demo.model.Account;
import com.example.demo.model.Payment;
import com.example.demo.model.Ride;
import com.example.demo.model.Rider;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Small local persistence adapter for development; replace with database repositories in production. */
@Component
public class FileStateStore {
    private static final Path FILE = Path.of("data", "rideshare-state.bin");
    private final State state = load();

    public ConcurrentHashMap<String, Rider> riders() { return state.riders; }
    public ConcurrentHashMap<String, Driver> drivers() { return state.drivers; }
    public ConcurrentHashMap<String, Ride> rides() { return state.rides; }
    public ConcurrentHashMap<String, Payment> payments() { return state.payments; }
    public ConcurrentHashMap<String, String> idempotency() { return state.idempotency; }
    public ConcurrentHashMap<String, Account> accounts() { return state.accounts; }

    public synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Path temporary = Files.createTempFile(FILE.getParent(), "rideshare-", ".tmp");
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temporary))) { output.writeObject(state); }
            Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException exception) { throw new IllegalStateException("Could not persist ride-sharing data", exception); }
    }

    private State load() {
        if (!Files.exists(FILE)) return new State();
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(FILE))) { return (State) input.readObject(); }
        catch (IOException | ClassNotFoundException exception) { throw new IllegalStateException("Could not load persisted ride-sharing data", exception); }
    }

    private static class State implements Serializable {
        /** Retains compatibility with the first persisted-state format. */
        private static final long serialVersionUID = 6010657459005137042L;
        private ConcurrentHashMap<String, Rider> riders = new ConcurrentHashMap<>();
        private ConcurrentHashMap<String, Driver> drivers = new ConcurrentHashMap<>();
        private ConcurrentHashMap<String, Ride> rides = new ConcurrentHashMap<>();
        private ConcurrentHashMap<String, Payment> payments = new ConcurrentHashMap<>();
        private ConcurrentHashMap<String, String> idempotency = new ConcurrentHashMap<>();
        private ConcurrentHashMap<String, Account> accounts = new ConcurrentHashMap<>();
        private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
            input.defaultReadObject();
            if (riders == null) riders = new ConcurrentHashMap<>();
            if (drivers == null) drivers = new ConcurrentHashMap<>();
            if (rides == null) rides = new ConcurrentHashMap<>();
            if (payments == null) payments = new ConcurrentHashMap<>();
            if (idempotency == null) idempotency = new ConcurrentHashMap<>();
            if (accounts == null) accounts = new ConcurrentHashMap<>();
        }
    }
}
