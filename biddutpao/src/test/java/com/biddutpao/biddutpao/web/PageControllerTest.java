package com.biddutpao.biddutpao.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.biddutpao.biddutpao.model.ScreenTab;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class PageControllerTest {

    private static final String TAKA = "\u09F3";

    private static final String[] SCREENS = {
            "01_dashboard",
            "02_marketplace",
            "03_sell_electricity",
            "04_live_trades",
            "05_wallet_escrow",
            "06_wallet_topup_modal",
            "07_receipt_modal",
            "08_user_profile",
            "09_converter_diagnostics"
    };

    @Autowired
    private MockMvc mockMvc;

    @Test
    void indexRendersAllTabs() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("screens", hasSize(9)))
                .andExpect(content().string(containsString("/screens/01_dashboard.html")))
                .andExpect(content().string(containsString("/screens/09_converter_diagnostics.html")))
                .andExpect(content().string(containsString("/css/tailwind.css")))
                .andExpect(content().string(not(containsString("cdn.tailwindcss.com"))));
    }

    @Test
    void everyScreenRendersCleanly() throws Exception {
        for (String screen : SCREENS) {
            mockMvc.perform(get("/screens/" + screen + ".html"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("screens/" + screen))
                    .andExpect(content().string(containsString(TAKA + "4,250.00")))
                    .andExpect(content().string(containsString("/js/app.js")))
                    .andExpect(content().string(containsString("/css/tailwind.css")))
                    .andExpect(content().string(containsString("/css/app.css")))
                    .andExpect(content().string(not(containsString("cdn.tailwindcss.com"))))
                    .andExpect(content().string(not(containsString(TAKA + "4" + TAKA + "4"))))
                    .andExpect(content().string(not(containsString("th:text"))))
                    .andExpect(content().string(not(containsString("xmlns:th"))));
        }
    }

    private static final String[][] CLEAN_ROUTES = {
            {"/dashboard", "/screens/01_dashboard.html"},
            {"/marketplace", "/screens/02_marketplace.html"},
            {"/sell", "/screens/03_sell_electricity.html"},
            {"/trades", "/screens/04_live_trades.html"},
            {"/wallet", "/screens/05_wallet_escrow.html"},
            {"/receipt", "/screens/07_receipt_modal.html"},
            {"/profile", "/screens/08_user_profile.html"},
            {"/converter", "/screens/09_converter_diagnostics.html"}
    };

    @Test
    void everyTabUrlRenders() throws Exception {
        MvcResult result = mockMvc.perform(get("/")).andExpect(status().isOk()).andReturn();
        @SuppressWarnings("unchecked")
        List<ScreenTab> tabs = (List<ScreenTab>) result.getModelAndView().getModel().get("screens");
        org.hamcrest.MatcherAssert.assertThat(tabs, hasSize(9));
        for (ScreenTab tab : tabs) {
            mockMvc.perform(get(tab.url()))
                    .andExpect(status().isOk())
                    .andExpect(view().name("screens/" + slugOf(tab.url())));
        }
    }

    private static String slugOf(String url) {
        String file = url.substring(url.lastIndexOf('/') + 1);
        return file.substring(0, file.length() - ".html".length());
    }

    @Test
    void cleanRoutesRedirectToScreens() throws Exception {
        for (String[] route : CLEAN_ROUTES) {
            mockMvc.perform(get(route[0]))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl(route[1]));
        }
    }

    @Test
    void unknownRouteReturns404() throws Exception {
        mockMvc.perform(get("/no_such_route"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownScreenReturns404() throws Exception {
        mockMvc.perform(get("/screens/99_does_not_exist.html"))
                .andExpect(status().isNotFound());
    }

    @Test
    void sharedNavigationScriptIsServed() throws Exception {
        mockMvc.perform(get("/js/app.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("const pathMap")));
    }

    @Test
    void sharedStylesAreServed() throws Exception {
        mockMvc.perform(get("/css/app.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("@layer base")));
        mockMvc.perform(get("/css/tailwind.css"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(".bg-primary-container")));
    }
}
