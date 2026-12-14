package desk;

import java.time.LocalDate;

record Item(int id, String name, String category, String location, LocalDate foundOn, LocalDate returnedOn) {
    boolean isReturned() {
        return returnedOn != null;
    }

    Item markReturned(LocalDate date) {
        return new Item(id, name, category, location, foundOn, date);
    }
}
