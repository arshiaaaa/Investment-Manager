package com.eportfolio;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class InvestmentController {
    private final PortfolioService service;

    public InvestmentController(PortfolioService service) {
        this.service = service;
    }

    /** Lists everything, or searches when filters are given. */
    @GetMapping("/investments")
    public List<Investment> search(@RequestParam(name = "symbol", required = false) String symbol,
                                   @RequestParam(name = "keywords", required = false) String keywords,
                                   @RequestParam(name = "min", required = false) BigDecimal min,
                                   @RequestParam(name = "max", required = false) BigDecimal max) {
        return service.search(symbol, keywords, min, max);
    }

    @PostMapping("/investments")
    public Investment buy(@Valid @RequestBody Requests.Buy request) {
        return service.buy(request);
    }

    @PostMapping("/investments/{symbol}/sell")
    public Sale sell(@PathVariable("symbol") String symbol, @Valid @RequestBody Requests.Sell request) {
        return service.sell(symbol, request);
    }

    @PutMapping("/investments/{symbol}/price")
    public Investment price(@PathVariable("symbol") String symbol, @Valid @RequestBody Requests.Price request) {
        return service.updatePrice(symbol, request);
    }

    @GetMapping("/gain")
    public PortfolioService.Gain gain() {
        return service.gain();
    }
}
