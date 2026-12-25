package edu.university.dlms.service;

import edu.university.dlms.domain.entity.Fine;
import edu.university.dlms.dto.CirculationDtos.FineDto;
import edu.university.dlms.exception.ApiException;
import edu.university.dlms.repository.FineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class FineService {

    private final FineRepository fineRepository;

    public FineService(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    @Transactional(readOnly = true)
    public List<FineDto> getMemberFines(Long memberId) {
        return fineRepository.findByLoanMemberIdOrderByIdDesc(memberId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<FineDto> getAllUnpaidFines() {
        return fineRepository.findByPaidFalseOrderByIdDesc()
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public FineDto payFine(Long fineId, String receiptNo) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Fine not found"));
        if (fine.isPaid()) {
            throw new ApiException(HttpStatus.CONFLICT, "Fine is already paid");
        }
        fine.setPaid(true);
        fine.setReceiptNo(receiptNo.trim().toUpperCase());
        fine.setPaidAt(Instant.now());
        return toDto(fineRepository.save(fine));
    }

    private FineDto toDto(Fine f) {
        return new FineDto(
                f.getId(),
                f.getLoan().getId(),
                f.getLoan().getCopy().getAccessionNo(),
                f.getLoan().getCopy().getBook().getTitle(),
                f.getLoan().getMember().getName(),
                f.getLoan().getMember().getCollegeId(),
                f.getAmount(),
                f.getReason(),
                f.isPaid(),
                f.getReceiptNo(),
                f.getPaidAt()
        );
    }
}
