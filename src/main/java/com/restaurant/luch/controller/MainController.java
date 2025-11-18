package com.restaurant.luch.controller;

import com.restaurant.luch.model.*;
import com.restaurant.luch.service.RestaurantService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Контроллер главного меню ресторана
 */
public class MainController implements Initializable {

    // ===== ГЛАВНЫЕ КОМПОНЕНТЫ =====
    @FXML private TabPane mainTabPane;
    @FXML private Tab menuTab;
    @FXML private Tab orderTab;
    @FXML private Tab bookingTab;
    @FXML private Tab profileTab;
    @FXML private Tab adminTab;
    @FXML private Label userInfoLabel;
    @FXML private Button logoutButton;

    // ===== ВКЛАДКА: МЕНЮ =====
    @FXML private TilePane menuContainer;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private TextField searchField;
    @FXML private Button searchButton;

    // ===== ВКЛАДКА: ЗАКАЗ =====
    @FXML private VBox orderItemsContainer;
    @FXML private Label orderTotalLabel;
    @FXML private Label itemsCountLabel;
    @FXML private Button checkoutButton;
    @FXML private Button clearOrderButton;

    // ===== ВКЛАДКА: БРОНИРОВАНИЕ =====
    @FXML private DatePicker bookingDatePicker;
    @FXML private ComboBox<String> timeComboBox;
    @FXML private ComboBox<Integer> guestsComboBox;
    @FXML private ComboBox<String> tableTypeComboBox;
    @FXML private TextArea bookingRequestsArea;
    @FXML private Button bookButton;
    @FXML private VBox bookingsHistoryContainer;

    // ===== ВКЛАДКА: ПРОФИЛЬ =====
    @FXML private Label profileNameLabel;
    @FXML private Label profileEmailLabel;
    @FXML private Label profilePhoneLabel;
    @FXML private Label profileAddressLabel;
    @FXML private VBox favoriteDishesContainer;
    @FXML private Button editProfileButton;

    // ===== ВКЛАДКА: АДМИНИСТРАТОР =====
    @FXML private TabPane adminTabPane;

    // Admin - Блюда
    @FXML private TextField dishNameField;
    @FXML private TextField dishDescField;
    @FXML private TextField dishPriceField;
    @FXML private ComboBox<String> dishCategoryCombo;
    @FXML private TextField dishCaloriesField;
    @FXML private Button addDishButton;
    @FXML private VBox adminDishesListContainer;

    // Admin - Категории
    @FXML private TextField categoryNameField;
    @FXML private Button addCategoryButton;
    @FXML private VBox categoriesListContainer;

    // Admin - Брони
    @FXML private VBox adminBookingsContainer;

    // ===== ПЕРЕМЕННЫЕ =====
    private RestaurantService restaurantService;
    private User currentUser;
    private Order currentOrder;
    private ObservableList<Dish> allDishes;
    private ObservableList<Booking> allBookings;
    private ObservableList<String> categories;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        restaurantService = RestaurantService.getInstance();
        currentUser = restaurantService.getCurrentUser();

