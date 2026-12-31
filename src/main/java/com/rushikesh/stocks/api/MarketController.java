package com.rushikesh.stocks.api;

import com.rushikesh.stocks.application.MarketService;
import com.rushikesh.stocks.application.PortfolioService;
import com.rushikesh.stocks.domain.Stock;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Thin HTTP adapter: validation and DTO mapping only, rules live in services. */
@RestController
@RequestMapping("/api")
public class MarketController {

    private final MarketService market;
    private final PortfolioService portfolio;

    public MarketController(MarketService market, PortfolioService portfolio) {
        this.market = market;
        this.portfolio = portfolio;
    }

    @GetMapping("/stocks")
    public List<StockView> stocks() {
        return market.listStocks().stream().map(StockView::of).toList();
    }

    @PostMapping("/market/tick")
    public List<StockView> tick() {
        return market.tick().stream().map(StockView::of).toList();
    }

    @GetMapping("/portfolio")
    public PortfolioService.Snapshot portfolio() {
        return portfolio.snapshot();
    }

    @PostMapping("/portfolio/buy")
    public PortfolioService.Snapshot buy(@Valid @RequestBody TradeRequest request) {
        return portfolio.buy(request.symbol(), request.quantity());
    }

    @PostMapping("/portfolio/sell")
    public PortfolioService.Snapshot sell(@Valid @RequestBody TradeRequest request) {
        return portfolio.sell(request.symbol(), request.quantity());
    }

    public record TradeRequest(@NotBlank String symbol, @Min(1) int quantity) {
    }

    public record StockView(String symbol, String name, BigDecimal price) {
        static StockView of(Stock stock) {
            return new StockView(stock.symbol(), stock.name(), stock.price());
        }
    }
}
