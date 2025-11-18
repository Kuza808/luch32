package com.restaurant.luch.service;

import com.restaurant.luch.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис для работы с данными ресторана
 */
public class RestaurantService {
    private static RestaurantService instance;

    // Данные
    private ObservableList<User> users;
    private ObservableList<Dish> menuItems;
    private ObservableList<Booking> bookings;
    private ObservableList<Order> orders;
    private ObservableList<String> dishCategories;

    // Текущий пользователь
    private User currentUser;

    // Счётчики ID
    private int nextUserId = 100;
    private int nextDishId = 100;
    private int nextOrderId = 1000;
    private int nextBookingId = 500;

    /**
     * Получить единственный экземпляр сервиса (Singleton)
     */
    public static RestaurantService getInstance() {
        if (instance == null) {
            instance = new RestaurantService();
        }
        return instance;
    }

    /**
     * Приватный конструктор - инициализация данных
     */
    private RestaurantService() {
        initializeData();
    }

    /**
     * ===== ИНИЦИАЛИЗАЦИЯ ДАННЫХ =====
     */

    /**
     * Инициализация всех тестовых данных
     */
    private void initializeData() {
        initializeUsers();
        initializeCategories();
        initializeMenu();
        initializeBookings();
        initializeOrders();
    }

    /**
     * Инициализация пользователей
     */
    private void initializeUsers() {
        users = FXCollections.observableArrayList();

        // Тестовый пользователь
        User testUser = new User(1, "Иван Иванов", "guest@luch.ru", "+7 (999) 123-45-67",
                "ул. Ленина, 10, кв. 5", "123456", false);
        users.add(testUser);

        // Администратор
        User adminUser = new User(2, "Администратор", "admin@luch.ru", "+7 (999) 999-99-99",
                "ул. Советская, 1", "admin123", true);
        users.add(adminUser);

        nextUserId = 100;
    }

    /**
     * Инициализация категорий блюд
     */
    private void initializeCategories() {
        dishCategories = FXCollections.observableArrayList(
                "Закуски",
                "Основные блюда",
                "Салаты",
                "Супы",
                "Десерты",
                "Напитки"
        );
    }

