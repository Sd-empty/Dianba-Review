package com.example.springboot101.service;

import com.example.springboot101.entity.*;
import com.example.springboot101.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 电子券码服务实现
 * <p>
 * 处理券码生成、二维码生成等核心业务
 * </p>
 *
 * @author YourName
 */
@Service
public class VoucherService {

    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private OrderRepository orderRepository;
    //@Autowired
    //private QRCodeUtil qrCodeUtil;

    /**
     * 生成电子券码
     * @param orderId 关联订单ID
     * @return 包含二维码的券码实体
     * @throws IllegalArgumentException 当订单无效时抛出
     */
    @Transactional
    public Voucher generateVoucher(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("无效订单"));

        Voucher voucher = new Voucher();
        voucher.setOrderId(orderId);
        voucher.setCode(generate16DigitCode()); // 替换为本地生成方法
        // voucher.setQrCode(qrCodeUtil.generateQRCode(voucher.getCode()));
        voucher.setStatus(VoucherStatus.UNUSED);
        return voucherRepository.save(voucher);
    }

    // 新增本地生成16位数字字符串的方法
    private String generate16DigitCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append((int) (Math.random() * 10));
        }
        return sb.toString();
    }

    /**
     * 查询订单关联券码
     * @param userId 用户ID
     * @param orderId 订单ID
     * @return 券码详情
     * @throws SecurityException 当订单不属于用户时抛出
     */
    public Voucher getVoucherByOrder(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUserId().equals(userId))
                .orElseThrow(SecurityException::new);
        return voucherRepository.findByOrderId(orderId).getFirst();
    }
}