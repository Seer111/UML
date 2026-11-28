package cn.scuec.icpc.service;

import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.Params;
import cn.scuec.icpc.entity.FinanceRecord;
import cn.scuec.icpc.repository.FinanceRecordRepository;
import cn.scuec.icpc.security.Role;
import cn.scuec.icpc.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FinanceService {

    private static final BigDecimal DOUBLE_APPROVAL_LINE = new BigDecimal("500");

    private final FinanceRecordRepository repo;

    @Transactional
    public FinanceRecord create(Map<String, Object> body) {
        BigDecimal amount = Params.dec(body, "amount");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("金额必须大于 0");
        }
        FinanceRecord r = new FinanceRecord();
        r.setType(Params.str(body, "type", "EXPENSE"));
        r.setCategory(Params.str(body, "category", "OTHER"));
        r.setAmount(amount);
        r.setOccurDate(Params.date(body, "occurDate") == null ? LocalDate.now() : Params.date(body, "occurDate"));
        r.setCounterparty(Params.str(body, "counterparty"));
        r.setDescription(Params.str(body, "description"));
        r.setVoucherUrl(Params.str(body, "voucherUrl"));
        r.setSemester(Params.str(body, "semester", currentSemester()));
        r.setNote(Params.str(body, "note"));
        boolean doubleApproval = amount.compareTo(DOUBLE_APPROVAL_LINE) > 0;
        r.setRequiresDoubleApproval(doubleApproval);
        r.setPresidentApproved(false);
        r.setAdvisorApproved(false);
        r.setFinanceApproved(false);
        r.setApprovalStatus("PENDING");
        return repo.save(r);
    }

    @Transactional
    public FinanceRecord approve(Long id, Map<String, Object> body) {
        FinanceRecord r = repo.findById(id).orElseThrow(() -> new BusinessException("财务记录不存在"));
        if ("APPROVED".equals(r.getApprovalStatus())) throw new BusinessException("该笔财务已审批完成");
        if ("REJECTED".equals(r.getApprovalStatus())) throw new BusinessException("该笔财务已被驳回");
        Role role = UserContext.role();
        String step = Params.str(body, "step", "PRESIDENT").toUpperCase(Locale.ROOT);
        String name = UserContext.get() == null ? "system" : UserContext.get().getRealName();
        switch (step) {
            case "REJECT" -> {
                r.setApprovalStatus("REJECTED");
                r.setNote(appendNote(r.getNote(), "驳回：" + Params.str(body, "comment", "不符合报销规定")));
                r.setApprover(name);
                return repo.save(r);
            }
            case "PRESIDENT" -> {
                if (role != Role.PRESIDENT && role != Role.VICE_PRESIDENT && role != Role.ADMIN) {
                    throw new BusinessException("仅会长/副会长可执行会长审批");
                }
                r.setPresidentApproved(true);
            }
            case "ADVISOR" -> {
                if (role != Role.ADVISOR && role != Role.ADMIN) {
                    throw new BusinessException("仅指导老师可执行指导老师审批");
                }
                r.setAdvisorApproved(true);
            }
            case "FINANCE" -> {
                if (role != Role.ADMIN && role != Role.PRESIDENT && role != Role.VICE_PRESIDENT) {
                    throw new BusinessException("仅会长层或系统管理员可执行财务复核");
                }
                r.setFinanceApproved(true);
            }
            default -> throw new BusinessException("未知审批环节：" + step);
        }
        boolean approved = r.getRequiresDoubleApproval()
                ? Boolean.TRUE.equals(r.getPresidentApproved()) && Boolean.TRUE.equals(r.getAdvisorApproved())
                : Boolean.TRUE.equals(r.getPresidentApproved()) || Boolean.TRUE.equals(r.getFinanceApproved());
        r.setApprovalStatus(approved ? "APPROVED" : "PARTIAL");
        r.setApprover(name);
        r.setNote(appendNote(r.getNote(), "审批：" + step + " by " + name));
        return repo.save(r);
    }

    @Transactional
    public FinanceRecord publicize(Long id) {
        FinanceRecord r = repo.findById(id).orElseThrow(() -> new BusinessException("财务记录不存在"));
        if (!"APPROVED".equals(r.getApprovalStatus())) throw new BusinessException("仅已审批通过的财务可公示");
        r.setPublicUntil(LocalDate.now().plusDays(5));
        return repo.save(r);
    }

    public Map<String, Object> semesterReport(String semester) {
        String term = semester == null || semester.isBlank() ? currentSemester() : semester;
        List<FinanceRecord> records = new ArrayList<>();
        for (FinanceRecord r : repo.findAll()) {
            if (term.equals(r.getSemester())) records.add(r);
        }
        records.sort(Comparator.comparing(FinanceRecord::getOccurDate, Comparator.nullsLast(Comparator.reverseOrder())));
        BigDecimal income = BigDecimal.ZERO, expense = BigDecimal.ZERO;
        Map<String, BigDecimal> categories = new LinkedHashMap<>();
        for (FinanceRecord r : records) {
            BigDecimal amt = r.getAmount() == null ? BigDecimal.ZERO : r.getAmount();
            boolean approved = "APPROVED".equals(r.getApprovalStatus());
            if ("INCOME".equals(r.getType())) income = income.add(amt);
            else expense = expense.add(amt);
            if (approved) {
                String cat = r.getCategory() == null ? "OTHER" : r.getCategory();
                categories.merge(cat, amt, BigDecimal::add);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("semester", term);
        out.put("income", income);
        out.put("expense", expense);
        out.put("balance", income.subtract(expense));
        out.put("pendingCount", records.stream().filter(r -> "PENDING".equals(r.getApprovalStatus()) || "PARTIAL".equals(r.getApprovalStatus())).count());
        out.put("categories", categories);
        out.put("records", records);
        return out;
    }

    public List<FinanceRecord> pendingApprovals() {
        return repo.findAll().stream()
                .filter(r -> "PENDING".equals(r.getApprovalStatus()) || "PARTIAL".equals(r.getApprovalStatus()))
                .sorted(Comparator.comparing(FinanceRecord::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public static String currentSemester() {
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int month = now.getMonthValue();
        if (month >= 9) return year + "-" + (year + 1) + "-1";
        if (month <= 1) return (year - 1) + "-" + year + "-1";
        return (year - 1) + "-" + year + "-2";
    }

    private String appendNote(String old, String add) {
        if (old == null || old.isBlank()) return add;
        return old + "；" + add;
    }
}