    /**
     * Инициализация меню с блюдами
     */
    private void initializeMenu() {
        menuItems = FXCollections.observableArrayList();

        // ===== ЗАКУСКИ =====
        Dish bruschetta = createDish(
                "Брускетта с томатами",
                "Итальянские гренки с свежими томатами, базиликом и оливковым маслом",
                450, "Закуски", 280
        );
        bruschetta.setIngredients(Arrays.asList("Хлеб чиабатта", "Помидоры", "Базилик", "Чеснок", "Оливковое масло"));
        bruschetta.setCookingTime(10);
        menuItems.add(bruschetta);

        Dish tartar = createDish(
                "Татар из говядины",
                "Нежный татар из мраморной говядины с каперсами и луком",
                890, "Закуски", 320
        );
        tartar.setIngredients(Arrays.asList("Говядина премиум", "Каперсы", "Лук красный", "Яичный желток", "Соус Ворчестер"));
        tartar.setCookingTime(5);
        menuItems.add(tartar);

        Dish calamari = createDish(
                "Кальмары на гриле",
                "Нежные кальмары, приготовленные на гриле с чесноком и лимоном",
                720, "Закуски", 250
        );
        calamari.setIngredients(Arrays.asList("Кальмары", "Чеснок", "Лимон", "Оливковое масло", "Специи"));
        calamari.setCookingTime(12);
        menuItems.add(calamari);

        // ===== ОСНОВНЫЕ БЛЮДА =====
        Dish steak = createDish(
                "Стейк Рибай",
                "Мраморный стейк с розмарином, чесноком и овощами гриль",
                1850, "Основные блюда", 650
        );
        steak.setIngredients(Arrays.asList("Говядина Рибай", "Розмарин", "Чеснок", "Овощи сезонные", "Соус песто"));
        steak.setCookingTime(25);
        menuItems.add(steak);

        Dish salmon = createDish(
                "Лосось в цитрусовом соусе",
                "Филе лосося с апельсиновым соусом, булгуром и овощами",
                1250, "Основные блюда", 480
        );
        salmon.setIngredients(Arrays.asList("Лосось атлантический", "Апельсин", "Лимон", "Булгур", "Зелень"));
        salmon.setCookingTime(20);
        menuItems.add(salmon);

        Dish chicken = createDish(
                "Курица в сливочном соусе",
                "Нежное филе курицы с грибами в сливочном соусе",
                950, "Основные блюда", 420
        );
        chicken.setIngredients(Arrays.asList("Филе курицы", "Грибы белые", "Сливки", "Вино белое", "Травы"));
        chicken.setCookingTime(22);
        menuItems.add(chicken);

        Dish pasta = createDish(
                "Паста Карбонара",
                "Классическая паста с беконом, яйцом и пармезаном",
                820, "Основные блюда", 550
        );
        pasta.setIngredients(Arrays.asList("Паста", "Бекон", "Яйца", "Пармезан", "Чёрный перец"));
        pasta.setCookingTime(18);
        menuItems.add(pasta);

        // ===== САЛАТЫ =====
        Dish caesar = createDish(
                "Цезарь с креветками",
                "Классический салат Цезарь с тигровыми креветками и пармезаном",
                950, "Салаты", 380
        );
        caesar.setIngredients(Arrays.asList("Салат романо", "Креветки тигровые", "Пармезан", "Сухарики", "Соус Цезарь"));
        caesar.setCookingTime(8);
        menuItems.add(caesar);

        Dish greekSalad = createDish(
                "Греческий салат",
                "Свежий салат с помидорами, огурцами, фетой и маслинами",
                650, "Салаты", 280
        );
        greekSalad.setIngredients(Arrays.asList("Помидоры", "Огурцы", "Фета", "Маслины", "Оливковое масло"));
        greekSalad.setCookingTime(5);
        menuItems.add(greekSalad);

        Dish caprese = createDish(
                "Капрезе",
                "Салат с моцареллой, томатами, базиликом и оливковым маслом",
                780, "Салаты", 320
        );
        caprese.setIngredients(Arrays.asList("Моцарелла", "Помидоры", "Базилик", "Оливковое масло", "Бальзамик"));
        caprese.setCookingTime(3);
        menuItems.add(caprese);

        // ===== СУПЫ =====
        Dish mushroomSoup = createDish(
                "Крем-суп из белых грибов",
                "Ароматный крем-суп с белыми грибами и трюфельным маслом",
                650, "Супы", 290
        );
        mushroomSoup.setIngredients(Arrays.asList("Белые грибы", "Сливки", "Лук", "Чеснок", "Трюфельное масло"));
        mushroomSoup.setCookingTime(20);
        menuItems.add(mushroomSoup);

        Dish tomtomSoup = createDish(
                "Томатный суп с базиликом",
                "Нежный томатный суп со свежим базиликом и сливками",
                480, "Супы", 180
        );
        tomtomSoup.setIngredients(Arrays.asList("Томаты", "Базилик", "Сливки", "Лук", "Чеснок"));
        tomtomSoup.setCookingTime(18);
        menuItems.add(tomtomSoup);

        Dish borscht = createDish(
                "Борщ украинский",
                "Традиционный украинский борщ со сметаной",
                520, "Супы", 220
        );
        borscht.setIngredients(Arrays.asList("Свёкла", "Капуста", "Говядина", "Сметана", "Укроп"));
        borscht.setCookingTime(35);
        menuItems.add(borscht);

        // ===== ДЕСЕРТЫ =====
        Dish tiramisu = createDish(
                "Тирамису классический",
                "Итальянский десерт с маскарпоне, кофе и какао",
                550, "Десерты", 420
        );
        tiramisu.setIngredients(Arrays.asList("Маскарпоне", "Печенье савоярди", "Кофе эспрессо", "Какао", "Яйца"));
        tiramisu.setCookingTime(0);
        menuItems.add(tiramisu);

        Dish cheesecake = createDish(
                "Нью-Йорк чизкейк",
                "Классический нью-йоркский чизкейк с ягодным соусом",
                620, "Десерты", 480
        );
        cheesecake.setIngredients(Arrays.asList("Сливочный сыр", "Печенье", "Ягоды", "Сливки", "Ваниль"));
        cheesecake.setCookingTime(0);
        menuItems.add(cheesecake);

        Dish chocolate = createDish(
                "Шоколадный фондан",
                "Горячий шоколадный фондан с мороженым",
                480, "Десерты", 350
        );
        chocolate.setIngredients(Arrays.asList("Шоколад горький", "Масло сливочное", "Яйца", "Мука", "Мороженое"));
        chocolate.setCookingTime(12);
        menuItems.add(chocolate);

        // ===== НАПИТКИ =====
        Dish lemonade = createDish(
                "Домашний лимонад",
                "Освежающий лимонад с мятой и имбирём",
                350, "Напитки", 120
        );
        lemonade.setIngredients(Arrays.asList("Лимоны", "Мята", "Имбирь", "Мёд", "Содовая"));
        lemonade.setCookingTime(5);
        menuItems.add(lemonade);

        Dish smoothie = createDish(
                "Ягодный смузи",
                "Здоровый смузи из клубники, черники и йогурта",
                420, "Напитки", 200
        );
        smoothie.setIngredients(Arrays.asList("Клубника", "Черника", "Йогурт", "Мёд", "Лёд"));
        smoothie.setCookingTime(2);
        menuItems.add(smoothie);

        Dish coffee = createDish(
                "Капучино",
                "Классический итальянский капучино с молочной пеной",
                280, "Напитки", 80
        );
        coffee.setIngredients(Arrays.asList("Кофе", "Молоко", "Какао"));
        coffee.setCookingTime(3);
        menuItems.add(coffee);

        nextDishId = 100;
    }

