package com.groid.cinematics.added.mebahel.api.config;

import java.util.Objects;

public record ValidationResult(boolean valid, String message) {
   public ValidationResult {
      message = (String)Objects.requireNonNullElse(message, "");
   }

   public static ValidationResult success() {
      return new ValidationResult(true, "");
   }

   public static ValidationResult error(String message) {
      return new ValidationResult(false, message);
   }
}
