package com.rushikesh.stocks.application;

import com.rushikesh.stocks.domain.Stock;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Single simulated portfolio. All mutations are synchronised so cash and
 * holdings can never diverge under concurrent requests.
 */
@Service
public class PortfolioService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioService.class);
    static final BigDecimal STARTING_CASH = new BigDecimal("100000.00");

    private final MarketService market;
    private BigDecimal cash = STARTING_CASH;
    private final Map<String, Integer> holdings = new LinkedHashMap<>();

    public PortfolioService(MarketService market) {
        this.market = market;
    }

    public synchronized Snapshot buy(String symbol, int quantity) {
        Stock stock = market.require(symbol);
        BigDecimal cost = stock.price().multiply(BigDecimal.valueOf(quantity));
        if (cost.compareTo(cash) > 0) {
            log.warn("Buy rejected: {} x {} costs {} but cash is {}", quantity, stock.symbol(), cost, cash);
            throw TradingException.insufficientFunds();
        }
        cash = cash.subtract(cost);
        holdings.merge(stock.symbol(), quantity, Integer::sum);
        log.info("Bought {} x {} at {} (cash left {})", quantity, stock.symbol(), stock.price(), cash);
        return snapshot();
    }

    public synchronized Snapshot sell(String symbol, int quantity) {
        Stock stock = market.require(symbol);
        int owned = holdings.getOrDefault(stock.symbol(), 0);
        if (quantity > owned) {
            log.warn("Sell rejected: {} x {} but only {} owned", quantity, stock.symbol(), owned);
            throw TradingException.insufficientShares(stock.symbol());
        }
        BigDecimal proceeds = stock.price().multiply(BigDecimal.valueOf(quantity));
        cash = cash.add(proceeds);
        if (quantity == owned) {
            holdings.remove(stock.symbol());
        } else {
            holdings.put(stock.symbol(), owned - quantity);
        }
        log.info("Sold {} x {} at {} (cash now {})", quantity, stock.symbol(), stock.price(), cash);
        return snapshot();
    }

    public synchronized Snapshot snapshot() {
        BigDecimal holdingsValue = holdings.entrySet().stream()
                .map(e -> market.require(e.getKey()).price().multiply(BigDecimal.valueOf(e.getValue())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Snapshot(
                cash.setScale(2, RoundingMode.HALF_UP),
                Map.copyOf(holdings),
                holdingsValue.setScale(2, RoundingMode.HALF_UP),
                cash.add(holdingsValue).setScale(2, RoundingMode.HALF_UP));
    }

    public record Snapshot(BigDecimal cash, Map<String, Integer> holdings,
                           BigDecimal holdingsValue, BigDecimal totalValue) {
    }
}
