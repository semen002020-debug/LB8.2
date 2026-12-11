import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BagFileReader {

    public List<Bag> readFromFile(String fileName) {
        List<Bag> bags = new ArrayList<>();

        // Используем try-with-resources, чтобы файл закрылся автоматически
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim(); // Убираем лишние пробелы по краям

                if (line.isEmpty()) {
                    continue; // Пустые строки просто пропускаем
                }

                // Разбиваем строку по разделителю ";"
                String[] parts = line.split(";");

                // Проверка 1: должно быть ровно 4 части
                if (parts.length != 4) {
                    System.out.println("[Ошибка в строке " + lineNumber + "] Неверное количество полей: " + line);
                    continue;
                }

                String tag = parts[0].trim();
                String flight = parts[1].trim();
                String weightStr = parts[2].trim();
                String fragileStr = parts[3].trim();

                // Проверка 2: бирка и рейс не должны быть пустыми
                if (tag.isEmpty() || flight.isEmpty()) {
                    System.out.println("[Ошибка в строке " + lineNumber + "] Пустая бирка или рейс: " + line);
                    continue;
                }

                // Проверка 3: пробуем превратить вес в число double
                double weight;
                try {
                    weight = Double.parseDouble(weightStr);
                    if (weight <= 0) {
                        System.out.println("[Ошибка в строке " + lineNumber + "] Вес должен быть больше 0: " + line);
                        continue;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("[Ошибка в строке " + lineNumber + "] Некорректный формат веса: " + line);
                    continue;
                }

                // Проверка 4: поле fragile должно быть строго "0" или "1"
                boolean fragile;
                if (fragileStr.equals("1")) {
                    fragile = true;
                } else if (fragileStr.equals("0")) {
                    fragile = false;
                } else {
                    System.out.println("[Ошибка в строке " + lineNumber + "] Хрупкость должна быть 0 или 1: " + line);
                    continue;
                }

                // Если все проверки прошли успешно — создаём объект и добавляем в список
                bags.add(new Bag(tag, flight, weight, fragile));
            }
        } catch (IOException e) {
            System.out.println("Критическая ошибка при чтении файла: " + e.getMessage());
        }

        return bags;
    }
}
