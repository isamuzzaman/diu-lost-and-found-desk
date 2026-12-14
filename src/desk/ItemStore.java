package desk;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

final class ItemStore {
    private final Path file;
    private List<Item> items;

    ItemStore(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        items = read();
    }

    List<Item> items() {
        return List.copyOf(items);
    }

    Item add(String name, String category, String location, LocalDate date) throws IOException {
        name = name.strip();
        category = category.strip();
        location = location.strip();
        if (name.isEmpty() || category.isEmpty() || location.isEmpty()) {
            throw new IllegalArgumentException("Enter an item name, category and found location.");
        }
        if (name.length() > 80 || location.length() > 100) {
            throw new IllegalArgumentException("Use up to 80 characters for the name and 100 for the location.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("The found date cannot be in the future.");
        }
        int id = items.isEmpty() ? 1 : items.get(items.size() - 1).id() + 1;
        Item item = new Item(id, name, category, location, date, null);
        List<Item> updated = new ArrayList<>(items);
        updated.add(item);
        save(updated);
        return item;
    }

    void markReturned(int id) throws IOException {
        List<Item> updated = new ArrayList<>(items);
        for (int i = 0; i < updated.size(); i++) {
            Item item = updated.get(i);
            if (item.id() == id && !item.isReturned()) {
                updated.set(i, item.markReturned(LocalDate.now()));
                save(updated);
                return;
            }
        }
        throw new IllegalArgumentException("That item is already returned or is no longer listed.");
    }

    private List<Item> read() throws IOException {
        if (Files.notExists(file)) {
            return new ArrayList<>();
        }
        var data = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            data.load(reader);
            int count = Integer.parseInt(data.getProperty("count"));
            if (count < 0 || count > data.size() / 5) {
                throw new IllegalArgumentException("Invalid item count");
            }
            List<Item> loaded = new ArrayList<>();
            for (int id = 1; id <= count; id++) {
                String key = id + ".";
                String returned = data.getProperty(key + "returned", "");
                loaded.add(new Item(id, required(data, key + "name"), required(data, key + "category"),
                        required(data, key + "location"), LocalDate.parse(required(data, key + "found")),
                        returned.isEmpty() ? null : LocalDate.parse(returned)));
            }
            return loaded;
        } catch (RuntimeException error) {
            throw new IOException("The inventory file could not be read: " + file, error);
        }
    }

    private static String required(Properties data, String key) {
        String value = data.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing " + key);
        }
        return value;
    }

    private void save(List<Item> updated) throws IOException {
        var data = new Properties();
        data.setProperty("count", Integer.toString(updated.size()));
        for (Item item : updated) {
            String key = item.id() + ".";
            data.setProperty(key + "name", item.name());
            data.setProperty(key + "category", item.category());
            data.setProperty(key + "location", item.location());
            data.setProperty(key + "found", item.foundOn().toString());
            data.setProperty(key + "returned", item.isReturned() ? item.returnedOn().toString() : "");
        }
        Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(file.getParent(), "inventory-", ".tmp");
        try {
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                data.store(writer, "DIU Lost and Found Desk");
            }
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            items = updated;
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
