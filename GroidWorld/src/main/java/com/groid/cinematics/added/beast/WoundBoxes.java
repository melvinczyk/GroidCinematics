package com.groid.cinematics.added.beast;

import java.util.List;

/** A beast's hit boxes as the wound skin sees them: how many, and the model bones each covers ({@link MultipartWounds}, the Royals' {@code RoyalWounds}). */
public interface WoundBoxes {
    int size();

    List<String> bones(int i);
}
