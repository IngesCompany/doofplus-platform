package com.ingescompany.doofplus.platform.shared.interfaces.rest;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Root of the RESTful API: whoever opens the URL of the platform lands on its Swagger UI documentation.
 */
@Hidden
@RestController
public class RootController {

    /**
     * Path of the Swagger UI documentation.
     */
    static final String DOCUMENTATION_PATH = "/swagger-ui/index.html";

    /**
     * Redirects the root of the platform to its documentation.
     * @return 302 to the Swagger UI.
     */
    @GetMapping("/")
    public ResponseEntity<Void> redirectToDocumentation() {
        return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, DOCUMENTATION_PATH).build();
    }
}
