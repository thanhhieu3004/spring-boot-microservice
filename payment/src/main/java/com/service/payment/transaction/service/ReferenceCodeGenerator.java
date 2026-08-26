package com.service.payment.transaction.service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

@Component
public class ReferenceCodeGenerator {
    private final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final SecureRandom RANDOM = new SecureRandom();

    public String generate() {

        String date = LocalDate.now()
                .format(DateTimeFormatter.BASIC_ISO_DATE);

        StringBuilder random = new StringBuilder();

        for (int i = 0; i < 6; i++) {
            random.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }

        return "PAY" + date + random;
    }
}
