package com.jagannath.studentmanagementsystem.fees;

import com.jagannath.studentmanagementsystem.exceptions.ResourceAlreadyExistsException;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import com.jagannath.studentmanagementsystem.students.Student;
import com.jagannath.studentmanagementsystem.students.StudentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeeService {

    private final FeeRepository feeRepository;
    private final StudentRepository studentRepository;

    // CREATE FEE
    @Transactional
    public FeeResponseDto createFee(FeeReqDto dto) {

        Student student = studentRepository.findById(dto.studentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with ID: " + dto.studentId()));

        if (feeRepository.existsByStudent_Id(dto.studentId())) {
            throw new ResourceAlreadyExistsException(
                    "Fee record already exists for this student");
        }

        if (dto.totalAmount() == null ||
                dto.totalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Total fee must be greater than zero");
        }

        Fee fee = new Fee();

        fee.setStudent(student);
        fee.setTotalAmount(dto.totalAmount());
        fee.setPaidAmount(BigDecimal.ZERO);
        fee.setDueAmount(dto.totalAmount());

        Fee savedFee = feeRepository.save(fee);

        return FeeResponseDto.from(savedFee);
    }

    // GET ALL FEES
    public List<FeeResponseDto> getAllFees() {

        return feeRepository.findAll()
                .stream()
                .map(FeeResponseDto::from)
                .toList();
    }

    // GET FEE BY ID
    public FeeResponseDto getFeeById(Long id) {

        Fee fee = feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee not found with ID: " + id));

        return FeeResponseDto.from(fee);
    }

    // GET FEE BY STUDENT ID
    public FeeResponseDto getFeeByStudentId(Long studentId) {

        Fee fee = feeRepository.findByStudent_Id(studentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee record not found for student ID: " + studentId));

        return FeeResponseDto.from(fee);
    }

    // UPDATE FEE
    @Transactional
    public FeeResponseDto updateFee(Long id, FeeReqDto dto) {

        Fee fee = feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee not found with ID: " + id));

        if (dto.totalAmount() == null ||
                dto.totalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Total fee must be greater than zero");
        }

        if (dto.totalAmount().compareTo(fee.getPaidAmount()) < 0) {
            throw new IllegalArgumentException(
                    "Total fee cannot be less than paid amount");
        }

        fee.setTotalAmount(dto.totalAmount());
        fee.setDueAmount(dto.totalAmount().subtract(fee.getPaidAmount()));

        Fee updatedFee = feeRepository.save(fee);

        return FeeResponseDto.from(updatedFee);
    }

    // DELETE FEE
    @Transactional
    public void deleteFee(Long id) {

        Fee fee = feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee not found with ID: " + id));

        if (!fee.getPayments().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete fee because payment records exist");
        }

        feeRepository.delete(fee);
    }

    public FeeResponseDto getMyFee(String username) {

        Fee fee = feeRepository.findByStudent_User_Username(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee record not found for student: " + username));

        return FeeResponseDto.from(fee);
    }
}