    /**
     * Помощный метод для создания блюда
     */
    private Dish createDish(String name, String description, double price, String category, double calories) {
        Dish dish = new Dish(nextDishId++, name, description, price, category);
        dish.setCalories(calories);
        return dish;
    }

    /**
     * Инициализация бронирований
     */
    private void initializeBookings() {
        bookings = FXCollections.observableArrayList();

        Booking booking1 = new Booking(1, "Иван Иванов", "+7 (999) 123-45-67",
                LocalDate.now().plusDays(1), LocalTime.of(19, 0), 4, "Угловой (4 персоны)");
        booking1.setId(500);
        booking1.setStatus("CONFIRMED");
        bookings.add(booking1);

        Booking booking2 = new Booking(1, "Иван Иванов", "+7 (999) 123-45-67",
                LocalDate.now().plusDays(3), LocalTime.of(20, 0), 2, "Стандарт (2 персоны)");
        booking2.setId(501);
        booking2.setStatus("PENDING");
        bookings.add(booking2);

        nextBookingId = 502;
    }

    /**
     * Инициализация заказов
     */
    private void initializeOrders() {
        orders = FXCollections.observableArrayList();
        nextOrderId = 1000;
    }

    /**
     * ===== МЕТОДЫ РАБОТЫ С ПОЛЬЗОВАТЕЛЯМИ =====
     */

    /**
     * Получить пользователя по email
     */
    public User getUserByEmail(String email) {
        return users.stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst()
                .orElse(null);
    }

    /**
     * Добавить нового пользователя
     */
    public void addUser(User user) {
        users.add(user);
    }

    /**
     * Получить следующий ID пользователя
     */
    public int getNextUserId() {
        return nextUserId++;
    }

    /**
     * Получить текущего пользователя
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Установить текущего пользователя
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    /**
     * Получить список всех пользователей
     */
    public ObservableList<User> getUsers() {
        return users;
    }

    /**
     * ===== МЕТОДЫ РАБОТЫ С БЛЮДАМИ =====
     */

    /**
     * Получить все блюда в меню
     */
    public ObservableList<Dish> getMenuItems() {
        return menuItems;
    }

    /**
     * Добавить новое блюдо
     */
    public void addDish(Dish dish) {
        dish.setId(nextDishId++);
        menuItems.add(dish);
    }

    /**
     * Удалить блюдо
     */
    public void removeDish(Dish dish) {
        menuItems.remove(dish);
    }

    /**
     * Обновить блюдо
     */
    public void updateDish(Dish dish) {
        int index = menuItems.indexOf(dish);
        if (index >= 0) {
            menuItems.set(index, dish);
        }
    }

