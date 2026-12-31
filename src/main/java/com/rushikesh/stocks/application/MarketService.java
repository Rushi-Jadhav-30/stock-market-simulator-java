package com.rushikesh.stocks.application;

import com.rushikesh.stocks.domain.Stock;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Simulated market: seeded fictional listings and bounded random-walk ticks.
 * Random is injectable so tests are deterministic (SOLID: depend on an
 * abstraction the caller controls, not a hidden global).
 */
@Service
public class MarketService {

    private static final Logger log = LoggerFactory.getLogger(MarketService.class);

    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random random;

    @Autowired
    public MarketService() {
        this(new Random());
    }

    MarketService(Random random) {
        this.random = random;
        seed(new Stock("ACME", "Acme Industries (fictional)", new BigDecimal("120.00")));
        seed(new Stock("NOVA", "Nova Systems (fictional)", new BigDecimal("85.50")));
        seed(new Stock("ORBIT", "Orbit Labs (fictional)", new BigDecimal("210.75")));
        seed(new Stock("PULSE", "Pulse Energy (fictional)", new BigDecimal("42.20")));
    }

    private void seed(Stock stock) { stocks.put(stock.symbol(), stock); }

    public Collection<Stock> listStocks() { return stocks.values(); }

    public Stock require(String symbol) {
        Stock stock = symbol == null ? null : stocks.get(symbol.toUpperCase());
        if (stock == null) {
            throw TradingException.unknownSymbol(String.valueOf(symbol));
        }
        return stock;
    }

    /** Advances every price by a random move in [-3%, +3%]. */
    public Collection<Stock> tick() {
        stocks.values().forEach(stock -> {
            double move = (random.nextDouble() * 6.0) - 3.0;
            BigDecimal price = stock.applyMovePercent(move);
            log.debug("Tick {} move {}% price {}", stock.symbol(), move, price);
        });
        log.info("Market tick applied to {} stocks", stocks.size());
        return stocks.values();
    }
}
