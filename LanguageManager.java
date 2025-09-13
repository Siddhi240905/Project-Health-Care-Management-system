package lang;

import java.util.Locale;
import java.util.ResourceBundle;

public class LanguageManager {

    private static ResourceBundle bundle;

    // Set language based on language code (e.g., "en", "hi")
    public static void setLanguage(String langCode) {
        Locale locale = new Locale(langCode);
        bundle = ResourceBundle.getBundle("lang.messages", locale);
    }

    // Get translated string for the given key
    public static String getString(String key) {
        if (bundle == null) {
            setLanguage("en"); // default to English if not yet set
        }
        return bundle.getString(key);
    }
}
