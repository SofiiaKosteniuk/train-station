package org.example.trainstation.model;

import java.time.LocalTime;

public class Train {
    private String trainNumber;
    private String fromStation;
    private String destinationStation;
    private LocalTime departureTime;
    private LocalTime arrivalTime;
    private String trackNumber; // Нове поле

    public Train(String trainNumber, String fromStation, String destinationStation, LocalTime departureTime, LocalTime arrivalTime, String trackNumber) {
        this.trainNumber = trainNumber;
        this.fromStation = fromStation;
        this.destinationStation = destinationStation;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.trackNumber = trackNumber;
    }

    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }

    public String getFromStation() { return fromStation; }
    public void setFromStation(String fromStation) { this.fromStation = fromStation; }

    public String getDestinationStation() { return destinationStation; }
    public void setDestinationStation(String destinationStation) { this.destinationStation = destinationStation; }

    public LocalTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }

    public LocalTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getTrackNumber() { return trackNumber; }
    public void setTrackNumber(String trackNumber) { this.trackNumber = trackNumber; }
}