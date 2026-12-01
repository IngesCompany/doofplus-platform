package com.ingescompany.doofplus.platform.organizations.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Update user profile request resource: the notification preferences and the language.
 */
public record UpdateUserProfileResource(@Schema(example = "true") Boolean emailNotifications, @Schema(example = "true") Boolean inAppNotifications, @Schema(example = "es") String language) {
}
