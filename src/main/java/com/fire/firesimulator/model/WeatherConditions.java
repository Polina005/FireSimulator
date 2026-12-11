
package com.fire.firesimulator.model;

public class WeatherConditions {

    public enum Humidity {
        LOW, NORMAL, HIGH
    }

    public enum Temperature {
        LOW, MEDIUM, HIGH
    }

    public enum WindDirection {
        NORTH, NORTH_EAST, EAST, SOUTH_EAST,
        SOUTH, SOUTH_WEST, WEST, NORTH_WEST
    }

    private Humidity humidity;
    private Temperature temperature;
    private int windSpeed;
    private WindDirection windDirection;

    public WeatherConditions() {
        this.humidity = Humidity.NORMAL;
        this.temperature = Temperature.MEDIUM;
        this.windSpeed = 0;
        this.windDirection = WindDirection.NORTH;
    }

    public WeatherConditions(Humidity humidity,
                             Temperature temperature,
                             int windSpeed,
                             WindDirection windDirection) {
        this.humidity = humidity;
        this.temperature = temperature;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
    }

    public Humidity getHumidity() {
        return humidity;
    }

    public void setHumidity(Humidity humidity) {
        this.humidity = humidity;
    }

    public Temperature getTemperature() {
        return temperature;
    }

    public void setTemperature(Temperature temperature) {
        this.temperature = temperature;
    }

    public int getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(int windSpeed) {
        this.windSpeed = windSpeed;
    }

    public WindDirection getWindDirection() {
        return windDirection;
    }

    public void setWindDirection(WindDirection windDirection) {
        this.windDirection = windDirection;
    }
}
