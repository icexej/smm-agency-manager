package com.smmagency.model;

/** Produces content. Bonus: $30 for every weekly video/post. */
public class ContentCreator extends Employee {

    private static final double BONUS_PER_WEEKLY_VIDEO = 30.0;

    private String contentType;
    private int weeklyVideos;

    public ContentCreator() {
    }

    public ContentCreator(String fullName, String email, int experienceYears, double baseSalary,
                          String contentType, int weeklyVideos) {
        super(fullName, email, experienceYears, baseSalary);
        this.contentType = contentType;
        this.weeklyVideos = weeklyVideos;
    }

    @Override
    public Role getRole() {
        return Role.CONTENT_CREATOR;
    }

    @Override
    protected double roleBonus() {
        return weeklyVideos * BONUS_PER_WEEKLY_VIDEO;
    }

    @Override
    public String getSpecialization() {
        return contentType + " · " + weeklyVideos + " per week";
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public int getWeeklyVideos() {
        return weeklyVideos;
    }

    public void setWeeklyVideos(int weeklyVideos) {
        this.weeklyVideos = weeklyVideos;
    }
}
