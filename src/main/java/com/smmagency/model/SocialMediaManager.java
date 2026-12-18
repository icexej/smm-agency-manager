package com.smmagency.model;

import java.util.Locale;

/** Runs the client's accounts. Bonus: $2 per 1,000 followers, at most $800. */
public class SocialMediaManager extends Employee {

    private static final double BONUS_PER_THOUSAND = 2.0;
    private static final double MAX_BONUS = 800.0;

    private String platform;
    private int followersCount;

    public SocialMediaManager() {
    }

    public SocialMediaManager(String fullName, String email, int experienceYears, double baseSalary,
                              String platform, int followersCount) {
        super(fullName, email, experienceYears, baseSalary);
        this.platform = platform;
        this.followersCount = followersCount;
    }

    @Override
    public Role getRole() {
        return Role.SMM_MANAGER;
    }

    @Override
    protected double roleBonus() {
        return Math.min(followersCount / 1000.0 * BONUS_PER_THOUSAND, MAX_BONUS);
    }

    @Override
    public String getSpecialization() {
        return platform + " · " + String.format(Locale.US, "%,d", followersCount) + " followers";
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public int getFollowersCount() {
        return followersCount;
    }

    public void setFollowersCount(int followersCount) {
        this.followersCount = followersCount;
    }
}
