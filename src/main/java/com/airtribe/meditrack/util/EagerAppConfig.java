package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;

/**
 * Application configuration example using eager singleton initialization.
 */
public final class EagerAppConfig {
    private static final EagerAppConfig INSTANCE = new EagerAppConfig();

    private EagerAppConfig() {
    }

    public static EagerAppConfig getInstance() {
        return INSTANCE;
    }

    public double getConsultationFee() {
        return Constants.CONSULTATION_FEE;
    }

    public double getPremiumConsultationFee() {
        return Constants.PREMIUM_CONSULTATION_FEE;
    }
}
