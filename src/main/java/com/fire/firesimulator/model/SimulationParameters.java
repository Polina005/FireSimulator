
package com.fire.firesimulator.model;

public class SimulationParameters {

    private WeatherConditions weatherConditions;
    private int durationHours;
    private int stepMinutes;
    private boolean variableWind;
    private int ignitionRow;
    private int ignitionColumn;

    public SimulationParameters() {
        this.weatherConditions = new WeatherConditions();
        this.durationHours = 1;
        this.stepMinutes = 5;
        this.variableWind = false;
        this.ignitionRow = 15;
        this.ignitionColumn = 15;
    }

    public WeatherConditions getWeatherConditions() {
        return weatherConditions;
    }

    public void setWeatherConditions(WeatherConditions weatherConditions) {
        this.weatherConditions = weatherConditions;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(int durationHours) {
        if (durationHours != 1 && durationHours != 3
                && durationHours != 6 && durationHours != 12) {
            throw new IllegalArgumentException(
                    "Длительность должна быть 1, 3, 6 или 12 часов");
        }
        this.durationHours = durationHours;
    }

    public int getStepMinutes() {
        return stepMinutes;
    }

    public void setStepMinutes(int stepMinutes) {
        if (stepMinutes != 1 && stepMinutes != 5 && stepMinutes != 10) {
            throw new IllegalArgumentException(
                    "Шаг моделирования должен быть 1, 5 или 10 минут");
        }
        this.stepMinutes = stepMinutes;
    }

    public boolean isVariableWind() {
        return variableWind;
    }

    public void setVariableWind(boolean variableWind) {
        this.variableWind = variableWind;
    }

    public int getIgnitionRow() {
        return ignitionRow;
    }

    public void setIgnitionRow(int ignitionRow) {
        this.ignitionRow = ignitionRow;
    }

    public int getIgnitionColumn() {
        return ignitionColumn;
    }

    public void setIgnitionColumn(int ignitionColumn) {
        this.ignitionColumn = ignitionColumn;
    }

    public int getTotalSteps() {
        return durationHours * 60 / stepMinutes;
    }
}
