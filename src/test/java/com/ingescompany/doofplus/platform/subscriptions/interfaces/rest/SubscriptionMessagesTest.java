package com.ingescompany.doofplus.platform.subscriptions.interfaces.rest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Locale;
import java.util.ResourceBundle;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * The details of the subscription errors are message keys, so each key must have its English and Spanish text.
 */
class SubscriptionMessagesTest {

    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    @ParameterizedTest
    @ValueSource(strings = {
            "subscription.error.notPending",
            "subscription.error.notCurrent",
            "subscription.error.notActive",
            "subscription.error.notPayable",
            "subscription.error.alreadySubscribed",
            "payment.error.notPending",
            "payment.error.testDeclined"
    })
    void eachSubscriptionMessageKeyShouldHaveEnglishAndSpanishText(String key) {
        var english = ResourceBundle.getBundle("messages", Locale.ENGLISH, NO_FALLBACK);
        var spanish = ResourceBundle.getBundle("messages", Locale.forLanguageTag("es"), NO_FALLBACK);

        assertThat(english.getString(key)).isNotBlank();
        assertThat(spanish.getString(key)).isNotBlank().isNotEqualTo(english.getString(key));
    }
}