        if (currentUser == null) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Пользователь не авторизован");
            return;
        }

        allDishes = restaurantService.getMenuItems();
        allBookings = restaurantService.getBookings();
        categories = restaurantService.getDishCategories();
        currentOrder = new Order(currentUser.getId(), "DELIVERY");

        initializeUI();
        initializeMenuTab();
        initializeOrderTab();
        initializeBookingTab();
        initializeProfileTab();

        // Админ-панель доступна только администраторам
        if (!currentUser.isAdmin()) {
            mainTabPane.getTabs().remove(adminTab);
        } else {
            initializeAdminTab();
        }
    }

    /**
     * ===== ИНИЦИАЛИЗАЦИЯ ИНТЕРФЕЙСА =====
     */
    private void initializeUI() {
        // Информация о пользователе
        userInfoLabel.setText("Пользователь: " + currentUser.getName());
        logoutButton.setOnAction(e -> handleLogout());
    }

    /**
     * ===== ВКЛАДКА: МЕНЮ =====
     */
    private void initializeMenuTab() {
        // Настройка фильтра категорий
        List<String> categoryList = new ArrayList<>();
        categoryList.add("Все");
        categoryList.addAll(restaurantService.getMenuCategories().subList(1, restaurantService.getMenuCategories().size()));
        categoryFilter.setItems(FXCollections.observableArrayList(categoryList));
        categoryFilter.setValue("Все");
        categoryFilter.setOnAction(e -> refreshMenuDisplay());

        // Настройка поиска
        searchButton.setOnAction(e -> refreshMenuDisplay());
        searchField.setOnKeyReleased(e -> refreshMenuDisplay());

        // Первоначальная загрузка меню
        refreshMenuDisplay();
    }

    /**
     * Обновление отображения меню
     */
    private void refreshMenuDisplay() {
        menuContainer.getChildren().clear();

        String selectedCategory = categoryFilter.getValue();
        String searchQuery = searchField.getText().trim();

        ObservableList<Dish> filteredDishes;

        if ("Все".equals(selectedCategory)) {
            filteredDishes = restaurantService.searchDishes(searchQuery);
        } else {
            filteredDishes = allDishes.stream()
                    .filter(d -> d.getCategory().equals(selectedCategory))
                    .filter(d -> searchQuery.isEmpty() ||
                            d.getName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                            d.getDescription().toLowerCase().contains(searchQuery.toLowerCase()))
                    .collect(Collectors.toCollection(FXCollections::observableArrayList));
        }

        for (Dish dish : filteredDishes) {
            VBox dishCard = createDishCard(dish);
            menuContainer.getChildren().add(dishCard);
        }
    }

    /**
     * Создание карточки блюда
     */
    private VBox createDishCard(Dish dish) {
        VBox card = new VBox();
        card.setStyle("-fx-border-color: #E8D8C8; -fx-border-width: 2; -fx-padding: 12; " +
                "-fx-spacing: 8; -fx-background-color: #FFFBF5; -fx-border-radius: 8;");
        card.setPrefWidth(200);
        card.setMaxWidth(200);
        card.setPadding(new Insets(10));

        // Название
        Label nameLabel = new Label(dish.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #5E5240;");
        nameLabel.setWrapText(true);

        // Описание
        Label descLabel = new Label(dish.getDescription());
        descLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #777; -fx-wrap-text: true;");
        descLabel.setWrapText(true);
        descLabel.setPrefHeight(30);

        // Цена и калории
        HBox infoBox = new HBox(10);
        Label priceLabel = new Label(String.format("%.0f ₽", dish.getPrice()));
        priceLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #C61C47;");

        Label caloriesLabel = new Label(String.format("%.0f ккал", dish.getCalories()));
        caloriesLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #999;");
        infoBox.getChildren().addAll(priceLabel, caloriesLabel);

        // Кнопки
        HBox buttonBox = new HBox(8);
        buttonBox.setPadding(new Insets(8, 0, 0, 0));

        Button addButton = new Button("+ Заказ");
        addButton.setStyle("-fx-background-color: #208080; -fx-text-fill: white; -fx-padding: 6 12; " +
                "-fx-font-size: 11; -fx-cursor: hand;");
        addButton.setOnAction(e -> addToOrder(dish));

        Button favoriteButton = new Button(currentUser.isFavoriteDish(dish.getId()) ? "❤ Люб." : "🤍 Люб.");
        favoriteButton.setStyle("-fx-padding: 6 10; -fx-font-size: 11; -fx-cursor: hand;");
        favoriteButton.setOnAction(e -> toggleFavorite(dish, favoriteButton));

        buttonBox.getChildren().addAll(addButton, favoriteButton);

        card.getChildren().addAll(nameLabel, descLabel, infoBox, buttonBox);
        return card;
    }

    /**
     * Добавление блюда в заказ
     */
    private void addToOrder(Dish dish) {
        // Проверяем, есть ли уже это блюдо в заказе
        for (OrderItem item : currentOrder.getItems()) {
            if (item.getDish().getId() == dish.getId()) {
                item.setQuantity(item.getQuantity() + 1);
                refreshOrderTab();
                return;
            }
        }

        // Если блюда нет, добавляем его
        OrderItem newItem = new OrderItem(dish, 1);
        currentOrder.addItem(newItem);
        refreshOrderTab();

        showAlert(Alert.AlertType.INFORMATION, "Успешно", "'" + dish.getName() + "' добавлено в заказ");
    }

    /**
     * Переключение избранного
     */
    private void toggleFavorite(Dish dish, Button button) {
        if (currentUser.isFavoriteDish(dish.getId())) {
            currentUser.removeFavoriteDish(dish.getId());
            button.setText("🤍 Люб.");
            showAlert(Alert.AlertType.INFORMATION, "Удалено", "Блюдо удалено из избранного");
        } else {
            currentUser.addFavoriteDish(dish.getId());
            button.setText("❤ Люб.");
            showAlert(Alert.AlertType.INFORMATION, "Добавлено", "Блюдо добавлено в избранное");
        }
    }

    /**
     * ===== ВКЛАДКА: ЗАКАЗ =====
     */
    private void initializeOrderTab() {
        checkoutButton.setOnAction(e -> handleCheckout());
        clearOrderButton.setOnAction(e -> clearOrder());
        refreshOrderTab();
    }

    /**
     * Обновление вкладки заказа
     */
    private void refreshOrderTab() {
        orderItemsContainer.getChildren().clear();

        if (currentOrder.getItems().isEmpty()) {
            Label emptyLabel = new Label("Заказ пуст");
            emptyLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #999;");
            orderItemsContainer.getChildren().add(emptyLabel);
        } else {
            for (OrderItem item : currentOrder.getItems()) {
                VBox itemBox = createOrderItemBox(item);
                orderItemsContainer.getChildren().add(itemBox);
            }
        }

        itemsCountLabel.setText("Товаров: " + currentOrder.getItems().size());
        orderTotalLabel.setText(String.format("Итого: %.2f ₽", currentOrder.getTotalAmount()));

        checkoutButton.setDisable(currentOrder.getItems().isEmpty());
    }

    /**
     * Создание элемента заказа
     */
    private VBox createOrderItemBox(OrderItem item) {
        VBox box = new VBox();
        box.setStyle("-fx-border-color: #E8D8C8; -fx-border-width: 1; -fx-padding: 10; " +
                "-fx-spacing: 5; -fx-background-color: #FFFBF5;");
        box.setPrefWidth(Double.MAX_VALUE);

        HBox topBox = new HBox(10);
        topBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label nameLabel = new Label(item.getDish().getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        Label priceLabel = new Label(String.format("%.2f ₽", item.getDish().getPrice()));
        priceLabel.setStyle("-fx-text-fill: #C61C47; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBox.getChildren().addAll(nameLabel, spacer, priceLabel);

        // Количество и удаление
        HBox bottomBox = new HBox(10);
        bottomBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Button minusBtn = new Button("−");
        minusBtn.setStyle("-fx-padding: 5 8; -fx-font-size: 12;");
        minusBtn.setOnAction(e -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
            } else {
                currentOrder.removeItem(item);
            }
            refreshOrderTab();
        });

        Label qtyLabel = new Label("Кол-во: " + item.getQuantity());
        qtyLabel.setStyle("-fx-font-size: 12;");

        Button plusBtn = new Button("+");
        plusBtn.setStyle("-fx-padding: 5 8; -fx-font-size: 12;");
        plusBtn.setOnAction(e -> {
            item.setQuantity(item.getQuantity() + 1);
            refreshOrderTab();
        });

        Button deleteBtn = new Button("✕ Удалить");
        deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 5 10;");
        deleteBtn.setOnAction(e -> {
            currentOrder.removeItem(item);
            refreshOrderTab();
        });

        bottomBox.getChildren().addAll(minusBtn, qtyLabel, plusBtn, spacer, deleteBtn);

        box.getChildren().addAll(topBox, bottomBox);
        return box;
    }

    /**
     * Очищение заказа
     */
    private void clearOrder() {
        if (currentOrder.getItems().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Заказ уже пуст");
            return;
        }

        currentOrder = new Order(currentUser.getId(), "DELIVERY");
        refreshOrderTab();
        showAlert(Alert.AlertType.INFORMATION, "Информация", "Заказ очищен");
    }

    /**
     * Оформление заказа
     */
    private void handleCheckout() {
        if (currentOrder.getItems().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Добавьте блюда в заказ");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/restaurant/luch/checkout-view.fxml"));
            Parent root = loader.load();

            CheckoutController controller = loader.getController();
            controller.setOrder(currentOrder);
            controller.setCurrentUser(currentUser);

            Stage checkoutStage = new Stage();
            checkoutStage.setTitle("Оформление заказа");
            checkoutStage.setScene(new Scene(root, 600, 600));
            checkoutStage.setResizable(false);
            checkoutStage.showAndWait();

            // После закрытия окна оформления - очищаем заказ
            currentOrder = new Order(currentUser.getId(), "DELIVERY");
            refreshOrderTab();

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть окно оформления заказа: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ===== ВКЛАДКА: БРОНИРОВАНИЕ =====
     */
    private void initializeBookingTab() {
        // Инициализация элементов
        bookingDatePicker.setValue(LocalDate.now().plusDays(1));
        bookingDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        timeComboBox.setItems(FXCollections.observableArrayList(restaurantService.getAvailableTimes()));
        timeComboBox.setValue("19:00");

        ObservableList<Integer> guests = FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8);
        guestsComboBox.setItems(guests);
        guestsComboBox.setValue(2);

        tableTypeComboBox.setItems(FXCollections.observableArrayList(restaurantService.getTableTypes()));
        tableTypeComboBox.setValue("Стандарт (2 персоны)");

        bookButton.setOnAction(e -> handleBooking());

        refreshBookingHistory();
    }

    /**
     * Бронирование столика
     */
    private void handleBooking() {
        LocalDate date = bookingDatePicker.getValue();
        String timeStr = timeComboBox.getValue();
        int guests = guestsComboBox.getValue();
        String tableType = tableTypeComboBox.getValue();
        String requests = bookingRequestsArea.getText().trim();

        LocalTime time = LocalTime.parse(timeStr);

        Booking booking = new Booking(
                currentUser.getId(),
                currentUser.getName(),
                currentUser.getPhone(),
                date,
                time,
                guests,
                tableType
        );
        booking.setSpecialRequests(requests);
        booking.setStatus("PENDING");

        restaurantService.addBooking(booking);
        allBookings = restaurantService.getBookings();

        showAlert(Alert.AlertType.INFORMATION, "Успешно",
                "Бронирование отправлено! Статус: ОЖИДАНИЕ ПОДТВЕРЖДЕНИЯ");

        // Очищаем форму
        bookingRequestsArea.clear();
        bookingDatePicker.setValue(LocalDate.now().plusDays(1));
        timeComboBox.setValue("19:00");
        guestsComboBox.setValue(2);
        tableTypeComboBox.setValue("Стандарт (2 персоны)");

        refreshBookingHistory();
    }

    /**
     * Обновление истории бронирований
     */
    private void refreshBookingHistory() {
        bookingsHistoryContainer.getChildren().clear();

        List<Booking> userBookings = allBookings.stream()
                .filter(b -> b.getUserId() == currentUser.getId())
                .collect(Collectors.toList());

        if (userBookings.isEmpty()) {
            Label emptyLabel = new Label("У вас нет бронирований");
            emptyLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #999;");
            bookingsHistoryContainer.getChildren().add(emptyLabel);
        } else {
            for (Booking booking : userBookings) {
                VBox bookingCard = createBookingCard(booking);
                bookingsHistoryContainer.getChildren().add(bookingCard);
            }
        }
    }

    /**
     * Создание карточки бронирования
     */
    private VBox createBookingCard(Booking booking) {
        VBox card = new VBox();
        card.setStyle("-fx-border-color: #E8D8C8; -fx-border-width: 1; -fx-padding: 10; " +
                "-fx-spacing: 5; -fx-background-color: #FFFBF5;");
        card.setPrefWidth(Double.MAX_VALUE);

        Label dateLabel = new Label(booking.getBookingDate() + " в " + booking.getBookingTime());
        dateLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        Label detailsLabel = new Label("Гостей: " + booking.getGuestsCount() + " | Стол: " + booking.getTableType());
        detailsLabel.setStyle("-fx-font-size: 11;");

        String statusColor = "PENDING".equals(booking.getStatus()) ? "#FFA500" :
                "CONFIRMED".equals(booking.getStatus()) ? "#4CAF50" : "#f44336";
        Label statusLabel = new Label("Статус: " + booking.getStatus());
        statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold; -fx-font-size: 11;");

        card.getChildren().addAll(dateLabel, detailsLabel, statusLabel);
        return card;
    }

    /**
     * ===== ВКЛАДКА: ПРОФИЛЬ =====
     */
    private void initializeProfileTab() {
        editProfileButton.setOnAction(e -> handleEditProfile());
        refreshProfileTab();
    }

    /**
     * Обновление профиля
     */
    private void refreshProfileTab() {
        profileNameLabel.setText("Имя: " + currentUser.getName());
        profileEmailLabel.setText("Email: " + currentUser.getEmail());
        profilePhoneLabel.setText("Телефон: " + currentUser.getPhone());
        profileAddressLabel.setText("Адрес доставки: " + currentUser.getAddress());

        refreshFavoriteDishes();
    }

    /**
     * Обновление любимых блюд
     */
    private void refreshFavoriteDishes() {
        favoriteDishesContainer.getChildren().clear();

        if (currentUser.getFavoriteDishIds().isEmpty()) {
            Label emptyLabel = new Label("Нет избранных блюд");
            emptyLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #999;");
            favoriteDishesContainer.getChildren().add(emptyLabel);
        } else {
            for (Integer dishId : currentUser.getFavoriteDishIds()) {
                Dish dish = allDishes.stream()
                        .filter(d -> d.getId() == dishId)
                        .findFirst()
                        .orElse(null);

                if (dish != null) {
                    VBox dishCard = createFavoriteDishCard(dish);
                    favoriteDishesContainer.getChildren().add(dishCard);
                }
            }
        }
    }

    /**
     * Создание карточки избранного блюда
     */
    private VBox createFavoriteDishCard(Dish dish) {
        VBox card = new VBox();
        card.setStyle("-fx-border-color: #E8D8C8; -fx-border-width: 1; -fx-padding: 10; " +
                "-fx-spacing: 5; -fx-background-color: #FFFBF5;");
        card.setPrefWidth(Double.MAX_VALUE);

        Label nameLabel = new Label(dish.getName());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        Label priceLabel = new Label(String.format("Цена: %.2f ₽", dish.getPrice()));
        priceLabel.setStyle("-fx-text-fill: #C61C47;");

        HBox buttonBox = new HBox(10);
        Button orderBtn = new Button("+ В заказ");
        orderBtn.setStyle("-fx-background-color: #208080; -fx-text-fill: white; -fx-padding: 6 12;");
        orderBtn.setOnAction(e -> addToOrder(dish));

        Button removeBtn = new Button("✕ Удалить");
        removeBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 6 12;");
        removeBtn.setOnAction(e -> {
            currentUser.removeFavoriteDish(dish.getId());
            refreshFavoriteDishes();
        });

        buttonBox.getChildren().addAll(orderBtn, removeBtn);
        card.getChildren().addAll(nameLabel, priceLabel, buttonBox);

        return card;
    }

    /**
     * Редактирование профиля
     */
    private void handleEditProfile() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Редактирование профиля");
        dialog.setHeaderText("Обновите ваши данные");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField nameField = new TextField(currentUser.getName());
        TextField phoneField = new TextField(currentUser.getPhone());
        TextField addressField = new TextField(currentUser.getAddress());

        grid.add(new Label("Имя:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Телефон:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("Адрес доставки:"), 0, 2);
        grid.add(addressField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            currentUser.setName(nameField.getText());
            currentUser.setPhone(phoneField.getText());
            currentUser.setAddress(addressField.getText());

            refreshProfileTab();
            showAlert(Alert.AlertType.INFORMATION, "Успех", "Профиль обновлен");
        }
    }

    /**
     * ===== ВКЛАДКА: АДМИНИСТРАТОР =====
     */
    private void initializeAdminTab() {
        // Инициализация категорий
        dishCategoryCombo.setItems(restaurantService.getDishCategories());

        addDishButton.setOnAction(e -> handleAddDish());
        addCategoryButton.setOnAction(e -> handleAddCategory());

        refreshAdminDishes();
        refreshAdminCategories();
        refreshAdminBookings();
    }

    /**
     * Добавление блюда админом
     */
    private void handleAddDish() {
        String name = dishNameField.getText().trim();
        String description = dishDescField.getText().trim();
        String priceStr = dishPriceField.getText().trim();
        String category = dishCategoryCombo.getValue();
        String caloriesStr = dishCaloriesField.getText().trim();

        if (name.isEmpty() || description.isEmpty() || priceStr.isEmpty() ||
                category == null || caloriesStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Заполните все поля");
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            double calories = Double.parseDouble(caloriesStr);

            Dish newDish = new Dish(0, name, description, price, category);
            newDish.setCalories(calories);
            restaurantService.addDish(newDish);

            dishNameField.clear();
            dishDescField.clear();
            dishPriceField.clear();
            dishCaloriesField.clear();
            dishCategoryCombo.setValue(null);

            refreshAdminDishes();
            showAlert(Alert.AlertType.INFORMATION, "Успех", "Блюдо добавлено!");
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Неверный формат числа");
        }
    }

    /**
     * Обновление списка блюд в админке
     */
    private void refreshAdminDishes() {
        adminDishesListContainer.getChildren().clear();

        for (Dish dish : allDishes) {
            HBox dishBox = new HBox(15);
            dishBox.setStyle("-fx-border-color: #E8D8C8; -fx-border-width: 1; -fx-padding: 10; " +
                    "-fx-background-color: #FFFBF5;");
            dishBox.setPrefWidth(Double.MAX_VALUE);
            dishBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            VBox infoBox = new VBox(5);
            Label nameLabel = new Label(dish.getName() + " (" + dish.getCategory() + ")");
            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
            Label priceLabel = new Label(String.format("%.2f ₽", dish.getPrice()));
            priceLabel.setStyle("-fx-text-fill: #C61C47;");
            infoBox.getChildren().addAll(nameLabel, priceLabel);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button deleteBtn = new Button("✕ Удалить");
            deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 6 12;");
            deleteBtn.setOnAction(e -> {
                restaurantService.removeDish(dish);
                refreshAdminDishes();
                refreshMenuDisplay();
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Блюдо удалено");
            });

            dishBox.getChildren().addAll(infoBox, spacer, deleteBtn);
            adminDishesListContainer.getChildren().add(dishBox);
        }
    }

    /**
     * Добавление категории
     */
    private void handleAddCategory() {
        String categoryName = categoryNameField.getText().trim();
        if (categoryName.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Введите название категории");
            return;
        }

        restaurantService.addCategory(categoryName);
        categoryNameField.clear();
        refreshAdminCategories();
        dishCategoryCombo.setItems(restaurantService.getDishCategories());
        showAlert(Alert.AlertType.INFORMATION, "Успех", "Категория добавлена!");
    }

    /**
     * Обновление списка категорий
     */
    private void refreshAdminCategories() {
        categoriesListContainer.getChildren().clear();

        for (String category : restaurantService.getDishCategories()) {
            HBox categoryBox = new HBox();
            categoryBox.setStyle("-fx-padding: 8; -fx-spacing: 10;");

            Label label = new Label("• " + category);
            label.setStyle("-fx-font-size: 12;");

            categoryBox.getChildren().add(label);
            categoriesListContainer.getChildren().add(categoryBox);
        }
    }

    /**
     * Обновление бронирований в админке
     */
    private void refreshAdminBookings() {
        adminBookingsContainer.getChildren().clear();

        for (Booking booking : allBookings) {
            VBox bookingBox = new VBox(8);
            bookingBox.setStyle("-fx-border-color: #E8D8C8; -fx-border-width: 1; -fx-padding: 12; " +
                    "-fx-background-color: #FFFBF5; -fx-spacing: 8;");
            bookingBox.setPrefWidth(Double.MAX_VALUE);

            Label headerLabel = new Label(booking.getGuestName() + " - " + booking.getBookingDate() +
                    " " + booking.getBookingTime());
            headerLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

            Label detailsLabel = new Label("Гостей: " + booking.getGuestsCount() + " | Стол: " +
                    booking.getTableType() + " | Телефон: " + booking.getPhone());
            detailsLabel.setStyle("-fx-font-size: 11;");

            String statusColor = "PENDING".equals(booking.getStatus()) ? "#FFA500" :
                    "CONFIRMED".equals(booking.getStatus()) ? "#4CAF50" : "#f44336";
            Label statusLabel = new Label("Статус: " + booking.getStatus());
            statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold;");

            HBox buttonBox = new HBox(10);
            buttonBox.setPadding(new Insets(8, 0, 0, 0));

            Button confirmBtn = new Button("✓ Подтвердить");
            confirmBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 6 12;");
            confirmBtn.setOnAction(e -> {
                booking.setStatus("CONFIRMED");
                restaurantService.updateBooking(booking);
                refreshAdminBookings();
                showAlert(Alert.AlertType.INFORMATION, "Успех", "Бронирование подтверждено");
            });

            Button rejectBtn = new Button("✕ Отклонить");
            rejectBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 6 12;");
            rejectBtn.setOnAction(e -> {
                booking.setStatus("REJECTED");
                restaurantService.updateBooking(booking);
                refreshAdminBookings();
                showAlert(Alert.AlertType.INFORMATION, "Информация", "Бронирование отклонено");
            });

            buttonBox.getChildren().addAll(confirmBtn, rejectBtn);

            bookingBox.getChildren().addAll(headerLabel, detailsLabel, statusLabel, buttonBox);
            adminBookingsContainer.getChildren().add(bookingBox);
        }
    }

    /**
     * ===== ДОПОЛНИТЕЛЬНЫЕ МЕТОДЫ =====
     */

    /**
     * Выход из приложения
     */
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Подтверждение");
        alert.setHeaderText("Выход из приложения");
        alert.setContentText("Вы уверены, что хотите выйти?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            restaurantService.setCurrentUser(null);
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/restaurant/luch/auth-view.fxml"));
                Parent root = loader.load();
                Stage currentStage = (Stage) userInfoLabel.getScene().getWindow();
                currentStage.setScene(new Scene(root, 800, 600));
                currentStage.setTitle("Ресторан 'Луч' - Авторизация");
                currentStage.centerOnScreen();
            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось загрузить экран авторизации");
            }
        }
    }

    /**
     * Показание всплывающего окна
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
