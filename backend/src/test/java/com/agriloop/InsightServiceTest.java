package com.agriloop;

import com.agriloop.service.InsightService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InsightServiceTest {

    @Test
    void haversineKarnalToPanipatIsAbout45Km() {
        double km = InsightService.haversineKm(29.6857, 76.9905, 29.3909, 76.9635);
        assertTrue(km > 30 && km < 40, "distance was " + km);
    }

    @Test
    void roundingWorks() {
        assertEquals(1.46, InsightService.round2(1.4600001), 1e-9);
    }
}
