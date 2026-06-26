package com.devtask.controller;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;

/**
 * Minimal CORS support: adds permissive headers and short-circuits OPTIONS
 * preflight requests. Needed because the frontend JS uses fetch() to call
 * the Java backend; without this, browsers block the requests.
 */
public class CorsFilter extends Filter {

    @Override
    public String description() {
        return "Adds CORS headers to every response";
    }

    @Override
    public void doFilter(HttpExchange exchange, Chain chain) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }
        chain.doFilter(exchange);
    }
}
