import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class BagTest {

    // Вспомогательный метод, чтобы не создавать список заново в каждом тесте
    private List<Bag> createSampleBags() {
        List<Bag> bags = new ArrayList<>();
        bags.add(new Bag("BG-1", "SU-100", 10.0, false));
        bags.add(new Bag("BG-2", "SU-100", 25.5, true));
        bags.add(new Bag("BG-3", "AF-200", 30.0, true));
        return bags;
    }

    // 1. Проверка обобщённого метода sum на обычном списке
    @Test
    void sumOfWeights() {
        List<Bag> bags = createSampleBags();
        Calculation<Bag> getWeight = bag -> bag.getWeight();

        double result = Main.sum(bags, getWeight);

        // 10.0 + 25.5 + 30.0 = 65.5 (1e-9 — допустимая погрешность для дробных чисел)
        assertEquals(65.5, result, 1e-9);
    }

    // 2. Проверка требования задания: для пустого списка сумма должна быть 0
    @Test
    void sumOfEmptyList() {
        List<Bag> emptyList = new ArrayList<>();
        Calculation<Bag> getWeight = bag -> bag.getWeight();

        double result = Main.sum(emptyList, getWeight);

        assertEquals(0.0, result, 1e-9);
    }

    // 3. Проверка фильтрации (Predicate) для обычного и завышенного порогов
    @Test
    void filterBagsByWeight() {
        List<Bag> bags = createSampleBags();

        Predicate<Bag> normalFilter = bag -> bag.getWeight() > 20.0;
        Predicate<Bag> extremeFilter = bag -> bag.getWeight() > 100.0;

        List<Bag> heavyBags = Main.filterBags(bags, normalFilter);
        List<Bag> emptyResult = Main.filterBags(bags, extremeFilter);

        // Тяжелее 20 кг должно быть 2 сумки (25.5 и 30.0)
        assertEquals(2, heavyBags.size());
        // Тяжелее 100 кг должно быть 0 сумок
        assertEquals(0, emptyResult.size());
    }

    // 4. Проверка сортировки по убыванию веса (weight ↓)
    @Test
    void sortBagsByWeightDescending() {
        List<Bag> bags = createSampleBags();
        bags.sort(Comparator.comparingDouble(Bag::getWeight).reversed());

        // На первом месте должен оказаться самый тяжёлый багаж (30.0 кг)
        assertEquals("BG-3", bags.get(0).getTag());
        assertEquals(30.0, bags.get(0).getWeight(), 1e-9);
        // На последнем — самый лёгкий (10.0 кг)
        assertEquals("BG-1", bags.get(2).getTag());
    }

    // 5. Проверка чтения нашего файла src/bags.txt
    @Test
    void readValidBagsFromFile() {
        BagFileReader reader = new BagFileReader();
        List<Bag> loadedBags = reader.readFromFile("src/bags.txt");

        // В нашем файле 13 строк, но 3 из них специально битые — должно загрузиться 10
        assertFalse(loadedBags.isEmpty());
        assertEquals(10, loadedBags.size());
    }
}
