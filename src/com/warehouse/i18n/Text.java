package com.warehouse.i18n;

/**
 * All texts of the menu interface in English and Uzbek, side by side.
 * <p>
 * {@code Text.PROFILE.get()} gives the text in the current {@link Language}. Texts with
 * {@code %s} or {@code %d} get their values as arguments: {@code Text.WELCOME.get("Ali")}.
 */
public enum Text {
    // banner
    VERSION("Version", "Versiya"),
    CREATED_ON("Created on", "Yaratilgan sana"),
    DEVELOPER("Developer", "Dasturchi"),

    // menus
    START_MENU("Welcome", "Xush kelibsiz"),
    SIGN_IN("Sign in", "Kirish"),
    SIGN_UP("Sign up", "Ro'yxatdan o'tish"),
    MAIN_MENU("Main menu", "Asosiy menyu"),
    PROFILE("Profile", "Profil"),
    PRODUCTS("Menu (products)", "Menyu (mahsulotlar)"),
    CONTACT("Contact", "Aloqa"),
    LANGUAGE("Language / Til", "Til / Language"),
    SIGN_OUT("Sign out", "Hisobdan chiqish"),
    EXIT("Exit", "Dasturdan chiqish"),
    BACK("Back", "Orqaga"),
    CLOTHES("Clothes", "Kiyimlar"),
    FOOTWEAR("Footwear", "Poyabzallar"),
    ALL_PRODUCTS("All products", "Barcha mahsulotlar"),
    STATISTICS("Statistics", "Statistika"),
    SHOW_ALL("Show all", "Hammasini ko'rsatish"),
    SEARCH("Search", "Qidirish"),
    FIND_BY_ID("Find by ID", "ID bo'yicha topish"),
    SORT_BY("Sort by", "Saralash"),
    CHEAPEST_FIRST("Price, cheapest first", "Narxi, arzonidan boshlab"),
    EXPENSIVE_FIRST("Price, most expensive first", "Narxi, qimmatidan boshlab"),

    // questions
    CHOOSE("Choose a number: ", "Raqamni tanlang: "),
    ASK_NAME("Your name: ", "Ismingiz: "),
    ASK_EMAIL("Email: ", "Email: "),
    ASK_PHONE("Phone (for example +998901234567): ", "Telefon (masalan +998901234567): "),
    ASK_NEW_PASSWORD("Password (at least 6 characters): ", "Parol (kamida 6 ta belgi): "),
    ASK_PASSWORD("Password: ", "Parol: "),
    ASK_ID("Product ID (for example C001): ", "Mahsulot ID raqami (masalan C001): "),
    SKIP_HINT("Answer what you know. Press Enter to skip a question.",
            "Bilganingizni yozing. Savolni o'tkazib yuborish uchun Enter bosing."),
    ASK_PRODUCT_NAME("Name (for example hoodie): ", "Nomi (masalan hoodie): "),
    ASK_BRAND("Brand (for example Nike): ", "Brend (masalan Nike): "),
    ASK_COLOR("Color (for example black): ", "Rangi, inglizcha (masalan black): "),
    ASK_GENDER("For whom (men, women, kids, unisex): ", "Kim uchun (men, women, kids, unisex): "),
    ASK_SIZE("Size (for example M or 42): ", "O'lchami (masalan M yoki 42): "),
    ASK_PRICE("Price from-to (for example 20-80): ", "Narxi, dan-gacha (masalan 20-80): "),

    // answers
    WELCOME("Welcome, %s!", "Xush kelibsiz, %s!"),
    SIGNED_OUT("You are signed out.", "Siz hisobdan chiqdingiz."),
    LANGUAGE_CHANGED("The language is now English.", "Til o'zbekchaga o'zgartirildi."),
    GOODBYE("Goodbye!", "Xayr!"),
    INPUT_ENDED("Input ended. Goodbye!", "Kiritish tugadi. Xayr!"),
    NOT_FOUND("No products found.", "Mahsulot topilmadi."),
    FOUND("Found %d product(s), %d item(s) in stock, total value %s",
            "%d ta mahsulot topildi, omborda %d dona, umumiy qiymati %s"),

