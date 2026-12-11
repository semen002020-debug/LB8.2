public class Bag {
    private String tag;        // Бирка багажа (идентификатор)
    private String flight;     // Номер рейса
    private double weight;     // Вес в кг
    private boolean fragile;   // Хрупкий ли багаж (true = 1, false = 0)

    public Bag(String tag, String flight, double weight, boolean fragile) {
        this.tag = tag;
        this.flight = flight;
        this.weight = weight;
        this.fragile = fragile;
    }

    // Геттеры для получения значений полей
    public String getTag() {
        return tag;
    }

    public String getFlight() {
        return flight;
    }

    public double getWeight() {
        return weight;
    }

    public boolean isFragile() {
        return fragile;
    }

    // Удобный вывод объекта при печати
    @Override
    public String toString() {
        String fragileText = fragile ? "да (1)" : "нет (0)";
        return "Бирка: " + tag + " | Рейс: " + flight + " | Вес: " + weight + " кг | Хрупкий: " + fragileText;
    }
}
