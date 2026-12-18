package glucotrack;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;

public class ReadingTools {

    public static Reading findById(ArrayList<Reading> list, int id) {
        int low = 0;
        int high = list.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            Reading r = list.get(mid);
            if (r.getId() == id) {
                return r;
            } else if (r.getId() < id) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }

    public static ArrayList<Reading> findByDate(ArrayList<Reading> list, LocalDate date) {
        ArrayList<Reading> found = new ArrayList<>();
        for (Reading r : list) {
            if (r.getDate().equals(date)) {
                found.add(r);
            }
        }
        return found;
    }

    public static ArrayList<Reading> sortByDate(ArrayList<Reading> list) {
        ArrayList<Reading> sorted = new ArrayList<>(list);
        for (int i = 0; i < sorted.size() - 1; i++) {
            for (int j = 0; j < sorted.size() - 1 - i; j++) {
                if (sorted.get(j).isNewerThan(sorted.get(j + 1))) {
                    Reading temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }
        return sorted;
    }

    public static LinkedList<Reading> getHistory(ArrayList<Reading> list) {
        LinkedList<Reading> history = new LinkedList<>();
        for (Reading r : sortByDate(list)) {
            history.addFirst(r);
        }
        return history;
    }
}
