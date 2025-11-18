package com.restaurant.luch.controller;

import com.restaurant.luch.model.Order;
import com.restaurant.luch.model.User;
import com.restaurant.luch.service.RestaurantService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

/**
 * Контроллер для оформления заказа
 */
public class CheckoutController {
    @FXML private Label orderTotalLabel;
    @FXML private TextField deliveryAddressField;
    @FXML private TextField phoneField;
    @FXML private RadioButton cardPaymentRadio;
    @FXML private RadioButton cashPaymentRadio;
    @FXML private TextArea specialRequestsArea;
    @FXML private Button checkoutButton;

    private Order order;
    private User currentUser;
    private RestaurantService restaurantService;

    @FXML
    public void initialize() {
        restaurantService = RestaurantService.getInstance();

        // Настройка RadioButton группы
        ToggleGroup paymentGroup = new ToggleGroup();
        cardPaymentRadio.setToggleGroup(paymentGroup);
        cashPaymentRadio.setToggleGroup(paymentGroup);
        cashPaymentRadio.setSelected(true);

        checkoutButton.setOnAction(e -> handleCheckout());
    }

    public void setOrder(Order order) {
        this.order = order;
        if (orderTotalLabel != null) {
            orderTotalLabel.setText(String.format("%.2f ₽", order.getTotalAmount()));
        }
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        if (currentUser != null) {
            deliveryAddressField.setText(currentUser.getAddress());
            phoneField.setText(currentUser.getPhone());
        }
    }

    /**
     * Завершить заказ
     */
    @FXML
    private void handleCheckout() {
        String address = deliveryAddressField.getText().trim();
        String phone = phoneField.getText().trim();

        if (address.isEmpty() || phone.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Ошибка", "Заполните адрес и номер телефона");
            return;
        }

        // Обновляем данные пользователя
        if (currentUser != null) {
            currentUser.setAddress(address);
            currentUser.setPhone(phone);
        }

        // Определяем способ оплаты
        String paymentMethod = cardPaymentRadio.isSelected() ? "CARD" : "CASH";

        // Установка данных заказа
        order.setDeliveryAddress(address);
        order.setPhoneNumber(phone);
        order.setPaymentMethod(paymentMethod);
        order.setStatus("CONFIRMED");
        order.setSpecialRequests(specialRequestsArea.getText());

        // Добавляем заказ в сервис
        restaurantService.addOrder(order);

        showAlert(Alert.AlertType.INFORMATION, "✓ УСПЕШНО",
                "Заказ оформлен!\n\n" +
                        "Сумма: " + String.format("%.2f ₽", order.getTotalAmount()) + "\n" +
                        "Способ оплаты: " + (paymentMethod.equals("CARD") ? "💳 Карта" : "💵 Наличные") + "\n" +
                        "Адрес: " + address + "\n\n" +
                        "📍 Курьер прибудет в течение 30-40 минут");

        // Закрываем окно
        Stage stage = (Stage) checkoutButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) checkoutButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
