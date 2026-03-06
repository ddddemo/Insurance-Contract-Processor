package uz.uzum.insurance.common;

import lombok.experimental.UtilityClass;
import uz.uzum.insurance.jwks.User;
import uz.uzum.insurance.message.Lang;

@UtilityClass
public class ThreadLocalSingleton {
    private static final ThreadLocal<User> USER = ThreadLocal.withInitial(() -> new User("customerId", "pinfl", "phone", null));
    private static final ThreadLocal<Lang> LANG_LOCAL = ThreadLocal.withInitial(() -> Lang.RU);

    public static void remove() {
        ThreadLocalSingleton.USER.remove();
    }

    public static User getUser() {
        return USER.get();
    }

    public static void setUser(User user) {
        ThreadLocalSingleton.USER.set(user);
    }

    public static Lang getLang() {
        return ThreadLocalSingleton.LANG_LOCAL.get();
    }

    public static void setLang(Lang lang) {
        ThreadLocalSingleton.LANG_LOCAL.set(lang);
    }
}
