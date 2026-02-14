package com.example.Dipl.Config;
public final class PhoneUtils {
    private PhoneUtils() {}

    public static String normalizeRuPhone(String input) {
        if (input == null) return null;

        // оставить только цифры
        String digits = input.replaceAll("\\D", "");

        // 8XXXXXXXXXX -> 7XXXXXXXXXX
        if (digits.length() == 11 && digits.startsWith("8")) {
            digits = "7" + digits.substring(1);
        }

        // иногда вводят 10 цифр без кода страны
        if (digits.length() == 10) {
            digits = "7" + digits;
        }

        if (digits.length() != 11 || !digits.startsWith("7")) {
            throw new IllegalArgumentException("Телефон должен быть в формате РФ: +7XXXXXXXXXX");
        }

        // +7 777 777 77 77
        return String.format("+%s %s %s %s %s",
                digits.substring(0, 1),
                digits.substring(1, 4),
                digits.substring(4, 7),
                digits.substring(7, 9),
                digits.substring(9, 11)
        );
    }
}