    /**
     * Получить блюдо по ID
     */
    public Dish getDishById(int id) {
        return menuItems.stream()
                .filter(d -> d.getId() == id)
                .findFirst()
                .orElse(null);
    }

    /**
     * Получить блюда по категории
     */
    public ObservableList<Dish> getDishesByCategory(String category) {
        if ("Все".equals(category)) {
            return menuItems;
        }
        return menuItems.filtered(dish -> dish.getCategory().equals(category));
    }

    /**
     * Поиск блюд
     */
    public ObservableList<Dish> searchDishes(String query) {
        if (query == null || query.trim().isEmpty()) {
            return menuItems;
        }
        String lowerQuery = query.toLowerCase();
        return menuItems.filtered(dish ->
                dish.getName().toLowerCase().contains(lowerQuery) ||
                        dish.getDescription().toLowerCase().contains(lowerQuery)
        );
    }

    /**
     * ===== МЕТОДЫ РАБОТЫ С КАТЕГОРИЯМИ =====
     */

    /**
     * Получить все категории
     */
    public ObservableList<String> getDishCategories() {
        return dishCategories;
    }

    /**
     * Добавить новую категорию
     */
    public void addCategory(String category) {
        if (!dishCategories.contains(category)) {
            dishCategories.add(category);
        }
    }

    /**
     * Получить список категорий для фильтра
     */
    public List<String> getMenuCategories() {
        List<String> list = new ArrayList<>();
        list.add("Все");
        list.addAll(dishCategories);
        return list;
    }

    /**
     * ===== МЕТОДЫ РАБОТЫ С БРОНИРОВАНИЯМИ =====
     */

    /**
     * Получить все бронирования
     */
    public ObservableList<Booking> getBookings() {
        return bookings;
    }

    /**
     * Добавить новое бронирование
     */
    public void addBooking(Booking booking) {
        booking.setId(nextBookingId++);
        bookings.add(booking);
    }

    /**
     * Обновить бронирование
     */
    public void updateBooking(Booking booking) {
        int index = bookings.indexOf(booking);
        if (index >= 0) {
            bookings.set(index, booking);
        }
    }

    /**
     * Получить бронирования пользователя
     */
    public List<Booking> getUserBookings(int userId) {
        return bookings.stream()
                .filter(b -> b.getUserId() == userId)
                .collect(Collectors.toList());
    }

    /**
     * ===== МЕТОДЫ РАБОТЫ С ЗАКАЗАМИ =====
     */

    /**
     * Получить все заказы
     */
    public ObservableList<Order> getOrders() {
        return orders;
    }

    /**
     * Добавить новый заказ
     */
    public void addOrder(Order order) {
        order.setId(nextOrderId++);
        orders.add(order);
    }

    /**
     * Получить заказы пользователя
     */
    public List<Order> getUserOrders(int userId) {
        return orders.stream()
                .filter(o -> o.getUserId() == userId)
                .collect(Collectors.toList());
    }

    /**
     * ===== СПРАВОЧНЫЕ ДАННЫЕ =====
     */

    /**
     * Получить доступное время для бронирования
     */
    public List<String> getAvailableTimes() {
        return Arrays.asList(
                "12:00", "13:00", "14:00", "15:00", "16:00", "17:00",
                "18:00", "19:00", "20:00", "21:00", "22:00"
        );
    }

    /**
     * Получить типы столов
     */
    public List<String> getTableTypes() {
        return Arrays.asList(
                "Стандарт (2 персоны)",
                "Угловой (4 персоны)",
                "Банкетный (6 персон)",
                "VIP (8 персон)"
        );
    }

    /**
     * Получить статистику ресторана
     */
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDishes", menuItems.size());
        stats.put("totalBookings", bookings.size());
        stats.put("totalOrders", orders.size());
        stats.put("totalUsers", users.size());
        stats.put("pendingBookings", bookings.stream().filter(b -> "PENDING".equals(b.getStatus())).count());
        stats.put("confirmedBookings", bookings.stream().filter(b -> "CONFIRMED".equals(b.getStatus())).count());
        return stats;
    }
}
