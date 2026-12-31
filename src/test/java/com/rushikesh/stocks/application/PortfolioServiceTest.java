package com.rushikesh.stocks.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Random;
import org.junit.jupiter.api.Test;

class PortfolioServiceTest {

    private PortfolioService newPortfolio() {
        return new PortfolioService(new MarketService(new Random(42)));
    }

    @Test
    void buyDeductsCashAndAddsHolding() {
        PortfolioService portfolio = newPortfolio();
        var snapshot = portfolio.buy("ACME", 10); // 10 x 120.00
        assertThat(snapshot.cash()).isEqualByComparingTo(new BigDecimal("98800.00"));
        assertThat(snapshot.holdings()).containsEntry("ACME", 10);
        assertThat(snapshot.totalValue()).isEqualByComparingTo(new BigDecimal("100000.00"));
    }

    @Test
    void buyRejectsInsufficientFunds() {
        PortfolioService portfolio = newPortfolio();
        assertThatThrownBy(() -> portfolio.buy("ORBIT", 1000))
                .isInstanceOf(TradingException.class)
                .hasMessageContaining("Not enough cash");
    }

    @Test
    void sellRejectsSharesNotOwned() {
        PortfolioService portfolio = newPortfolio();
        assertThatThrownBy(() -> portfolio.sell("ACME", 1))
                .isInstanceOf(TradingException.class)
                .hasMessageContaining("Not enough shares");
    }

    @Test
    void unknownSymbolIsRejected() {
        PortfolioService portfolio = newPortfolio();
        assertThatThrownBy(() -> portfolio.buy("NOPE", 1))
                .isInstanceOf(TradingException.class)
                .hasMessageContaining("Unknown symbol");
    }

    @Test
    void tickKeepsPricesPositiveAndBounded() {
        MarketService market = new MarketService(new Random(7));
        for (int i = 0; i < 50; i++) {
            market.tick().forEach(s -> assertThat(s.price()).isGreaterThanOrEqualTo(new BigDecimal("1.00")));
        }
    }
}
