package com.rushikesh.stocks.application;

/** Business rule violation with a stable error code for API clients. */
public class TradingException extends RuntimeException {

    private final String code;

    public TradingException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() { return code; }

    public static TradingException unknownSymbol(String symbol) {
        return new TradingException("UNKNOWN_SYMBOL", "Unknown symbol: " + symbol);
    }

    public static TradingException insufficientFunds() {
        return new TradingException("INSUFFICIENT_FUNDS", "Not enough cash for this order");
    }

    public static TradingException insufficientShares(String symbol) {
        return new TradingException("INSUFFICIENT_SHARES", "Not enough shares of " + symbol);
    }
}
