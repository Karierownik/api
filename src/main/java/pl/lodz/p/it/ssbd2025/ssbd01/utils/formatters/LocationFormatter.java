package pl.lodz.p.it.ssbd2025.ssbd01.utils.formatters;

public class LocationFormatter {

    public static String unifyLocationName(String locationName) {

        if (locationName == null || locationName.isEmpty()) {
            return "";
        }

        String[] words = locationName.split(" ");
        StringBuilder validatedName = new StringBuilder();
        for (String word : words) {
            String[] subWords = word.split("-");
            for (int i = 0; i < subWords.length; i++) {
                if (i > 0) {
                    validatedName.append("-");
                }
                validatedName.append(Character.toUpperCase(subWords[i].charAt(0)))
                        .append(subWords[i].substring(1).toLowerCase());
            }
            validatedName.append(" ");
        }
        return validatedName.toString().trim();
    }
}