    // table headers and labels
    ID("ID", "ID"),
    NAME("Name", "Nomi"),
    PERSON_NAME("Name", "Ism"),
    EMAIL("Email", "Email"),
    PHONE("Phone", "Telefon"),
    CATEGORY("Category", "Toifa"),
    CLOTHING("Clothing", "Kiyim"),
    SHOES("Footwear", "Poyabzal"),
    BRAND("Brand", "Brend"),
    TYPE("Type", "Turi"),
    COLOR("Color", "Rangi"),
    GENDER("Gender", "Kim uchun"),
    MEN("Men", "Erkaklar"),
    WOMEN("Women", "Ayollar"),
    KIDS("Kids", "Bolalar"),
    UNISEX("Unisex", "Uniseks"),
    SIZE("Size", "O'lcham"),
    PRICE("Price", "Narxi"),
    QUANTITY("Qty", "Soni"),
    TOTAL("Total", "Jami"),
    PRODUCT_COUNT("Products", "Mahsulotlar"),
    UNITS("Units", "Dona"),
    VALUE("Value", "Qiymati"),

    // errors
    ERROR("Error: ", "Xato: "),
    WRONG_CHOICE("Please enter a number from 0 to %d.", "Iltimos, 0 dan %d gacha raqam kiriting."),
    VALUE_REQUIRED("This cannot be empty.", "Bu maydon bo'sh bo'lmasligi kerak."),
    NO_QUOTES("Please do not use the \" character.", "Iltimos, \" belgisini ishlatmang."),
    TOO_LONG("the command is too long (more than %d characters).", "matn juda uzun (%d belgidan ko'p)."),
    INVALID_VALUE("Invalid value for '%1$s': %3$s", "'%1$s' uchun noto'g'ri qiymat: %2$s"),
    NO_DATA("Cannot get the data: %s", "Ma'lumotlarni ochib bo'lmadi: %s"),
    UNEXPECTED("Something went wrong while running this command. See the log for details.",
            "Kutilmagan xato yuz berdi. Tafsilotlar log faylida."),
    CRASH("Sorry, something went wrong and the application must stop. The details are saved in logs/app.log.",
            "Kechirasiz, xato yuz berdi va dastur to'xtaydi. Tafsilotlar logs/app.log faylida."),
    SIGN_IN_FIRST("Please sign in first.", "Avval hisobingizga kiring."),
    BAD_NAME("The name must not be empty or contain ';'.", "Ism bo'sh bo'lmasligi va ';' belgisi bo'lmasligi kerak."),
    BAD_EMAIL("This email address is not correct.", "Email manzil noto'g'ri."),
    BAD_PHONE("The phone number must have 7 to 15 digits.", "Telefon raqamida 7 tadan 15 tagacha raqam bo'lishi kerak."),
    SHORT_PASSWORD("The password must have at least 6 characters.", "Parol kamida 6 ta belgidan iborat bo'lishi kerak."),
    EMAIL_TAKEN("This email is already registered. Please sign in.", "Bu email ro'yxatdan o'tgan. Iltimos, kiring."),
    WRONG_LOGIN("Wrong email or password.", "Email yoki parol noto'g'ri.");

    private final String english;
    private final String uzbek;

    Text(String english, String uzbek) {
        this.english = english;
        this.uzbek = uzbek;
    }

    /**
     * @param values values for the placeholders of the text, if it has any
     * @return the text in the current language
     */
    public String get(Object... values) {
        return in(Language.getCurrent(), values);
    }

    String in(Language language, Object... values) {
        String text = switch (language) {
            case ENGLISH -> english;
            case UZBEK -> uzbek;
        };
        return values.length == 0 ? text : String.format(text, values);
    }
}
