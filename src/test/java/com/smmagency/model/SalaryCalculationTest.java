package com.smmagency.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class SalaryCalculationTest {

    @Test
    void socialMediaManagerGetsFollowerBonus() {
        Employee smm = new SocialMediaManager("A", "a@smm.kg", 2, 1000, "Instagram", 100_000);
        // 1000 base + 1000*0.05*2 experience + 100k/1000*2 followers
        assertEquals(1000 + 100 + 200, smm.calculateSalary(), 0.001);
    }

    @Test
    void followerBonusIsCapped() {
        Employee smm = new SocialMediaManager("A", "a@smm.kg", 0, 500, "TikTok", 10_000_000);
        assertEquals(500 + 800, smm.calculateSalary(), 0.001);
    }

    @Test
    void contentCreatorGetsBonusPerWeeklyVideo() {
        Employee creator = new ContentCreator("B", "b@smm.kg", 0, 600, "Reels", 5);
        assertEquals(600 + 150, creator.calculateSalary(), 0.001);
    }

    @Test
    void targetologistGetsBudgetAndConversionBonus() {
        Employee target = new Targetologist("C", "c@smm.kg", 0, 800, 2000, 4);
        assertEquals(800 + 60 + 80, target.calculateSalary(), 0.001);
    }

    @Test
    void experienceBonusStopsAfterTenYears() {
        Employee creator = new ContentCreator("D", "d@smm.kg", 25, 1000, "Photo", 0);
        assertEquals(1000 + 500, creator.calculateSalary(), 0.001);
    }

    @Test
    void factoryCreatesRightSubclass() {
        assertInstanceOf(Targetologist.class, EmployeeFactory.create(Role.TARGETOLOGIST));
    }
}
