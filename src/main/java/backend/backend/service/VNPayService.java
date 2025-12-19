package backend.backend.service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import backend.backend.dto.request.PaymentRequest;
import backend.backend.dto.response.VNPayResponse;
import backend.backend.enums.RoomStatus;
import backend.backend.enums.TrangThaiDatPhong;
import backend.backend.enums.TrangThaiThanhToan;
import backend.backend.model.DatDichVu;
import backend.backend.model.DatPhong;
import backend.backend.model.DichVu;
import backend.backend.model.Phong;
import backend.backend.model.ThanhToan;
import backend.backend.repository.DatDichVuRepository;
import backend.backend.repository.DatPhongRepository;
import backend.backend.repository.PhongRepository;
import backend.backend.repository.ThanhToanRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VNPayService {

    @Value("${vnpay.tmnCode}")
    private String vnp_TmnCode;

    @Value("${vnpay.hashSecret}")
    private String vnp_HashSecret;

    @Value("${vnpay.url}")
    private String vnp_Url;

    @Value("${vnpay.returnUrl}")
    private String vnp_ReturnUrl;

    @Autowired
    private  ThanhToanRepository thanhToanRepository;

    @Autowired
    private DatPhongRepository datPhongRepository;

    @Autowired
    private DatDichVuRepository datDichVuRepository;

    @Autowired
    private PhongRepository phongRepository;

    public String createPayment(PaymentRequest request) throws UnsupportedEncodingException {
        DatPhong datPhong = datPhongRepository.findById(request.getMaDatPhong()).orElseThrow(
                () -> new RuntimeException("Không tìm thấy đặt phòng với ID: " + request.getMaDatPhong()));

        BigDecimal tongTien = calculateTotalAmount(datPhong);

        ThanhToan thanhToan = ThanhToan.builder()
                .datPhong(datPhong)
                .tongTien(tongTien)
                .hinhThuc("VNPAY")
                .trangThai(TrangThaiThanhToan.PENDING)
                .khachHang(datPhong.getKhachHang())
                .thoiGian(LocalDateTime.now())
                .ghiChu(request.getGhiChu())
                .returnUrl(request.getReturnUrl())
                .build();

        thanhToan = thanhToanRepository.save(thanhToan);

        String vnp_Version = "2.1.0";
        String vnp_Command = "pay";
        String vnp_OrderInfo = "Thanh toán đặt phòng " + datPhong.getMaDP();
        String orderType = "billpayment";
        String vnp_IpAddr = request.getIpAddress();
        String vnp_TxnRef = String.valueOf(thanhToan.getMaTT());

        Map<String, String> vnpParams = new HashMap<>();
        vnpParams.put("vnp_Version", vnp_Version);
        vnpParams.put("vnp_Command", vnp_Command);
        vnpParams.put("vnp_TmnCode", vnp_TmnCode);
        vnpParams.put("vnp_Amount", String.valueOf(tongTien.multiply(new BigDecimal(100)).intValue()));
        vnpParams.put("vnp_CurrCode", "VND");

        String vnpCreateDate = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        vnpParams.put("vnp_CreateDate", vnpCreateDate);
        vnpParams.put("vnp_IpAddr", vnp_IpAddr);
        vnpParams.put("vnp_Locale", "vn");
        vnpParams.put("vnp_OrderInfo", vnp_OrderInfo);
        vnpParams.put("vnp_OrderType", orderType);
        vnpParams.put("vnp_ReturnUrl", vnp_ReturnUrl);
        vnpParams.put("vnp_TxnRef", vnp_TxnRef);

        List<String> fieldNames = new ArrayList<>(vnpParams.keySet());
        Collections.sort(fieldNames);

        StringBuilder hashData = new StringBuilder();
        StringBuilder query = new StringBuilder();

        for (String fieldName : fieldNames) {
            if(!fieldName.isEmpty()){
                String fieldValue = vnpParams.get(fieldName);
                if ((fieldValue != null) && (!fieldValue.isEmpty())) {
                    hashData.append(fieldName).append('=').append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()))
                            .append('&');

                    query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString())).append('=')
                    .append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString())).append('&');
                }
            }
        }

        String queryUrl = query.substring(0, query.length() - 1);
        String vnpSecureHash = hmacSHA512(vnp_HashSecret, hashData.substring(0, hashData.length() - 1));
        queryUrl += "&vnp_SecureHash=" + vnpSecureHash;

        return vnp_Url + "?" + queryUrl;
    }

    private BigDecimal calculateTotalAmount(DatPhong datPhong) {

        Phong phong = datPhong.getPhong();
        BigDecimal giaPhong = phong.getGia();

        LocalDate checkInDate = datPhong.getNgayDen().toLocalDate();
        LocalDate checkOutDate = datPhong.getNgayDi().toLocalDate();
        long rentDays = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if(rentDays < 1){
            rentDays = 1;
        }
        BigDecimal roomCost = giaPhong.multiply(new BigDecimal(rentDays));

        BigDecimal serviceCost = BigDecimal.ZERO;
        List<DatDichVu> datDichVuList = datDichVuRepository.findByDatPhong(datPhong);
        for(DatDichVu datDichVu : datDichVuList){
            DichVu dichVu = datDichVu.getDichVu();
            int soLuong = datDichVu.getSoLuong();
            BigDecimal giaDichVu = dichVu.getGia();
            BigDecimal serviceFee = giaDichVu.multiply(BigDecimal.valueOf(soLuong));
            serviceCost = serviceCost.add(serviceFee);
        }
        return roomCost.add(serviceCost);
    }

    public boolean validatePaymentResponse(Map<String, String> vnpParams){
        String vnpSecureHash = vnpParams.get("vnp_SecureHash");
        vnpParams.remove("vnp_SecureHash");
        vnpParams.remove("vnp_SecureHashType");

        List<String> fieldNames = new ArrayList<>(vnpParams.keySet());
        Collections.sort(fieldNames);

        StringBuilder hashData = new StringBuilder();
        for(String field : fieldNames){
            if(!field.isEmpty()){
                String fieldValue = vnpParams.get(field);
                if((fieldValue != null) && (!fieldValue.isEmpty())){
                    hashData.append(field).append('=').append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII)).append('&');
                }
            }
        }

        String hashDataStr = hashData.substring(0, hashData.length() - 1);
        String calculatedHash = hmacSHA512(vnp_HashSecret, hashDataStr);

        return calculatedHash.equals(vnpSecureHash);
    }


    public String processPaymentResponse(VNPayResponse response) {
        Integer maTT = Integer.parseInt(response.getVnpTxnRef());

        ThanhToan thanhToan = thanhToanRepository.findById(maTT).orElseThrow(
                () -> new RuntimeException("Không tìm thấy thanh toán với ID: " + maTT));

        DatPhong datPhong = thanhToan.getDatPhong();
        Integer bookingId = datPhong.getMaDP();

        if ("00".equals(response.getVnpResponseCode())){
            thanhToan.setTrangThai(TrangThaiThanhToan.COMPLETED);
            thanhToan.setPaymentId(response.getVnpBankTranNo());
            // Store bank code separately, not in transactionId (which might contain your returnUrl)
            thanhToan.setTransactionId(response.getVnpBankCode());

           // datPhong.setTrangThai(TrangThaiDatPhong.CONFIRMED);

            Phong phong = datPhong.getPhong();
            phong.setTinhTrang(RoomStatus.BOOKED);

            phongRepository.save(phong);
            datPhongRepository.save(datPhong);
        } else {
            thanhToan.setTrangThai(TrangThaiThanhToan.FAILED);
        }
        thanhToanRepository.save(thanhToan);

        return bookingId.toString();
    }

    private String hmacSHA512(String key, String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(), "HmacSHA512");
            hmac.init(secretKeySpec);
            byte[] hmacData = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return byteArrayToHexString(hmacData);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate HMAC SHA-512", e);
        }
    }

    private String byteArrayToHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

}
