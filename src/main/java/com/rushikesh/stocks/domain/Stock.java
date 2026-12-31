package com.rushikesh.stocks.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** A simulated listed stock. Pure domain object: no framework dependencies. */
public class Stock {

    private final String symbol;
    private final String name;
    private BigDecimal price;

    public Stock(String symbol, String name, BigDecimal price) {
        this.symbol = Objects.requireNonNull(symbol, "symbol").toUpperCase();
        this.name = Objects.requireNonNull(name, "name");
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("price must be positive");
        }
        this.price = price.setScale(2, RoundingMode.HALF_UP);
    }

    /** Applies a percentage move, bounded so a tick can never wipe out the price. */
    public synchronized BigDecimal applyMovePercent(double percent) {
        double bounded = Math.max(-10.0, Math.min(10.0, percent));
        BigDecimal factor = BigDecimal.valueOf(1.0 + bounded / 100.0);
        BigDecimal updated = price.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        price = updated.max(new BigDecimal("1.00"));
        return price;
    }

    public String symbol() { return symbol; }
    public String name() { return name; }
    public synchronized BigDecimal price() { return price; }
}
