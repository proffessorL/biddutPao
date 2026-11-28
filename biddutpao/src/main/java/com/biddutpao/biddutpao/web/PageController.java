package com.biddutpao.biddutpao.web;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.NodeTelemetry;
import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.UserRole;
import com.biddutpao.biddutpao.domain.Wallet;
import com.biddutpao.biddutpao.model.ScreenTab;
import com.biddutpao.biddutpao.security.AppUserDetails;
import com.biddutpao.biddutpao.security.SecurityUtils;
import com.biddutpao.biddutpao.service.MarketplaceService;
import com.biddutpao.biddutpao.service.ProsumerService;
import com.biddutpao.biddutpao.service.TelemetryService;
import com.biddutpao.biddutpao.service.TradeService;
import com.biddutpao.biddutpao.service.WalletService;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PageController {

    private final ProsumerService prosumerService;
    private final WalletService walletService;
    private final MarketplaceService marketplaceService;
    private final TradeService tradeService;
    private final TelemetryService telemetryService;

    public PageController(ProsumerService prosumerService, WalletService walletService,
            MarketplaceService marketplaceService, TradeService tradeService,
            TelemetryService telemetryService) {
        this.prosumerService = prosumerService;
        this.walletService = walletService;
        this.marketplaceService = marketplaceService;
        this.tradeService = tradeService;
        this.telemetryService = telemetryService;
    }

    @GetMapping("/")
    public String index(Model model) {
        UserRole role = currentRole();
        model.addAttribute("appName", "Biddut Pao");
        List<ScreenTab> screens = new ArrayList<>(List.of(
                new ScreenTab("01", "Dashboard", "grid_view", "/screens/01_dashboard.html", true),
                new ScreenTab("02", "Marketplace", "storefront", "/screens/02_marketplace.html", false),
                new ScreenTab("03", "Sell Energy", "bolt", "/screens/03_sell_electricity.html", false),
                new ScreenTab("04", "Live Trades", "monitoring", "/screens/04_live_trades.html", false),
                new ScreenTab("05", "Escrow Wallet", "account_balance_wallet", "/screens/05_wallet_escrow.html", false),
                new ScreenTab("06", "Top-Up Modal", "add_circle", "/screens/06_wallet_topup_modal.html", false),
                new ScreenTab("07", "Settlement Receipt", "receipt_long", "/screens/07_receipt_modal.html", false),
                new ScreenTab("08", "User Profile", "person", "/screens/08_user_profile.html", false),
                new ScreenTab("09", "Hardware Diagnostics", "tune", "/screens/09_converter_diagnostics.html", false)));
        if (role == UserRole.CONSUMER) {
            screens.removeIf(tab -> "/screens/03_sell_electricity.html".equals(tab.url()));
        }
        model.addAttribute("screens", screens);
        model.addAttribute("currentUserName", currentDisplayName());
        model.addAttribute("currentRole", role.name());
        Long currentId = SecurityUtils.currentProsumerIdOrNull();
        model.addAttribute("prosumerId", currentId != null ? currentId : prosumerService.getDefaultProsumerId());
        return "index";
    }

    private UserRole currentRole() {
        UserRole role = SecurityUtils.currentRole();
        return role != null ? role : UserRole.PROSUMER;
    }

    private String currentDisplayName() {
        AppUserDetails details = SecurityUtils.principal();
        if (details != null) {
            return details.getFullName();
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "Grid member";
    }

    private static final Map<String, String> CLEAN_ROUTES = Map.of(
            "dashboard", "/screens/01_dashboard.html",
            "marketplace", "/screens/02_marketplace.html",
            "sell", "/screens/03_sell_electricity.html",
            "trades", "/screens/04_live_trades.html",
            "wallet", "/screens/05_wallet_escrow.html",
            "receipt", "/screens/07_receipt_modal.html",
            "profile", "/screens/08_user_profile.html",
            "converter", "/screens/09_converter_diagnostics.html");

    @GetMapping("/{slug}")
    public String cleanRoute(@PathVariable String slug) {
        String target = CLEAN_ROUTES.get(slug);
        if (target == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown route: " + slug);
        }
        return "redirect:" + target;
    }

    @GetMapping("/screens/{screen}.html")
    public String screen(@PathVariable String screen, Model model) {
        if ("03_sell_electricity".equals(screen) && currentRole() == UserRole.CONSUMER) {
            throw new AccessDeniedException("Consumers cannot publish energy listings");
        }
        String view = switch (screen) {
            case "01_dashboard" -> "screens/01_dashboard";
            case "02_marketplace" -> "screens/02_marketplace";
            case "03_sell_electricity" -> "screens/03_sell_electricity";
            case "04_live_trades" -> "screens/04_live_trades";
            case "05_wallet_escrow" -> "screens/05_wallet_escrow";
            case "06_wallet_topup_modal" -> "screens/06_wallet_topup_modal";
            case "07_receipt_modal" -> "screens/07_receipt_modal";
            case "08_user_profile" -> "screens/08_user_profile";
            case "09_converter_diagnostics" -> "screens/09_converter_diagnostics";
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown screen: " + screen);
        };
        addCommonModel(model);
        return view;
    }

    private void addCommonModel(Model model) {
        model.addAttribute("appName", "Biddut Pao");

        Long currentId = SecurityUtils.currentProsumerIdOrNull();
        Long prosumerId = currentId != null ? currentId : prosumerService.getDefaultProsumerId();
        Prosumer prosumer = prosumerService.getProsumer(prosumerId);
        UserRole role = currentRole();

        model.addAttribute("prosumerId", prosumer.getId());
        model.addAttribute("currentRole", role.name());
        model.addAttribute("isAdmin", role == UserRole.ADMIN);
        model.addAttribute("isConsumer", role == UserRole.CONSUMER);
        model.addAttribute("isProsumer", role == UserRole.PROSUMER);
        model.addAttribute("prosumerName", prosumer.getFullName());
        model.addAttribute("email", prosumer.getEmail());
        model.addAttribute("nodeId", prosumer.getNodeId());
        model.addAttribute("converterId", prosumer.getNodeId());
        model.addAttribute("gridNode", prosumer.getGridNode());
        model.addAttribute("feederLine", prosumer.getFeederLine());
        model.addAttribute("solarCapacityKw", formatNum(prosumer.getSolarCapacityKw()));
        model.addAttribute("batteryCapacityKwh", formatNum(prosumer.getBatteryCapacityKwh()));
        model.addAttribute("surplusKwh", formatNum(prosumer.getCurrentSurplusKwh()));
        model.addAttribute("servingNode",
                (prosumer.getGridNode() != null ? prosumer.getGridNode() : "Dhaka North Grid")
                        + " • "
                        + (prosumer.getFeederLine() != null ? prosumer.getFeederLine() : "Feeder #702-D"));

        Wallet wallet = walletService.getWallet(prosumer.getId());
        model.addAttribute("walletBalance", formatTaka(wallet.getAvailableBalance()));
        model.addAttribute("lockedEscrow", formatTaka(wallet.getLockedEscrow()));

        List<EnergyListing> activeListings = marketplaceService.getActiveListings(null, null);
        model.addAttribute("activeListings", activeListings);
        model.addAttribute("marketplaceCount", activeListings.size());

        List<Trade> activeTrades = tradeService.getActiveTrades();
        model.addAttribute("activeTrades", activeTrades);
        model.addAttribute("activeTradeCount", activeTrades.size());

        BigDecimal marketIndex = averageTariff(activeListings);
        model.addAttribute("marketIndex", formatTaka(marketIndex));
        model.addAttribute("peerDelta", "0.0% Peer Avg");
        model.addAttribute("sixHourVolume", String.valueOf(activeListings.size() + activeTrades.size()));

        NodeTelemetry telemetry = null;
        try {
            telemetry = telemetryService.getLatestTelemetry(prosumer.getNodeId());
        } catch (Exception ignored) {
            // Telemetry is optional; the screens render zeroed live values when unavailable.
        }
        BigDecimal busVoltage = telemetry != null ? telemetry.getBusVoltage() : BigDecimal.ZERO;
        BigDecimal activeKw = telemetry != null ? telemetry.getActiveKw() : BigDecimal.ZERO;

        model.addAttribute("voltage", formatNum(busVoltage));
        model.addAttribute("busVoltage", formatNum(busVoltage));
        model.addAttribute("current", formatNum(telemetry != null ? telemetry.getCurrentAmps() : BigDecimal.ZERO));
        model.addAttribute("activeKw", formatNum(activeKw));
        model.addAttribute("gridFrequency",
                formatNum(telemetry != null ? telemetry.getGridFrequency() : BigDecimal.ZERO));
        model.addAttribute("syncPercent", formatNum(telemetry != null ? telemetry.getSyncPercent() : BigDecimal.ZERO));

        model.addAttribute("energyIntakeKwh", formatNum(prosumer.getSolarCapacityKw()));
        model.addAttribute("energyIntakeCost", formatTaka(prosumer.getSolarCapacityKw() == null
                ? BigDecimal.ZERO
                : prosumer.getSolarCapacityKw().multiply(marketIndex)));
        model.addAttribute("gridDrawKw", formatNum(activeKw));
    }

    private BigDecimal averageTariff(List<EnergyListing> listings) {
        if (listings == null || listings.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (EnergyListing listing : listings) {
            if (listing.getUnitTariff() != null) {
                sum = sum.add(listing.getUnitTariff());
            }
        }
        return sum.divide(BigDecimal.valueOf(listings.size()), 2, java.math.RoundingMode.HALF_UP);
    }

    private String formatTaka(BigDecimal amount) {
        return "\u09F3" + numberFormat().format(amount == null ? BigDecimal.ZERO : amount);
    }

    private String formatNum(BigDecimal value) {
        return value == null ? "0" : value.stripTrailingZeros().toPlainString();
    }

    private DecimalFormat numberFormat() {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        return new DecimalFormat("#,##0.00", symbols);
    }
}
