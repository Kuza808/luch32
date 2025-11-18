package com.restaurant.luch.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Модель пользователя приложения
 */
public class User {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String password;
    private List<Integer> favoriteDishIds;
    private boolean isAdmin;

    public User() {
        this.favoriteDishIds = new ArrayList<>();
        this.isAdmin = false;
    }

    public User(int id, String name, String email, String phone, String address, String password, boolean isAdmin) {
        this();
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<Integer> getFavoriteDishIds() { return favoriteDishIds; }
    public void setFavoriteDishIds(List<Integer> favoriteDishIds) { this.favoriteDishIds = favoriteDishIds; }

    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean admin) { isAdmin = admin; }

    public void addFavoriteDish(int dishId) {
        if (!favoriteDishIds.contains(dishId)) {
            favoriteDishIds.add(dishId);
        }
    }

    public void removeFavoriteDish(int dishId) {
        favoriteDishIds.remove(Integer.valueOf(dishId));
    }

    public boolean isFavoriteDish(int dishId) {
        return favoriteDishIds.contains(dishId);
    }
}
