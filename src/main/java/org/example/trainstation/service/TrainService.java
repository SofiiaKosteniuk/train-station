package org.example.trainstation.service;

import org.example.trainstation.model.Train;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class TrainService {
    private final List<Train> trains = new ArrayList<>();
    private final String FILE_PATH = "trains.txt";
    private final Random random = new Random();

    public TrainService() {
        if (!loadFromFile()) {
            // Базові рейси з готовими коліями
            addTrain(new Train("716Л", "Львів", "Київ", LocalTime.of(16, 12), LocalTime.of(21, 40), "Пл. 1, кол. 2"));
            addTrain(new Train("105К", "Київ", "Одеса", LocalTime.of(21, 15), LocalTime.of(06, 12), "Пл. 2, кол. 4"));
        }
    }

    public void addTrain(Train train) {
        // ЗАХИСТ ВІД ДУБЛІКАТІВ: якщо такий номер поїзда вже є, просто виходимо і нічого не додаємо
        boolean exists = trains.stream().anyMatch(t -> t.getTrainNumber().equalsIgnoreCase(train.getTrainNumber().trim()));
        if (exists) return;
        // Якщо колія не задана (прийшла з форми), генеруємо автоматично
        if (train.getTrackNumber() == null || train.getTrackNumber().isEmpty()) {
            train.setTrackNumber(generateRandomTrack());
        }

        trains.add(train);

        // Дзеркальний рейс
        String returnNumber = generateReturnTrainNumber(train.getTrainNumber());
        long durationMinutes = java.time.Duration.between(train.getDepartureTime(), train.getArrivalTime()).toMinutes();
        if (durationMinutes < 0) durationMinutes += 24 * 60;

        int breakHours = (durationMinutes > 420) ? (8 + random.nextInt(3) * 2) : (3 + random.nextInt(3));

        LocalTime returnDeparture = train.getArrivalTime().plusHours(breakHours);
        LocalTime returnArrival = returnDeparture.plusMinutes(durationMinutes);

        // Для зворотного рейсу генеруємо іншу випадкову колію
        Train returnTrain = new Train(
                returnNumber,
                train.getDestinationStation(),
                train.getFromStation(),
                returnDeparture,
                returnArrival,
                generateRandomTrack()
        );

        trains.add(returnTrain);
        saveToFile();
    }

    // Хелпер для створення красивого номера колії
    private String generateRandomTrack() {
        int platform = 1 + random.nextInt(3); // Перон 1, 2 або 3
        int track = (platform * 2) - random.nextInt(2); // Колії відповідно 1-6
        return "Пл. " + platform + ", кол. " + track;
    }

    private String generateReturnTrainNumber(String baseNumber) {
        try {
            String digits = baseNumber.replaceAll("\\D+", "");
            String letters = baseNumber.replaceAll("\\d+", "");
            if (!digits.isEmpty()) {
                int num = Integer.parseInt(digits);
                int returnNum = (num % 2 == 0) ? num - 1 : num + 1;
                return String.format("%03d%s", returnNum, letters);
            }
        } catch (Exception e) {
            return baseNumber + "З";
        }
        return baseNumber + "-ЗВР";
    }

    public List<Train> getAllTrains() { return trains; }

    public List<Train> getTrainsByNumber(String trainNumber) {
        if (trainNumber == null || trainNumber.trim().isEmpty()) return trains;
        return trains.stream().filter(t -> t.getTrainNumber().equalsIgnoreCase(trainNumber.trim())).collect(Collectors.toList());
    }

    public List<Train> getTrainsByDestination(String destination) {
        if (destination == null || destination.trim().isEmpty()) return trains;
        return trains.stream().filter(t -> t.getDestinationStation().toLowerCase().contains(destination.toLowerCase().trim())).collect(Collectors.toList());
    }

    public void deleteTrain(String trainNumber) {
        trains.removeIf(t -> t.getTrainNumber().equalsIgnoreCase(trainNumber.trim()));
        saveToFile();
    }

    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (Train t : trains) {
                writer.println(t.getTrainNumber() + ";" + t.getFromStation() + ";" + t.getDestinationStation() + ";" + t.getDepartureTime() + ";" + t.getArrivalTime() + ";" + t.getTrackNumber());
            }
        } catch (IOException e) {
            System.err.println("Помилка запису: " + e.getMessage());
        }
    }

    private boolean loadFromFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) return false;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 6) { // Тепер очікуємо 6 елементів
                    trains.add(new Train(parts[0], parts[1], parts[2], LocalTime.parse(parts[3]), LocalTime.parse(parts[4]), parts[5]));
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}