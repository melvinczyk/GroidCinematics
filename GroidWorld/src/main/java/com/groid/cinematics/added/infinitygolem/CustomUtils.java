package com.groid.cinematics.added.infinitygolem;

public class CustomUtils {
    public static int[] extractRGBFromUUID(String mobUUID) {
        int[] numbers = new int[3];
        int index = 0;
        for (char ch : mobUUID.toCharArray()) {
            if (!Character.isDigit(ch) && (ch < 'a' || ch > 'f')) continue;
            int num = Character.digit(ch, 16);
            if (index >= 3) continue;
            numbers[index] = num * 16 % 256;
            ++index;
        }
        return numbers;
    }
}

