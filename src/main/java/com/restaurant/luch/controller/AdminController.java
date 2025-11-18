package com.restaurant.luch.controller;

import com.restaurant.luch.model.Booking;
import com.restaurant.luch.model.Dish;
import com.restaurant.luch.service.RestaurantService;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Контроллер для админ-панели
 */
public class AdminController {
    @FXML private TabPane adminTabPane;

    // Вкладка Блюда
    @FXML private TextField dishNameField;
    @FXML private TextField dishDescField;
    @FXML private TextField dishPriceField;
    @FXML private ComboBox<String> dishCategoryCombo;
    @FXML private TextField dishCaloriesField;
    @FXML private Button addDishButton;
    @FXML private VBox adminDishesListContainer;

    // Вкладка Категории
    @FXML private TextField categoryNameField;
    @FXML private Button addCategoryButton;
    @FXML private VBox categoriesListContainer;

    // Вкладка Брони
    @FXML private VBox adminBookingsContainer;

    private RestaurantService restaurantService;
    private ObservableList<Dish> dishes;
    private ObservableList<Booking> bookings;

    @FXML
    public void initialize() {
        restaurantService = RestaurantService.getInstance();
        dishes = restaurantService.getMenuItems();
        bookings = restaurantService.getBookings();

        // Инициализация категорий
        if (dishCategoryCombo != null) {
            dishCategoryCombo.setItems(restaurantService.getDishCategories());
        }

        if (addDishButton != null) {
            addDishButton.setOnAction(e -> handleAddDish());
        }

        if (addCategoryButton != null) {
            addCategoryButton.setOnAction(e -> handleAddCategory());
        }

        refreshAdminDishes();
        refreshAdminCategories();
        refreshAdminBookings();
    }

    /**
     * ===== ВКЛАДКА: БЛЮДА =====
     */

    /**
     * Добавление нового блюда
     */
    @FXML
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

