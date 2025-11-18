package com.restaurant.luch.controller;

import com.restaurant.luch.model.User;
import com.restaurant.luch.service.RestaurantService;
import javafx.fxml.FXML;

/**
 * Контроллер для профиля пользователя
 */
public class ProfileController {
    private User currentUser;
    private RestaurantService restaurantService;

    @FXML
    public void initialize() {
        restaurantService = RestaurantService.getInstance();
        currentUser = restaurantService.getCurrentUser();
    }
}
