package com.biddutpao.biddutpao.config;

import com.biddutpao.biddutpao.domain.EnergyListing;
import com.biddutpao.biddutpao.domain.EnergySource;
import com.biddutpao.biddutpao.domain.LedgerEntry;
import com.biddutpao.biddutpao.domain.ListingStatus;
import com.biddutpao.biddutpao.domain.NodeTelemetry;
import com.biddutpao.biddutpao.domain.Prosumer;
import com.biddutpao.biddutpao.domain.Trade;
import com.biddutpao.biddutpao.domain.TradeStatus;
import com.biddutpao.biddutpao.domain.TransactionType;
import com.biddutpao.biddutpao.domain.UserRole;
import com.biddutpao.biddutpao.domain.Wallet;
import com.biddutpao.biddutpao.repository.EnergyListingRepository;
import com.biddutpao.biddutpao.repository.LedgerRepository;
import com.biddutpao.biddutpao.repository.NodeTelemetryRepository;
import com.biddutpao.biddutpao.repository.ProsumerRepository;
import com.biddutpao.biddutpao.repository.TradeRepository;
import com.biddutpao.biddutpao.repository.WalletRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds a fresh database with demo data so the application is usable on first launch.
 * Runs only when the prosumer table is empty, so restarts never duplicate data.
 *
 * <p>Seeded accounts (demo only):
 * <ul>
 *   <li>rahim@biddutpao.example / Prosumer@123 — PROSUMER</li>
 *   <li>karima@biddutpao.example / Consumer@123 — CONSUMER</li>
 *   <li>tanvir@biddutpao.example / Prosumer@123 — PROSUMER</li>
 *   <li>admin@biddutpao.example / Admin@12345 — ADMIN</li>
 * </ul>
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ProsumerRepository prosumerRepository;
    private final WalletRepository walletRepository;
    private final EnergyListingRepository listingRepository;
    private final TradeRepository tradeRepository;
    private final LedgerRepository ledgerRepository;
    private final NodeTelemetryRepository telemetryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(ProsumerRepository prosumerRepository, WalletRepository walletRepository,
            EnergyListingRepository listingRepository, TradeRepository tradeRepository,
            LedgerRepository ledgerRepository, NodeTelemetryRepository telemetryRepository,
            PasswordEncoder passwordEncoder) {
        this.prosumerRepository = prosumerRepository;
        this.walletRepository = walletRepository;
        this.listingRepository = listingRepository;
        this.tradeRepository = tradeRepository;
        this.ledgerRepository = ledgerRepository;
        this.telemetryRepository = telemetryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (prosumerRepository.count() > 0) {
            return;
        }

        Prosumer rahim = prosumerRepository.save(prosumer(
                "Rahim Ahmed", "rahim@biddutpao.example", "BP-4821",
                "Dhaka Grid Node #DH-412", "Feeder #702-D",
                "5.000", "10.000", "24.800", UserRole.PROSUMER, "Prosumer@123"));
        Prosumer karima = prosumerRepository.save(prosumer(
                "Karima Begum", "karima@biddutpao.example", "BP-5133",
                "Dhaka Grid Node #DH-413", "Feeder #703-D",
                "6.500", "12.000", "18.000", UserRole.CONSUMER, "Consumer@123"));
        Prosumer tanvir = prosumerRepository.save(prosumer(
                "Tanvir Hasan", "tanvir@biddutpao.example", "BP-6207",
                "Dhaka Grid Node #DH-414", "Feeder #704-D",
                "4.000", "8.000", "12.000", UserRole.PROSUMER, "Prosumer@123"));
        Prosumer admin = prosumerRepository.save(prosumer(
                "Grid Administrator", "admin@biddutpao.example", "BP-0001",
                "Dhaka Grid Control Room", "Feeder #700-A",
                "0.000", "0.000", "0.000", UserRole.ADMIN, "Admin@12345"));

        Wallet rahimWallet = walletRepository.save(wallet(rahim, "4250.00"));
        walletRepository.save(wallet(karima, "3120.50"));
        walletRepository.save(wallet(tanvir, "2890.25"));
        walletRepository.save(wallet(admin, "1000.00"));

        listingRepository.save(listing(rahim, EnergySource.SOLAR_PV, "8.000", "11.5000"));
        listingRepository.save(listing(rahim, EnergySource.BATTERY_BANK, "12.000", "8.5000"));
        EnergyListing biomass = listingRepository.save(listing(tanvir, EnergySource.BIOMASS, "15.000", "6.7500"));
        listingRepository.save(listing(tanvir, EnergySource.HYDRO, "20.000", "5.9000"));
        listingRepository.save(listing(rahim, EnergySource.SOLAR_PV, "6.000", "12.2500"));

        EnergyListing rahimSolarSettled = listingRepository.save(
                settledListing(rahim, EnergySource.SOLAR_PV, "4.500", "11.5000"));
        EnergyListing rahimBatterySettled = listingRepository.save(
                settledListing(rahim, EnergySource.BATTERY_BANK, "6.000", "8.5000"));
        EnergyListing tanvirBiomassSettled = listingRepository.save(
                settledListing(tanvir, EnergySource.BIOMASS, "5.000", "6.7500"));
        EnergyListing tanvirHydroSettled = listingRepository.save(
                settledListing(tanvir, EnergySource.HYDRO, "8.000", "5.9000"));
        EnergyListing rahimSolarSettledExtra = listingRepository.save(
                settledListing(rahim, EnergySource.SOLAR_PV, "3.250", "12.2500"));

        telemetryRepository.save(telemetry("BP-4821", "230.400", "13.900", "3.200", "50.020", "99.800"));
        telemetryRepository.save(telemetry("BP-5133", "231.100", "11.200", "2.600", "50.010", "99.500"));
        telemetryRepository.save(telemetry("BP-6207", "229.800", "9.400", "2.100", "49.980", "99.100"));
        telemetryRepository.save(telemetry("BP-0001", "230.900", "10.100", "2.400", "50.000", "100.000"));

        ledgerRepository.save(new LedgerEntry(rahimWallet, TransactionType.TOPUP, new BigDecimal("4250.00"),
                "seed-topup", "Initial demo wallet balance"));

        Trade history = new Trade();
        history.setTradeCode("TRD-1001");
        history.setBuyer(karima);
        history.setSeller(tanvir);
        history.setListing(biomass);
        history.setQuantityKwh(new BigDecimal("5.000"));
        history.setUnitTariff(new BigDecimal("6.7500"));
        history.setTotalAmount(new BigDecimal("33.7500"));
        history.setStatus(TradeStatus.COMPLETED);
        history.setTransactionHash("seed0000000000000000000000000000000000000000000000000000000000000000");
        history.setSettledAt(Instant.now());
        tradeRepository.save(history);

        // Five completed settlement receipts for the demo prosumer (Rahim Ahmed).
        settledTrade("TRD-2001", karima, rahim, rahimSolarSettled, "4.500", "11.5000", 18);
        settledTrade("TRD-2002", tanvir, rahim, rahimBatterySettled, "6.000", "8.5000", 12);
        settledTrade("TRD-2003", rahim, tanvir, tanvirBiomassSettled, "5.000", "6.7500", 7);
        settledTrade("TRD-2004", rahim, tanvir, tanvirHydroSettled, "8.000", "5.9000", 3);
        settledTrade("TRD-2005", karima, rahim, rahimSolarSettledExtra, "3.250", "12.2500", 1);
    }

    private Trade settledTrade(String code, Prosumer buyer, Prosumer seller, EnergyListing listing,
            String quantityKwh, String unitTariff, long daysAgo) {
        Trade trade = new Trade();
        trade.setTradeCode(code);
        trade.setBuyer(buyer);
        trade.setSeller(seller);
        trade.setListing(listing);
        BigDecimal quantity = new BigDecimal(quantityKwh);
        BigDecimal tariff = new BigDecimal(unitTariff);
        trade.setQuantityKwh(quantity);
        trade.setUnitTariff(tariff);
        trade.setTotalAmount(tariff.multiply(quantity));
        trade.setStatus(TradeStatus.COMPLETED);
        trade.setTransactionHash(seedHash(code));
        Instant created = Instant.now().minus(daysAgo, ChronoUnit.DAYS);
        trade.setCreatedAt(created);
        trade.setSettledAt(created.plus(12, ChronoUnit.MINUTES));
        return tradeRepository.save(trade);
    }

    private String seedHash(String code) {
        String base = Integer.toHexString(code.hashCode());
        String padded = base + "0000000000000000000000000000000000000000000000000000000000000000";
        return padded.substring(0, 64);
    }

    private Prosumer prosumer(String name, String email, String nodeId, String gridNode, String feeder,
            String solar, String battery, String surplus, UserRole role, String rawPassword) {
        Prosumer prosumer = new Prosumer();
        prosumer.setFullName(name);
        prosumer.setEmail(email);
        prosumer.setNodeId(nodeId);
        prosumer.setGridNode(gridNode);
        prosumer.setFeederLine(feeder);
        prosumer.setSolarCapacityKw(new BigDecimal(solar));
        prosumer.setBatteryCapacityKwh(new BigDecimal(battery));
        prosumer.setCurrentSurplusKwh(new BigDecimal(surplus));
        prosumer.setRole(role);
        prosumer.setEnabled(true);
        prosumer.setPasswordHash(passwordEncoder.encode(rawPassword));
        return prosumer;
    }

    private Wallet wallet(Prosumer prosumer, String balance) {
        Wallet wallet = new Wallet();
        wallet.setProsumer(prosumer);
        wallet.setAvailableBalance(new BigDecimal(balance));
        wallet.setLockedEscrow(BigDecimal.ZERO);
        return wallet;
    }

    private EnergyListing listing(Prosumer seller, EnergySource source, String kwh, String tariff) {
        EnergyListing listing = new EnergyListing();
        listing.setSeller(seller);
        listing.setSource(source);
        listing.setTotalKwh(new BigDecimal(kwh));
        listing.setAvailableKwh(new BigDecimal(kwh));
        listing.setUnitTariff(new BigDecimal(tariff));
        listing.setStatus(ListingStatus.ACTIVE);
        return listing;
    }

    private EnergyListing settledListing(Prosumer seller, EnergySource source, String kwh, String tariff) {
        EnergyListing listing = new EnergyListing();
        listing.setSeller(seller);
        listing.setSource(source);
        listing.setTotalKwh(new BigDecimal(kwh));
        listing.setAvailableKwh(BigDecimal.ZERO);
        listing.setUnitTariff(new BigDecimal(tariff));
        listing.setStatus(ListingStatus.COMPLETED);
        return listing;
    }

    private NodeTelemetry telemetry(String nodeId, String voltage, String amps, String kw, String frequency,
            String sync) {
        NodeTelemetry telemetry = new NodeTelemetry();
        telemetry.setNodeId(nodeId);
        telemetry.setBusVoltage(new BigDecimal(voltage));
        telemetry.setCurrentAmps(new BigDecimal(amps));
        telemetry.setActiveKw(new BigDecimal(kw));
        telemetry.setGridFrequency(new BigDecimal(frequency));
        telemetry.setSyncPercent(new BigDecimal(sync));
        return telemetry;
    }
}
