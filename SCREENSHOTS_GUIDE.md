package com.devtask.controller;

import com.devtask.exception.ResourceNotFoundException;
import com.devtask.exception.ValidationException;
import com.devtask.model.User;
import com.devtask.service.UserService;
import com.devtask.util.AppLogger;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.util.Map;

/**
 * Presentation layer for user-related endpoints.
 *
 * Routes handled:
 *   POST /api/users/register   { username, email, password, fullName }
 *   POST /api/users/login      { username, password }
 *   GET  /api/users/profile?id=1
 *   GET  /api/users            (list all users - used to populate "assign to" dropdowns)
 *
 * The controller's ONLY job is: parse the HTTP request, call the service
 * layer, and translate the result (or exception) into an HTTP response.
 * No business logic lives here.
 */
public class UserController implements HttpHandler {

    private final UserService userService;

    public UserController() {
        this.userService = new UserService();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if (path.equals("/api/users/register") && method.equals("POST")) {
                handleRegister(exchange);
            } else if (path.equals("/api/users/login") && method.equals("POST")) {
                handleLogin(exchange);
            } else if (path.equals("/api/users/profile") && method.equals("GET")) {
                handleGetProfile(exchange);
            } else if (path.equals("/api/users") && method.equals("GET")) {
                handleListUsers(exchange);
            } else {
                HttpUtil.sendError(exchange, 404, "Route not found: " + method + " " + path);
            }
        } catch (ValidationException e) {
            AppLogger.warn(UserController.class, "Validation error: " + e.getMessage());
            HttpUtil.sendError(exchange, 400, e.getMessage());
        } catch (ResourceNotFoundException e) {
            AppLogger.warn(UserController.class, "Not found: " + e.getMessage());
            HttpUtil.sendError(exchange, 404, e.getMessage());
        } catch (Exception e) {
            AppLogger.error(UserController.class, "Unexpected error handling " + path, e);
            HttpUtil.sendError(exchange, 500, "Internal server error: " + e.getMessage());
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException {
        Map<String, Object> body = com.devtask.util.JsonUtil.parseFlatObject(HttpUtil.readBody(exchange));
        String username = asString(body.get("username"));
        String email = asString(body.get("email"));
        String password = asString(body.get("password"));
        String fullName = asString(body.get("fullName"));

        User created = userService.register(username, email, password, fullName);
        HttpUtil.sendJson(exchange, 201, ModelMapper.toMap(created));
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        Map<String, Object> body = com.devtask.util.JsonUtil.parseFlatObject(HttpUtil.readBody(exchange));
        String username = asString(body.get("username"));
        String password = asString(body.get("password"));

        User user = userService.login(username, password);
        HttpUtil.sendJson(exchange, 200, ModelMapper.toMap(user));
    }

    private void handleGetProfile(HttpExchange exchange) {
        Map<String, String> query = HttpUtil.parseQuery(exchange.getRequestURI().getQuery());
        Long userId = HttpUtil.parseLongOrNull(query.get("id"));
        if (userId == null) {
            HttpUtil.sendError(exchange, 400, "Query parameter 'id' is required and must be numeric");
            return;
        }
        User user = userService.getProfile(userId);
        HttpUtil.sendJson(exchange, 200, ModelMapper.toMap(user));
    }

    private void handleListUsers(HttpExchange exchange) {
        var users = userService.getAllUsers();
        HttpUtil.sendJson(exchange, 200, ModelMapper.usersToList(users));
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
