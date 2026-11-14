package com.biddutpao.biddutpao.web;

import com.biddutpao.biddutpao.model.ScreenTab;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PageController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("appName", "Biddut Pao");
        model.addAttribute("screens", List.of(
                new ScreenTab("01", "Dashboard", "grid_view", "/screens/01_dashboard.html", true),
                new ScreenTab("02", "Marketplace", "storefront", "/screens/02_marketplace.html", false),
                new ScreenTab("03", "Sell Energy", "bolt", "/screens/03_sell_electricity.html", false),
                new ScreenTab("04", "Live Trades", "monitoring", "/screens/04_live_trades.html", false),
                new ScreenTab("05", "Escrow Wallet", "account_balance_wallet", "/screens/05_wallet_escrow.html", false),
                new ScreenTab("06", "Top-Up Modal", "add_circle", "/screens/06_wallet_topup_modal.html", false),
                new ScreenTab("07", "Settlement Receipt", "receipt_long", "/screens/07_receipt_modal.html", false),
                new ScreenTab("08", "User Profile", "person", "/screens/08_user_profile.html", false),
                new ScreenTab("09", "Hardware Diagnostics", "tune", "/screens/09_converter_diagnostics.html", false)));
        return "index";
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
        model.addAttribute("prosumerName", "Rahim Ahmed");
        model.addAttribute("walletBalance", "৳4,250.00");
        model.addAttribute("nodeId", "BP-4821");
        model.addAttribute("converterId", "BP-4821");
        model.addAttribute("gridNode", "Dhaka Grid Node #DH-412");
        model.addAttribute("voltage", "230");
        model.addAttribute("current", "13.9");
        model.addAttribute("activeKw", "3.2");
        model.addAttribute("energyIntakeKwh", "12.4");
        model.addAttribute("energyIntakeCost", "৳112.50");
        model.addAttribute("gridDrawKw", "1.8");
        model.addAttribute("surplusKwh", "24.8");
        model.addAttribute("servingNode", "Dhaka North Grid • Feeder #702-D");
        model.addAttribute("syncPercent", "99.8");
        model.addAttribute("marketIndex", "৳9.25");
        model.addAttribute("peerDelta", "-5.8% Peer Avg");
        model.addAttribute("sixHourVolume", "1,842");
        model.addAttribute("gridFrequency", "50.02");
        model.addAttribute("busVoltage", "230.4");
    }
}