            clearDishForm();
            refreshAdminDishes();
            showAlert(Alert.AlertType.INFORMATION, "Успех", "Блюдо добавлено!");
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Неверный формат числа");
        }
    }

    /**
     * Удаление блюда
     */
    private void handleDeleteDish(Dish dish) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удаление блюда");
        confirm.setContentText("Вы уверены, что хотите удалить блюдо '" + dish.getName() + "'?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            restaurantService.removeDish(dish);
            refreshAdminDishes();
            showAlert(Alert.AlertType.INFORMATION, "Успех", "Блюдо удалено!");
        }
    }

    /**
     * Обновление списка блюд в админке
     */
    private void refreshAdminDishes() {
        if (adminDishesListContainer == null) return;

        adminDishesListContainer.getChildren().clear();

        if (dishes.isEmpty()) {
            Label emptyLabel = new Label("Блюд не найдено");
            emptyLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #999;");
            adminDishesListContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Dish dish : dishes) {
            HBox dishBox = new HBox(15);
            dishBox.setStyle("-fx-border-color: #E8D8C8; -fx-border-width: 1; -fx-padding: 10; " +
                    "-fx-background-color: #FFFBF5; -fx-border-radius: 5;");
            dishBox.setPrefWidth(Double.MAX_VALUE);
            dishBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            dishBox.setSpacing(15);

            VBox infoBox = new VBox(5);
            Label nameLabel = new Label(dish.getName() + " (" + dish.getCategory() + ")");
            nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

            Label descLabel = new Label(dish.getDescription());
            descLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #777;");
            descLabel.setWrapText(true);

            Label priceLabel = new Label(String.format("Цена: %.2f ₽ | Калории: %.0f ккал",
                    dish.getPrice(), dish.getCalories()));
            priceLabel.setStyle("-fx-text-fill: #C61C47; -fx-font-weight: bold; -fx-font-size: 11;");
            infoBox.getChildren().addAll(nameLabel, descLabel, priceLabel);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button deleteBtn = new Button("✕ Удалить");
            deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 6 12; " +
                    "-fx-cursor: hand; -fx-font-size: 11;");
            deleteBtn.setOnAction(e -> handleDeleteDish(dish));

            dishBox.getChildren().addAll(infoBox, spacer, deleteBtn);
            adminDishesListContainer.getChildren().add(dishBox);
        }
    }

    /**
     * Очищение формы добавления блюда
     */
    private void clearDishForm() {
        dishNameField.clear();
        dishDescField.clear();
        dishPriceField.clear();
        dishCaloriesField.clear();
        dishCategoryCombo.setValue(null);
    }

    /**
     * ===== ВКЛАДКА: КАТЕГОРИИ =====
     */

    /**
     * Добавление категории
     */
    @FXML
    private void handleAddCategory() {
        String categoryName = categoryNameField.getText().trim();
        if (categoryName.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Введите название категории");
            return;
        }

        restaurantService.addCategory(categoryName);
        categoryNameField.clear();
        refreshAdminCategories();

        // Обновляем ComboBox с категориями
        if (dishCategoryCombo != null) {
            dishCategoryCombo.setItems(restaurantService.getDishCategories());
        }

        showAlert(Alert.AlertType.INFORMATION, "Успех", "Категория добавлена!");
    }

    /**
     * Обновление списка категорий
     */
    private void refreshAdminCategories() {
        if (categoriesListContainer == null) return;

        categoriesListContainer.getChildren().clear();

        if (restaurantService.getDishCategories().isEmpty()) {
            Label emptyLabel = new Label("Категорий не найдено");
            emptyLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #999;");
            categoriesListContainer.getChildren().add(emptyLabel);
            return;
        }

        for (String category : restaurantService.getDishCategories()) {
            HBox categoryBox = new HBox(15);
            categoryBox.setStyle("-fx-padding: 10; -fx-background-color: #F5F5F5; " +
                    "-fx-border-radius: 5; -fx-border-color: #E8D8C8;");
            categoryBox.setPrefWidth(Double.MAX_VALUE);
            categoryBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            Label label = new Label("📁 " + category);
            label.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");

            // Количество блюд в категории
            long dishCount = restaurantService.getMenuItems().stream()
                    .filter(d -> d.getCategory().equals(category))
                    .count();

            Label countLabel = new Label("(" + dishCount + " блюд)");
            countLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #999;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            categoryBox.getChildren().addAll(label, countLabel, spacer);
            categoriesListContainer.getChildren().add(categoryBox);
        }
    }

    /**
     * ===== ВКЛАДКА: БРОНИРОВАНИЯ =====
     */

    /**
     * Подтверждение бронирования
     */
    private void handleConfirmBooking(Booking booking) {
        booking.setStatus("CONFIRMED");
        restaurantService.updateBooking(booking);
        refreshAdminBookings();
        showAlert(Alert.AlertType.INFORMATION, "Успех",
                "Бронирование '" + booking.getGuestName() + "' подтверждено!");
    }

    /**
     * Отклонение бронирования
     */
    private void handleRejectBooking(Booking booking) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Отклонение бронирования");
        confirm.setContentText("Вы уверены, что хотите отклонить бронирование?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            booking.setStatus("REJECTED");
            restaurantService.updateBooking(booking);
            refreshAdminBookings();
            showAlert(Alert.AlertType.INFORMATION, "Информация", "Бронирование отклонено");
        }
    }

    /**
     * Обновление бронирований в админке
     */
    private void refreshAdminBookings() {
        if (adminBookingsContainer == null) return;

        adminBookingsContainer.getChildren().clear();

        if (bookings.isEmpty()) {
            Label emptyLabel = new Label("Бронирований не найдено");
            emptyLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #999;");
            adminBookingsContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Booking booking : bookings) {
            VBox bookingBox = createBookingCard(booking);
            adminBookingsContainer.getChildren().add(bookingBox);
        }
    }

    /**
     * Создание карточки бронирования
     */
    private VBox createBookingCard(Booking booking) {
        VBox card = new VBox(8);
        card.setStyle("-fx-border-color: #E8D8C8; -fx-border-width: 1; -fx-padding: 12; " +
                "-fx-background-color: #FFFBF5; -fx-spacing: 8; -fx-border-radius: 5;");
        card.setPrefWidth(Double.MAX_VALUE);

        // Заголовок
        Label headerLabel = new Label(booking.getGuestName() + " - " + booking.getBookingDate() +
                " " + booking.getBookingTime());
        headerLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        // Детали
        Label detailsLabel = new Label("Гостей: " + booking.getGuestsCount() + " | Стол: " +
                booking.getTableType() + " | Телефон: " + booking.getPhone());
        detailsLabel.setStyle("-fx-font-size: 11;");

        // Статус
        String statusColor = "PENDING".equals(booking.getStatus()) ? "#FFA500" :
                "CONFIRMED".equals(booking.getStatus()) ? "#4CAF50" : "#f44336";
        String statusText = "PENDING".equals(booking.getStatus()) ? "⏳ ОЖИДАЕТ" :
                "CONFIRMED".equals(booking.getStatus()) ? "✓ ПОДТВЕРЖДЕНО" : "✕ ОТКЛОНЕНО";
        Label statusLabel = new Label("Статус: " + statusText);
        statusLabel.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold; -fx-font-size: 11;");

        // Пожелания
        if (booking.getSpecialRequests() != null && !booking.getSpecialRequests().isEmpty()) {
            Label requestsLabel = new Label("Пожелания: " + booking.getSpecialRequests());
            requestsLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #666;");
            requestsLabel.setWrapText(true);
            card.getChildren().add(requestsLabel);
        }

        // Кнопки
        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(8, 0, 0, 0));

        Button confirmBtn = new Button("✓ Подтвердить");
        confirmBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-padding: 6 12; " +
                "-fx-cursor: hand; -fx-font-size: 11;");
        confirmBtn.setDisable("CONFIRMED".equals(booking.getStatus()) || "REJECTED".equals(booking.getStatus()));
        confirmBtn.setOnAction(e -> handleConfirmBooking(booking));

        Button rejectBtn = new Button("✕ Отклонить");
        rejectBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 6 12; " +
                "-fx-cursor: hand; -fx-font-size: 11;");
        rejectBtn.setDisable("CONFIRMED".equals(booking.getStatus()) || "REJECTED".equals(booking.getStatus()));
        rejectBtn.setOnAction(e -> handleRejectBooking(booking));

        buttonBox.getChildren().addAll(confirmBtn, rejectBtn);

        card.getChildren().addAll(headerLabel, detailsLabel, statusLabel, buttonBox);
        return card;
    }

    /**
     * ===== ДОПОЛНИТЕЛЬНЫЕ МЕТОДЫ =====
     */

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
