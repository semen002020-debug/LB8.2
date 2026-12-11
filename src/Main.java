import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class Main {
    public static void main(String[] args) {
        // 1. Чтение файла в List<Bag>
        System.out.println("=== 1. ЧТЕНИЕ ФАЙЛА ===");
        BagFileReader fileReader = new BagFileReader();
        List<Bag> allBags = fileReader.readFromFile("src/bags.txt");
        System.out.println("Успешно загружено корректных записей: " + allBags.size());
        System.out.println();

        // 2. Группировка Map<String, List<Bag>> по полю flight (рейс)
        System.out.println("=== 2. ГРУППИРОВКА ПО РЕЙСАМ (Map) ===");
        Map<String, List<Bag>> bagsByFlight = new HashMap<>();

        for (Bag bag : allBags) {
            String flight = bag.getFlight();
            // Если такого рейса ещё нет в карте, создаём для него пустой список
            if (!bagsByFlight.containsKey(flight)) {
                bagsByFlight.put(flight, new ArrayList<>());
            }
            // Добавляем багаж в список нужного рейса
            bagsByFlight.get(flight).add(bag);
        }

        // Выводим результат группировки
        for (Map.Entry<String, List<Bag>> entry : bagsByFlight.entrySet()) {
            System.out.println("Рейс " + entry.getKey() + " -> единиц багажа: " + entry.getValue().size());
        }
        System.out.println();

        // 3. Set уникальных значений поля fragile и сравнение с размером списка
        System.out.println("=== 3. УНИКАЛЬНЫЕ ЗНАЧЕНИЯ FRAGILE (Set) ===");
        Set<Boolean> uniqueFragile = new HashSet<>();
        for (Bag bag : allBags) {
            uniqueFragile.add(bag.isFragile());
        }
        System.out.println("Уникальные значения поля fragile: " + uniqueFragile);
        System.out.println("Размер Set (" + uniqueFragile.size() + ") vs Размер List (" + allBags.size() + ")");
        System.out.println("Уникальных значений меньше, так как признак хрупкости принимает только 2 состояния.");
        System.out.println();

        // 4. Топ-3 по весу по убыванию (weight ↓) через Comparator
        System.out.println("=== 4. ТОП-3 САМЫХ ТЯЖЁЛЫХ БАГАЖА (Comparator) ===");
        // Делаем копию списка, чтобы не менять порядок в исходном списке
        List<Bag> sortedBags = new ArrayList<>(allBags);

        // Реализуем Comparator через ссылку на метод и переворачиваем для убывания (reversed)
        Comparator<Bag> weightDescComparator = Comparator.comparingDouble(Bag::getWeight).reversed();
        sortedBags.sort(weightDescComparator);

        // Выводим первые 3 элемента (или меньше, если в списке всего < 3 записей)
        int topCount = Math.min(3, sortedBags.size());
        for (int i = 0; i < topCount; i++) {
            System.out.println((i + 1) + " место: " + sortedBags.get(i));
        }
        System.out.println();

        System.out.println("=== 5. ФУНКЦИОНАЛЬНЫЕ ИНТЕРФЕЙСЫ И ЛЯМБДЫ ===");

        // 5.1. Predicate<Bag> — проверка, что вес превышает порог
        double normalThreshold = 20.0;  // Первый порог (даст непустой список)
        double extremeThreshold = 100.0; // Второй порог (даст пустой список)

        Predicate<Bag> isHeavyNormal = bag -> bag.getWeight() > normalThreshold;
        Predicate<Bag> isHeavyExtreme = bag -> bag.getWeight() > extremeThreshold;

        List<Bag> heavyBags = filterBags(allBags, isHeavyNormal);
        List<Bag> emptyHeavyBags = filterBags(allBags, isHeavyExtreme);

        System.out.println("Отобрано с весом > " + normalThreshold + " кг: " + heavyBags.size() + " шт.");
        System.out.println("Отобрано с весом > " + extremeThreshold + " кг: " + emptyHeavyBags.size() + " шт.");
        System.out.println();

        // 5.2. Function<Bag, String> и Consumer<String>
        Function<Bag, String> reportFormatter = bag ->
                "Отчёт -> Бирка: " + bag.getTag() + ", Вес: " + bag.getWeight() + " кг";
        Consumer<String> printer = System.out::println;

        System.out.println("Отчёт по отобранному тяжёлому багажу (> " + normalThreshold + " кг):");
        for (Bag bag : heavyBags) {
            String reportLine = reportFormatter.apply(bag); // Преобразуем объект в строку
            printer.accept(reportLine);                     // Выводим строку на экран
        }
        System.out.println();

        // 5.3. Свой интерфейс Calculation<Bag> и обобщённый метод sum
        Calculation<Bag> weightExtractor = bag -> bag.getWeight();

        double totalWeightAll = sum(allBags, weightExtractor);
        double totalWeightHeavy = sum(heavyBags, weightExtractor);
        double totalWeightEmpty = sum(emptyHeavyBags, weightExtractor);

        System.out.println("Общий вес всего багажа: " + totalWeightAll + " кг");
        System.out.println("Общий вес тяжёлого багажа (> " + normalThreshold + " кг): " + totalWeightHeavy + " кг");
        System.out.println("Общий вес для пустого списка (> " + extremeThreshold + " кг): " + totalWeightEmpty + " кг");
    }

    // Вспомогательный метод для фильтрации списка с помощью Predicate
    public static List<Bag> filterBags(List<Bag> source, Predicate<Bag> condition) {
        List<Bag> result = new ArrayList<>();
        for (Bag item : source) {
            if (condition.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    // Обобщённый метод расчёта суммы по заданию
    public static <T> double sum(List<T> values, Calculation<T> calculation) {
        double total = 0.0;
        for (T item : values) {
            total += calculation.calculate(item);
        }
        return total;
    }
}
