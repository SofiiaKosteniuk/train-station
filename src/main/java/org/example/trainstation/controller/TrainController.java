package org.example.trainstation.controller;

import org.example.trainstation.model.Train;
import org.example.trainstation.service.TrainService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalTime;
import java.util.List;

@Controller
public class TrainController {

    private final TrainService trainService;

    // Впровадження залежності сервісу через конструктор
    public TrainController(TrainService trainService) {
        this.trainService = trainService;
    }

    @GetMapping("/")
    public String index(
            @RequestParam(value = "tab", required = false, defaultValue = "all") String tab,
            @RequestParam(value = "searchNumber", required = false) String searchNumber,
            @RequestParam(value = "searchDestination", required = false) String searchDestination,
            Model model) {

        List<Train> filteredTrains;

        // Логіка фільтрації залежно від обраної вкладки пошуку
        if ("number".equals(tab) && searchNumber != null && !searchNumber.trim().isEmpty()) {
            filteredTrains = trainService.getTrainsByNumber(searchNumber);
            model.addAttribute("searchNumber", searchNumber);
        } else if ("destination".equals(tab) && searchDestination != null && !searchDestination.trim().isEmpty()) {
            filteredTrains = trainService.getTrainsByDestination(searchDestination);
            model.addAttribute("searchDestination", searchDestination);
        } else {
            // Якщо вкладка "all" або будь-яка інша — виводимо повний розклад
            filteredTrains = trainService.getAllTrains();
        }

        // Передаємо дані в Thymeleaf шаблон
        model.addAttribute("trains", filteredTrains);
        model.addAttribute("activeTab", tab);

        return "index"; // Ім'я нашого HTML-файлу шаблону (index.html)
    }

    @PostMapping("/add")
    public String addTrain(
            @RequestParam("trainNumber") String trainNumber,
            @RequestParam("fromStation") String fromStation,
            @RequestParam("destinationStation") String destinationStation,
            @RequestParam("departureTime") String departureTime,
            @RequestParam("arrivalTime") String arrivalTime) {

        try {
            // Валідація на порожні значення (безпека бізнес-логіки)
            if (trainNumber.trim().isEmpty() || fromStation.trim().isEmpty() || destinationStation.trim().isEmpty()) {
                return "redirect:/?tab=add&error=true";
            }

            // Створюємо новий об'єкт. Останній параметр (trackNumber) передаємо як порожній рядок "",
            // оскільки TrainService автоматично згенерує красивий випадковий перон та колію.
            Train newTrain = new Train(
                    trainNumber.trim(),
                    fromStation.trim(),
                    destinationStation.trim(),
                    LocalTime.parse(departureTime),
                    LocalTime.parse(arrivalTime),
                    ""
            );

            // Викликаємо сервіс, який додасть цей рейс та автоматично згенерує зворотний
            trainService.addTrain(newTrain);

            // Після успішного додавання перенаправляємо користувача на головну сторінку розкладу
            return "redirect:/?tab=all";

        } catch (Exception e) {
            // Якщо формат часу неправильний або сталася інша помилка — повертаємо на форму з помилкою
            return "redirect:/?tab=add&error=true";
        }
    }

    @PostMapping("/delete")
    public String deleteTrain(
            @RequestParam("trainNumber") String trainNumber,
            @RequestParam(value = "tab", defaultValue = "all") String tab) {

        // Видаляємо обраний поїзд із бази даних (файлу)
        trainService.deleteTrain(trainNumber);

        // Повертаємо користувача на ту саму вкладку, де він перебував
        return "redirect:/?tab=" + tab;
    }
}