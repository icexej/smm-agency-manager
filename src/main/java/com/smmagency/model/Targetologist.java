package com.smmagency.model;

import java.util.Locale;

/** Runs paid ads. Bonus: 3% of the managed ad budget + $20 per conversion-rate point. */
public class Targetologist extends Employee {

    private static final double BUDGET_SHARE = 0.03;
    private static final double BONUS_PER_CONVERSION_POINT = 20.0;

    private double adBudget;
    private double conversionRate;

    public Targetologist() {
    }

    public Targetologist(String fullName, String email, int experienceYears, double baseSalary,
                         double adBudget, double conversionRate) {
        super(fullName, email, experienceYears, baseSalary);
        this.adBudget = adBudget;
        this.conversionRate = conversionRate;
    }

    @Override
    public Role getRole() {
        return Role.TARGETOLOGIST;
    }

    @Override
    protected double roleBonus() {
        return adBudget * BUDGET_SHARE + conversionRate * BONUS_PER_CONVERSION_POINT;
    }

    @Override
    public String getSpecialization() {
        return String.format(Locale.US, "$%,.0f ad budget · %.1f%% conversion", adBudget, conversionRate);
    }

    public double getAdBudget() {
        return adBudget;
    }

    public void setAdBudget(double adBudget) {
        this.adBudget = adBudget;
    }

    public double getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(double conversionRate) {
        this.conversionRate = conversionRate;
    }
}
