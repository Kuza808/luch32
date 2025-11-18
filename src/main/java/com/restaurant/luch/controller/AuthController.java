package com.restaurant.luch.controller;

import com.restaurant.luch.model.User;
import com.restaurant.luch.service.RestaurantService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Контроллер для окна авторизации и регистрации
 */
public class AuthController {
    @FXML private TabPane authTabPane;
    @FXML private TextField loginEmailField;
    @FXML private PasswordField loginPasswordField;
    @FXML private Label loginErrorLabel;
    @FXML private Button loginButton;

    // Регистрация
    @FXML private TextField regNameField;
    @FXML private TextField regEmailField;
    @FXML private PasswordField regPasswordField;
    @FXML private PasswordField regPasswordConfirmField;
    @FXML private TextField regPhoneField;
    @FXML private TextField regAddressField;
    @FXML private Label regErrorLabel;
    @FXML private Button registerButton;

    private RestaurantService restaurantService;

    @FXML
    public void initialize() {
        restaurantService = RestaurantService.getInstance();
        System.out.println("AuthController инициализирован");
        clearErrors();
    }

    /**
     * Обработчик входа
     */
    @FXML
    private void handleLogin() {
        String email = loginEmailField.getText().trim();
        String password = loginPasswordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showLoginError("Заполните все поля");
            return;
        }

        User user = restaurantService.getUserByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            restaurantService.setCurrentUser(user);
            openMainMenu();
        } else {
            showLoginError("Неверный email или пароль");
        }
    }

    /**
     * Обработчик регистрации
     */
    @FXML
    private void handleRegister() {
        String name = regNameField.getText().trim();
        String email = regEmailField.getText().trim();
        String password = regPasswordField.getText().trim();
        String passwordConfirm = regPasswordConfirmField.getText().trim();
        String phone = regPhoneField.getText().trim();
        String address = regAddressField.getText().trim();

        // Валидация
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            showRegisterError("Заполните все поля");
            return;
        }

        if (!password.equals(passwordConfirm)) {
            showRegisterError("Пароли не совпадают");
            return;
        }

        if (password.length() < 6) {
            showRegisterError("Пароль должен содержать минимум 6 символов");
            return;
        }

        if (restaurantService.getUserByEmail(email) != null) {
            showRegisterError("Пользователь с таким email уже существует");
            return;
        }

        // Создание нового пользователя
        User newUser = new User();
        newUser.setId(restaurantService.getNextUserId());
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setPhone(phone);
        newUser.setAddress(address);
        newUser.setAdmin(false);

        restaurantService.addUser(newUser);
        showAlert(Alert.AlertType.INFORMATION, "Успешно", "Регистрация прошла успешно! Теперь вы можете войти.");

        // Очищаем форму и переходим на вкладку входа
        clearRegistrationForm();
        authTabPane.getSelectionModel().selectFirst();
    }

    /**
     * Открыть главное меню
     */
    private void openMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/restaurant/luch/main-view.fxml"));
            Parent root = loader.load();
            Stage currentStage = (Stage) loginEmailField.getScene().getWindow();
            Scene scene = new Scene(root, 1400, 900);
            currentStage.setTitle("Ресторан 'Луч' - Главное меню");
            currentStage.setScene(scene);
            currentStage.setMaximized(true); // Развернуть на весь экран
            currentStage.centerOnScreen();
            System.out.println("Главное меню открыто");
        } catch (IOException e) {
            System.err.println("Ошибка загрузки главного меню: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось загрузить главное меню");
        }
    }

    private void showLoginError(String message) {
        loginErrorLabel.setText(message);
        loginErrorLabel.setVisible(true);
    }

    private void showRegisterError(String message) {
        regErrorLabel.setText(message);
        regErrorLabel.setVisible(true);
    }

    private void clearErrors() {
        loginErrorLabel.setVisible(false);
        regErrorLabel.setVisible(false);
    }

    private void clearRegistrationForm() {
        regNameField.clear();
        regEmailField.clear();
        regPasswordField.clear();
        regPasswordConfirmField.clear();
        regPhoneField.clear();
        regAddressField.clear();
        regErrorLabel.setVisible(false);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
