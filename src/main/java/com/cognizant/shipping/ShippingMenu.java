package com.cognizant.shipping;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.exception.AppException;
import com.cognizant.common.util.ConsoleUtil;

import java.util.List;

/**
 * ShippingMenu — CLI Menu for Shipping domain
 * V2 MIGRATION: Delete this. Replace with ShippingController.
 */
public class ShippingMenu {

    private final ShippingService shippingService;

    public ShippingMenu(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("Shipping & Tracking");

            boolean isManagerOrAdmin =
                Session.getInstance().getCurrentUser() != null &&
                (Session.getInstance().getCurrentUser().getRole() == Role.MANAGER ||
                 Session.getInstance().getCurrentUser().getRole() == Role.ADMIN);

            System.out.println("  1. Track Shipment by Order ID");
            System.out.println("  2. View My Shipments");
            if (isManagerOrAdmin) {
                System.out.println("  3. Update Shipment Status  (Manager/Admin)");
                System.out.println("  4. Update Tracking Details (Manager/Admin)");
            }
            System.out.println("  0. Back");

            int choice = ConsoleUtil.readMenuChoice();
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> trackShipment();
                    case 2 -> viewMyShipments();
                    case 3 -> updateStatus();
                    case 4 -> updateTracking();
                    case 0 -> back = true;
                    default -> ConsoleUtil.printError("Invalid choice.");
                }
            } catch (AppException e) {
                ConsoleUtil.printError(e.getMessage());
                ConsoleUtil.pressEnterToContinue();
            }
        }
    }

    private void trackShipment() {
        ConsoleUtil.printHeader("Track Shipment");
        Long orderId = (long) ConsoleUtil.readPositiveInt("Enter Order ID");
        shippingService.trackMyShipment(orderId).ifPresentOrElse(
            s -> {
                ConsoleUtil.printDivider();
                System.out.printf("  Shipment ID     : #%d%n",  s.getId());
                System.out.printf("  Order ID        : #%d%n",  s.getOrderId());
                System.out.printf("  Status          : %s%n",   s.getStatus());
                System.out.printf("  Tracking Number : %s%n",
                    s.getTrackingNumber() != null ? s.getTrackingNumber() : "Not yet assigned");
                System.out.printf("  Carrier         : %s%n",
                    s.getCarrier() != null ? s.getCarrier() : "Not yet assigned");
                System.out.printf("  Ship To         : %s%n",   s.getShippingAddress());
                if (s.getDispatchedAt() != null)
                    System.out.printf("  Dispatched At   : %s%n", s.getDispatchedAt().toLocalDate());
                if (s.getDeliveredAt() != null)
                    System.out.printf("  Delivered At    : %s%n", s.getDeliveredAt().toLocalDate());
                ConsoleUtil.printDivider();
            },
            () -> ConsoleUtil.printInfo("No shipment found for Order #" + orderId)
        );
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewMyShipments() {
        ConsoleUtil.printHeader("My Shipments");
        List<Shipment> shipments = shippingService.getMyShipments();
        if (shipments.isEmpty()) {
            System.out.println("  No shipments found.");
        } else {
            shipments.forEach(System.out::println);
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void updateStatus() {
        ConsoleUtil.printHeader("Update Shipment Status");
        Long shipmentId = (long) ConsoleUtil.readPositiveInt("Enter Shipment ID");

        System.out.println("\n  Select new status:");
        System.out.println("  1. PROCESSING");
        System.out.println("  2. DISPATCHED");
        System.out.println("  3. IN_TRANSIT");
        System.out.println("  4. OUT_FOR_DELIVERY");
        System.out.println("  5. DELIVERED");
        System.out.println("  6. RETURNED");

        int choice = ConsoleUtil.readMenuChoice();
        ShipmentStatus status = switch (choice) {
            case 1 -> ShipmentStatus.PROCESSING;
            case 2 -> ShipmentStatus.DISPATCHED;
            case 3 -> ShipmentStatus.IN_TRANSIT;
            case 4 -> ShipmentStatus.OUT_FOR_DELIVERY;
            case 5 -> ShipmentStatus.DELIVERED;
            case 6 -> ShipmentStatus.RETURNED;
            default -> throw new AppException("Invalid status choice.");
        };

        shippingService.updateShipmentStatus(shipmentId, status);
        ConsoleUtil.printSuccess("Shipment #" + shipmentId + " updated to: " + status);
        ConsoleUtil.pressEnterToContinue();
    }

    private void updateTracking() {
        ConsoleUtil.printHeader("Update Tracking Details");
        Long shipmentId    = (long) ConsoleUtil.readPositiveInt("Enter Shipment ID");
        String trackingNum = ConsoleUtil.readString("Enter Tracking Number");
        String carrier     = ConsoleUtil.readString("Enter Carrier Name (e.g. BlueDart, DTDC)");

        shippingService.updateTracking(shipmentId, trackingNum, carrier);
        ConsoleUtil.printSuccess("Tracking details updated for Shipment #" + shipmentId);
        ConsoleUtil.pressEnterToContinue();
    }
}
