package backend.backend.service;

import backend.backend.dto.response.DatDichVuResponse;
import backend.backend.dto.response.PaymentDetailsResponse;
import backend.backend.model.*;
import backend.backend.repository.DatDichVuRepository;
import backend.backend.repository.DatPhongRepository;
import backend.backend.repository.KhachHangRepository;
import backend.backend.repository.ThanhToanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ThanhToanService {
    @Autowired
    private ThanhToanRepository thanhToanRepository;

    @Autowired
    private DatPhongRepository datPhongRepository;

    @Autowired
    private DatDichVuRepository datDichVuRepository;
    @Autowired
    private KhachHangRepository khachHangRepository;

    public PaymentDetailsResponse getPaymentDetails(Integer maDatPhong) {
        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new RuntimeException("Đặt phòng không tồn tại"));

        // Get room details
        Phong phong = datPhong.getPhong();
        BigDecimal giaPhong = phong.getGia();

        // Calculate rental duration in days
        LocalDate checkInDate = datPhong.getNgayDen().toLocalDate();
        LocalDate checkOutDate = datPhong.getNgayDi().toLocalDate();
        long rentDays = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if(rentDays < 1){
            rentDays = 1;
        }
        BigDecimal roomCost = giaPhong.multiply(new BigDecimal(rentDays));

        // Get service details
        List<DatDichVu> datDichVuList = datDichVuRepository.findByDatPhong(datPhong);
        List<DatDichVuResponse> serviceItems = new ArrayList<>();
        BigDecimal serviceCost = BigDecimal.ZERO;

        for (DatDichVu datDichVu : datDichVuList) {
            DichVu dichVu = datDichVu.getDichVu();
            int soLuong = datDichVu.getSoLuong();
            BigDecimal giaDichVu = dichVu.getGia();
            BigDecimal serviceFee = giaDichVu.multiply(BigDecimal.valueOf(soLuong));

            DatDichVuResponse datDichVuResponse = DatDichVuResponse.builder()
                    .maDv(dichVu.getMaDV())
                    .tenDv(dichVu.getTenDV())
                    .gia(giaDichVu)
                    .soLuong(soLuong)
                    .thanhTien(serviceFee)
                    .build();

            serviceItems.add(datDichVuResponse);
            serviceCost = serviceCost.add(serviceFee);
        }


        BigDecimal totalCost = roomCost.add(serviceCost);

        PaymentDetailsResponse responseDTO = PaymentDetailsResponse.builder()
                .maDatPhong(maDatPhong)
                .phongInfo(phong.getTenPhong())
                .giaPhong(giaPhong)
                .soNgayThue(rentDays)
                .tongTienPhong(roomCost)
                .dichVuList(serviceItems)
                .tongTienDichVu(serviceCost)
                .tongTienThanhToan(totalCost)
                .build();

        return responseDTO;
    }
    public void updateMaKhachHang(Integer maThanhToan, Integer maKhachHangMoi) {
        ThanhToan thanhToan = thanhToanRepository.findById(maThanhToan)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thanh toán với mã: " + maThanhToan));
        KhachHang khachHang = khachHangRepository.findByMaKH(maKhachHangMoi)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khách hàng với mã: " + maKhachHangMoi));
        thanhToan.setKhachHang(khachHang);
        thanhToanRepository.save(thanhToan);
    }

}
