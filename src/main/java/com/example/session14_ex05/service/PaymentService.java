package com.example.session14_ex05.service;


import com.example.session14_ex05.model.*;
import com.example.session14_ex05.repository.OrderRepository;
import com.example.session14_ex05.repository.ProductRepository;
import com.example.session14_ex05.repository.UserRepository;
import com.example.session14_ex05.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PaymentService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public PaymentService(UserRepository userRepository,
                          WalletRepository walletRepository,
                          ProductRepository productRepository,
                          OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public String rechargeWallet(String username, double amount) {
        if (amount <= 0) {
            return "So tien nap phai lon hon 0";
        }

        User user = userRepository.findByUsername(username);
        if (user == null) {
            return "Khong tim thay nguoi dung";
        }

        Wallet wallet = walletRepository.findByUserId(user.getId());
        wallet.setBalance(wallet.getBalance() + amount);
        walletRepository.update(wallet);

        return "Nap tien thanh cong! So du hien tai: " + wallet.getBalance();
    }

    @Transactional
    public String processMultiVendorPayment(String username, Map<Long, Integer> cartItems) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            return "Khong tim thay nguoi dung";
        }

        Wallet wallet = walletRepository.findByUserId(user.getId());

        List<Product> productsToBuy = new ArrayList<>();
        double totalAmount = 0;

        for (Map.Entry<Long, Integer> entry : cartItems.entrySet()) {
            Long productId = entry.getKey();
            Integer quantity = entry.getValue();

            Product product = productRepository.findById(productId);

            if (product == null) {
                return "San pham ID " + productId + " khong ton tai";
            }

            if (product.getStock() < quantity) {
                return "San pham " + product.getName() + " chi con " + product.getStock() + " san pham";
            }

            productsToBuy.add(product);
            totalAmount += product.getPrice() * quantity;
        }

        if (wallet.getBalance() < totalAmount) {
            return "So du khong du. Can: " + totalAmount + ", Co: " + wallet.getBalance();
        }

        wallet.setBalance(wallet.getBalance() - totalAmount);
        walletRepository.update(wallet);

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());

        Map<Vendor, Double> vendorAmounts = new HashMap<>();

        for (Product product : productsToBuy) {
            Integer quantity = cartItems.get(product.getId());
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setVendor(product.getVendor());
            detail.setQuantity(quantity);
            detail.setPrice(product.getPrice() * quantity);
            detail.setVendorStatus("PENDING");
            order.getOrderDetails().add(detail);

            vendorAmounts.merge(product.getVendor(), product.getPrice() * quantity, Double::sum);
        }

        for (OrderDetail detail : order.getOrderDetails()) {
            Product product = detail.getProduct();
            product.setStock(product.getStock() - detail.getQuantity());
            productRepository.update(product);
            detail.setVendorStatus("SUCCESS");
        }

        order.setStatus("COMPLETED");
        orderRepository.save(order);

        StringBuilder result = new StringBuilder("\n=== KET QUA THANH TOAN ===\n");
        result.append("Thanh cong cho cac nha cung cap:\n");
        for (Map.Entry<Vendor, Double> entry : vendorAmounts.entrySet()) {
            result.append("- ").append(entry.getKey().getName())
                    .append(": ").append(entry.getValue()).append(" VND\n");
        }
        result.append("\nTong tien: ").append(totalAmount).append(" VND\n");
        result.append("So du con lai: ").append(wallet.getBalance()).append(" VND");

        return result.toString();
    }

    public String getRevenueStats() {
        List<Product> products = productRepository.findAll();

        Map<Vendor, Integer> soldByVendor = new HashMap<>();
        double totalRevenue = 0;

        for (Product product : products) {
            int sold = 100 - product.getStock();
            if (sold > 0) {
                double revenue = sold * product.getPrice();
                totalRevenue += revenue;
                soldByVendor.merge(product.getVendor(), sold, Integer::sum);
            }
        }

        StringBuilder stats = new StringBuilder("\n=== THONG KE DOANH THU ===\n");
        stats.append(String.format("Tong doanh thu: %.0f VND\n", totalRevenue));
        stats.append("\nTheo nha cung cap:\n");

        for (Map.Entry<Vendor, Integer> entry : soldByVendor.entrySet()) {
            stats.append("- ").append(entry.getKey().getName())
                    .append(": ").append(entry.getValue()).append(" san pham\n");
        }

        return stats.toString();
    }
}