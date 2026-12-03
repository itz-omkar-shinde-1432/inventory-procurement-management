package com.maestro.inventory.config;

import com.maestro.inventory.entity.Product;
import com.maestro.inventory.entity.PurchaseOrder;
import com.maestro.inventory.entity.PurchaseOrderItem;
import com.maestro.inventory.entity.StockRecord;
import com.maestro.inventory.entity.Supplier;
import com.maestro.inventory.repository.ProductRepository;
import com.maestro.inventory.repository.PurchaseOrderRepository;
import com.maestro.inventory.repository.StockRecordRepository;
import com.maestro.inventory.repository.SupplierRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("demo")
public class DemoDataSeeder {

    @Bean
    CommandLineRunner seedDemoData(
            SupplierRepository supplierRepository,
            ProductRepository productRepository,
            StockRecordRepository stockRecordRepository,
            PurchaseOrderRepository purchaseOrderRepository
    ) {
        return args -> {
            if (supplierRepository.count() > 0 || productRepository.count() > 0) {
                return;
            }

            Supplier sahyadri = createSupplier(
                    supplierRepository,
                    "Sahyadri Packaging & Supplies",
                    "Rohan Deshmukh",
                    "+91 98220 41520",
                    "orders@sahyadripkg.in",
                    "Plot B-42, MIDC Bhosari, Pune, Maharashtra"
            );

            Supplier deccan = createSupplier(
                    supplierRepository,
                    "Deccan Industrial Traders",
                    "Ananya Kulkarni",
                    "+91 97654 88210",
                    "sales@deccantraders.in",
                    "18 Market Yard Road, Gultekdi, Pune, Maharashtra"
            );

            Supplier konkan = createSupplier(
                    supplierRepository,
                    "Konkan Office & Warehouse Co.",
                    "Vikram Patwardhan",
                    "+91 98201 63940",
                    "procurement@konkanoffice.in",
                    "Unit 7, TTC Industrial Area, Vashi, Navi Mumbai, Maharashtra"
            );

            Product cartons = buildProduct("SKU-PKG-101", "5-Ply Corrugated Shipping Cartons (Pack of 25)", "Packaging", 40, "1150.00", sahyadri);
            Product labels = buildProduct("SKU-LBL-102", "Thermal Barcode Labels (4x6 inch Roll)", "Packaging", 30, "420.00", sahyadri);
            Product tape = buildProduct("SKU-TAP-103", "BOPP Heavy-Duty Packaging Tape (6-Pack)", "Packaging", 50, "360.00", sahyadri);
            Product drums = buildProduct("SKU-RAW-201", "Food-Grade HDPE Storage Drums (50L)", "Raw Materials", 20, "1480.00", deccan);
            Product stretchFilm = buildProduct("SKU-RAW-202", "Industrial Stretch Wrap Film Roll", "Raw Materials", 25, "890.00", deccan);
            Product copierPaper = buildProduct("SKU-OFC-301", "A4 75 GSM Copier Paper Ream Box (5 Reams)", "Office Supplies", 15, "1320.00", konkan);
            Product gloves = buildProduct("SKU-WHS-302", "Heavy-Duty Nitrile Inspection Gloves (Box of 100)", "Warehouse Gear", 35, "640.00", konkan);

            productRepository.saveAll(
                    List.of(cartons, labels, tape, drums, stretchFilm, copierPaper, gloves)
            );

            List<StockRecord> stockRecords = List.of(
                    buildStock(cartons, "Pune Central Warehouse", 55, 5),
                    buildStock(cartons, "Mumbai Hub", 20, 0),
                    buildStock(labels, "Pune Central Warehouse", 18, 2),
                    buildStock(tape, "Pune Central Warehouse", 65, 10),
                    buildStock(tape, "Mumbai Hub", 30, 0),
                    buildStock(drums, "Pune Central Warehouse", 12, 2),
                    buildStock(stretchFilm, "Mumbai Hub", 40, 5),
                    buildStock(copierPaper, "Pune Central Warehouse", 28, 3),
                    buildStock(gloves, "Mumbai Hub", 50, 4)
            );

            stockRecordRepository.saveAll(stockRecords);

            PurchaseOrder po1 = new PurchaseOrder();
            po1.setOrderNumber("PO-2026-1041");
            po1.setSupplier(sahyadri);
            po1.setStatus("PENDING");
            po1.setWarehouse("Pune Central Warehouse");
            po1.setExpectedDate(LocalDate.now().plusDays(3));
            po1.setCreatedAt(LocalDateTime.now().minusDays(1));
            po1.setNotes("Restock low barcode labels and shipping cartons before weekend dispatch");
            po1.addItem(new PurchaseOrderItem(labels, 40, labels.getUnitPrice()));
            po1.addItem(new PurchaseOrderItem(cartons, 30, cartons.getUnitPrice()));

            PurchaseOrder po2 = new PurchaseOrder();
            po2.setOrderNumber("PO-2026-1042");
            po2.setSupplier(deccan);
            po2.setStatus("ORDERED");
            po2.setWarehouse("Pune Central Warehouse");
            po2.setExpectedDate(LocalDate.now().plusDays(5));
            po2.setCreatedAt(LocalDateTime.now().minusHours(14));
            po2.setNotes("Urgent drum replenishment for Pune plant");
            po2.addItem(new PurchaseOrderItem(drums, 25, drums.getUnitPrice()));
            po2.addItem(new PurchaseOrderItem(stretchFilm, 15, stretchFilm.getUnitPrice()));

            PurchaseOrder po3 = new PurchaseOrder();
            po3.setOrderNumber("PO-2026-1038");
            po3.setSupplier(konkan);
            po3.setStatus("RECEIVED");
            po3.setWarehouse("Mumbai Hub");
            po3.setExpectedDate(LocalDate.now().minusDays(2));
            po3.setCreatedAt(LocalDateTime.now().minusDays(6));
            po3.setReceivedAt(LocalDateTime.now().minusDays(2));
            po3.setNotes("Monthly PPE and office stationery batch received at Vashi hub");
            po3.addItem(new PurchaseOrderItem(gloves, 50, gloves.getUnitPrice()));
            po3.addItem(new PurchaseOrderItem(copierPaper, 20, copierPaper.getUnitPrice()));

            purchaseOrderRepository.saveAll(List.of(po1, po2, po3));
        };
    }

    private Supplier createSupplier(
            SupplierRepository repo,
            String name,
            String contactPerson,
            String phone,
            String email,
            String address
    ) {
        Supplier supplier = new Supplier();
        supplier.setName(name);
        supplier.setContactPerson(contactPerson);
        supplier.setPhone(phone);
        supplier.setEmail(email);
        supplier.setAddress(address);
        return repo.save(supplier);
    }

    private Product buildProduct(
            String sku,
            String name,
            String category,
            int minStock,
            String unitPrice,
            Supplier supplier
    ) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setCategory(category);
        product.setMinStock(minStock);
        product.setUnitPrice(new BigDecimal(unitPrice));
        product.setSupplier(supplier);
        return product;
    }

    private StockRecord buildStock(Product product, String warehouse, int available, int reserved) {
        StockRecord record = new StockRecord();
        record.setProduct(product);
        record.setWarehouse(warehouse);
        record.setAvailable(available);
        record.setReserved(reserved);
        return record;
    }
}