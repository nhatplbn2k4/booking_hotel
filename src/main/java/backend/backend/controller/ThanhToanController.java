package backend.backend.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.backend.dto.request.PaymentRequest;
import backend.backend.dto.response.PaymentDetailsResponse;
import backend.backend.dto.response.VNPayResponse;
import backend.backend.model.ThanhToan;
import backend.backend.repository.ThanhToanRepository;
import backend.backend.service.ThanhToanService;
import backend.backend.service.VNPayService;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/payment")
public class ThanhToanController {
    @Autowired
    private VNPayService vnpayService;

    @Autowired
    private ThanhToanService thanhToanService;
    
    @Autowired
    private ThanhToanRepository thanhToanRepository;


    @PostMapping("/create-payment")
    public ResponseEntity<Map<String, String>> createPayment(
            @RequestBody PaymentRequest paymentRequest,
            HttpServletRequest request) {
        try{
            paymentRequest.setIpAddress(getClientIp(request));
            String paymentUrl = vnpayService.createPayment(paymentRequest);

            Map<String, String >response = new HashMap<>();
            response.put("paymentUrl", paymentUrl);
            return ResponseEntity.ok(response);

        }catch (Exception e){
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("payment-callback")
    public void paymentCallback(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Map<String, String> vnpParams = new HashMap<>();
        for(Enumeration<String> params = request.getParameterNames(); params.hasMoreElements();){
            String name = params.nextElement();
            String value = request.getParameter(name);
            if(value != null && !value.isEmpty()){
                vnpParams.put(name, value);
            }
        }

        boolean isValidSignature = vnpayService.validatePaymentResponse(vnpParams);
        String bookingId = "";
        String status = "failed";
        String message = "Lỗi trong quá trình thanh toán";
        String redirectUrl = "";

        if(isValidSignature){
            VNPayResponse vnpayResponse = new VNPayResponse();
            vnpayResponse.setVnpTxnRef(vnpParams.get("vnp_TxnRef"));
            vnpayResponse.setVnpAmount(vnpParams.get("vnp_Amount"));
            vnpayResponse.setVnpResponseCode(vnpParams.get("vnp_ResponseCode"));
            vnpayResponse.setVnpTransactionNo(vnpParams.get("vnp_TransactionNo"));
            vnpayResponse.setVnpBankTranNo(vnpParams.get("vnp_BankTranNo"));
            vnpayResponse.setVnpBankCode(vnpParams.get("vnp_BankCode"));
            vnpayResponse.setVnpCardType(vnpParams.get("vnp_CardType"));
            vnpayResponse.setVnpPayDate(vnpParams.get("vnp_PayDate"));

            // Lấy mã thanh toán
            Integer paymentId = Integer.parseInt(vnpayResponse.getVnpTxnRef());

            // Lấy thông tin thanh toán để tìm returnUrl
            try {
                ThanhToan thanhToan = thanhToanRepository.findById(paymentId)
                        .orElseThrow(() -> new RuntimeException("Không tìm thấy thanh toán"));

                // Use the dedicated field for returnUrl
                redirectUrl = thanhToan.getReturnUrl();

                // Process payment
                bookingId = vnpayService.processPaymentResponse(vnpayResponse);

                if("00".equals(vnpayResponse.getVnpResponseCode())){
                    status = "success";
                    message = "Thanh toán thành công";
                } else {
                    status = "failed";
                    message = "Thanh toán không thành công";
                }
            } catch (Exception e) {
                redirectUrl = "http://localhost:4200/customer";
            }
        } else {
            redirectUrl = "http://localhost:4200/payment-result";
        }

        // Add query parameters to the redirect URL
        if (redirectUrl != null && !redirectUrl.isEmpty()) {
            String separator = redirectUrl.contains("?") ? "&" : "?";
            redirectUrl += separator + "status=" + status + "&message=" + URLEncoder.encode(message, "UTF-8") + "&bookingId=" + bookingId;

            // Perform the redirect
            response.sendRedirect(redirectUrl);
        } else {
            // Fallback to default URL
            response.sendRedirect("http://localhost:4200/payment-result?status=" + status + "&message=" + URLEncoder.encode(message, "UTF-8"));
        }
    }
    // Endpoint webhook riêng cho VNPay gọi ngầm
    @PostMapping("/vnpay-ipn")
    public ResponseEntity<String> vnpayIPN(HttpServletRequest request) {
        Map<String, String> vnpParams = new HashMap<>();
        for(Enumeration<String> params = request.getParameterNames(); params.hasMoreElements();){
            String name = params.nextElement();
            String value = request.getParameter(name);
            if(value != null && !value.isEmpty()){
                vnpParams.put(name, value);
            }
        }
        
        boolean isValidSignature = vnpayService.validatePaymentResponse(vnpParams);
        
        if(isValidSignature){
            VNPayResponse vnpayResponse = new VNPayResponse();
            vnpayResponse.setVnpTxnRef(vnpParams.get("vnp_TxnRef"));
            vnpayResponse.setVnpAmount(vnpParams.get("vnp_Amount"));
            vnpayResponse.setVnpResponseCode(vnpParams.get("vnp_ResponseCode"));
            vnpayResponse.setVnpTransactionNo(vnpParams.get("vnp_TransactionNo"));
            vnpayResponse.setVnpBankTranNo(vnpParams.get("vnp_BankTranNo"));
            vnpayResponse.setVnpBankCode(vnpParams.get("vnp_BankCode"));
            vnpayResponse.setVnpCardType(vnpParams.get("vnp_CardType"));
            vnpayResponse.setVnpPayDate(vnpParams.get("vnp_PayDate"));
            
            // Xử lý thanh toán
            vnpayService.processPaymentResponse(vnpayResponse);
            
            return ResponseEntity.ok("OK");
        } else {
            return ResponseEntity.badRequest().body("Invalid signature");
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ipAdress = request.getHeader("X-FORWARDED-FOR");
        if (ipAdress == null) {
            ipAdress = request.getRemoteAddr();
        }
        return ipAdress;
    }
    
    @GetMapping("/payment-details/{maDatPhong}")
    public ResponseEntity<PaymentDetailsResponse> getPaymentDetails(@PathVariable Integer maDatPhong) {
        try {
            return ResponseEntity.ok(thanhToanService.getPaymentDetails(maDatPhong));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    @PostMapping("/update/{maTT}")
    public ResponseEntity<String> updateMaKhachHang(
            @PathVariable Integer maTT,
            @RequestBody Map<String, Integer> requestBody) {
        try {
            Integer maKH = requestBody.get("maKH");
            thanhToanService.updateMaKhachHang(maTT, maKH);
            return ResponseEntity.ok("Cập nhật mã khách hàng thành công.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Lỗi: " + e.getMessage());
        }
    }

}
