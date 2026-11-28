package cn.scuec.icpc.service;

import cn.scuec.icpc.common.BaseEntity;
import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.PageResult;
import cn.scuec.icpc.entity.Member;
import cn.scuec.icpc.entity.Notification;
import cn.scuec.icpc.repository.BaseRepository;
import cn.scuec.icpc.security.Role;
import cn.scuec.icpc.security.SessionUser;
import cn.scuec.icpc.security.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GenericCrudService {

    private final EntityRegistry registry;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    private static final Set<String> RESERVED = Set.of("page", "size", "sort", "keyword", "order", "all");

    public PageResult<?> list(String key, Map<String, String> params) {
        EntityRegistry.Meta meta = registry.get(key);
        int page = intParam(params, "page", 1, 1, 100000);
        int size = intParam(params, "size", 15, 1, 500);
        String keyword = params.get("keyword");
        boolean all = "true".equals(params.get("all"));
        if (all) size = 1000;

        Map<String, String> filters = new LinkedHashMap<>(params);
        filters.keySet().removeAll(RESERVED);

        Specification<BaseEntity> spec = buildSpec(meta, keyword, filters);
        Sort sort = parseSort(meta, params.get("sort"));
        PageRequest pr = PageRequest.of(page - 1, size, sort);
        Page<BaseEntity> result = registry.repository(meta).findAll(spec, pr);
        List<?> items = result.getContent();
        if (meta.getType().equals(Member.class)) {
            items = maskMembers(items);
        }
        return PageResult.of(items, result.getTotalElements(), page, size);
    }

    public BaseEntity get(String key, Long id) {
        EntityRegistry.Meta meta = registry.get(key);
        BaseEntity entity = registry.repository(meta).findById(id)
                .orElseThrow(() -> new BusinessException("记录不存在或已被删除"));
        if (meta.getType().equals(Notification.class)) {
            assertOwnMessage((Notification) entity);
        }
        if (meta.getType().equals(Member.class)) {
            List<?> masked = maskMembers(List.of(entity));
            return (BaseEntity) masked.get(0);
        }
        return entity;
    }

    @Transactional
    public BaseEntity create(String key, Map<String, Object> body) {
        EntityRegistry.Meta meta = registry.get(key);
        assertWritable(meta);
        BaseEntity entity = objectMapper.convertValue(body, meta.getType());
        entity.setId(null);
        entity.setCreatedAt(null);
        entity.setUpdatedAt(null);
        entity.setCreatedBy(null);
        if (entity instanceof Notification n) {
            SessionUser user = UserContext.require();
            if (n.getRecipientId() == null) n.setRecipientId(user.getMemberId());
            if (n.getRecipientId() == null) throw new BusinessException("请指定消息接收人");
        }
        validate(entity);
        return registry.repository(meta).save(entity);
    }

    @Transactional
    public BaseEntity update(String key, Long id, Map<String, Object> body) {
        EntityRegistry.Meta meta = registry.get(key);
        assertWritable(meta);
        BaseEntity existing = registry.repository(meta).findById(id)
                .orElseThrow(() -> new BusinessException("记录不存在或已被删除"));
        if (existing instanceof Notification n) {
            assertOwnMessage(n);
            body.remove("recipientId");
            body.remove("readFlag");
        }
        BaseEntity incoming = objectMapper.convertValue(body, meta.getType());
        incoming.setId(existing.getId());
        incoming.setCreatedAt(existing.getCreatedAt());
        incoming.setCreatedBy(existing.getCreatedBy());
        incoming.setUpdatedAt(existing.getUpdatedAt());
        validate(incoming);
        return registry.repository(meta).save(incoming);
    }

    @Transactional
    public void delete(String key, Long id) {
        EntityRegistry.Meta meta = registry.get(key);
        assertWritable(meta);
        BaseEntity existing = registry.repository(meta).findById(id)
                .orElseThrow(() -> new BusinessException("记录不存在或已被删除"));
        if (existing instanceof Notification n) assertOwnMessage(n);
        try {
            registry.repository(meta).delete(existing);
        } catch (Exception e) {
            throw new BusinessException("删除失败：该记录已被其他业务引用");
        }
    }

    private void assertWritable(EntityRegistry.Meta meta) {
        if (meta.isReadOnly()) throw new BusinessException("该数据为只读，不允许直接修改");
        SessionUser user = UserContext.require();
        if (meta.getType().equals(Notification.class)) return;
        if (meta.getType().equals(Member.class) && !(user.getRole() != null && user.getRole().isManager())
                && user.getRole() != Role.ADMIN && user.getRole() != Role.STAFF) {
            throw new BusinessException("无权修改会员档案");
        }
    }

    private void assertOwnMessage(Notification n) {
        SessionUser user = UserContext.require();
        if (user.getRole() == Role.ADMIN) return;
        if (n.getRecipientId() != null && !n.getRecipientId().equals(user.getMemberId())) {
            throw new BusinessException("无权访问他人的消息");
        }
    }

    private List<?> maskMembers(List<?> items) {
        SessionUser user = UserContext.require();
        Role role = user.getRole();
        if (role == Role.ADMIN || (role != null && role.isManager()) || role == Role.STAFF || role == Role.ADVISOR) {
            return items;
        }
        List<Member> out = new ArrayList<>();
        for (Object o : items) {
            if (o instanceof Member m) {
                Member copy = new Member();
                copy.setId(m.getId());
                copy.setStudentNo(m.getStudentNo());
                copy.setName(m.getName());
                copy.setGender(m.getGender());
                copy.setGrade(m.getGrade());
                copy.setMajor(m.getMajor());
                copy.setClassName(m.getClassName());
                copy.setMemberType(m.getMemberType());
                copy.setDepartmentId(m.getDepartmentId());
                copy.setAssessmentStatus(m.getAssessmentStatus());
                copy.setStatus(m.getStatus());
                copy.setSkills(m.getSkills());
                copy.setJoinDate(m.getJoinDate());
                out.add(copy);
            }
        }
        return out;
    }

    private Specification<BaseEntity> buildSpec(EntityRegistry.Meta meta, String keyword, Map<String, String> filters) {
        Class<?> type = meta.getType();
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            for (Map.Entry<String, String> e : filters.entrySet()) {
                if (e.getValue() == null || e.getValue().isBlank()) continue;
                Field field = findField(type, e.getKey());
                if (field == null) continue;
                Object value = convert(field.getType(), e.getValue());
                if (value == null) continue;
                predicates.add(cb.equal(root.get(e.getKey()), value));
            }
            if (keyword != null && !keyword.isBlank() && meta.getSearchFields().length > 0) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                List<Predicate> ors = new ArrayList<>();
                for (String f : meta.getSearchFields()) {
                    if (findField(type, f) != null) {
                        ors.add(cb.like(cb.lower(root.get(f).as(String.class)), like));
                    }
                }
                if (!ors.isEmpty()) predicates.add(cb.or(ors.toArray(Predicate[]::new)));
            }
            if (meta.getType().equals(Notification.class)) {
                SessionUser user = UserContext.require();
                if (user.getRole() != Role.ADMIN) {
                    if (user.getMemberId() == null) {
                        predicates.add(cb.isNull(root.get("recipientId")));
                    } else {
                        predicates.add(cb.equal(root.get("recipientId"), user.getMemberId()));
                    }
                }
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private Sort parseSort(EntityRegistry.Meta meta, String sortParam) {
        if (sortParam == null || sortParam.isBlank()) return Sort.by(Sort.Direction.DESC, "id");
        String[] parts = sortParam.split(",");
        String field = parts[0].trim();
        if (findField(meta.getType(), field) == null) return Sort.by(Sort.Direction.DESC, "id");
        Sort.Direction dir = parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim())
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(dir, field);
    }

    private int intParam(Map<String, String> params, String key, int def, int min, int max) {
        try {
            int v = Integer.parseInt(params.getOrDefault(key, String.valueOf(def)));
            return Math.max(min, Math.min(max, v));
        } catch (Exception e) {
            return def;
        }
    }

    private void validate(BaseEntity entity) {
        Set<ConstraintViolation<BaseEntity>> violations = validator.validate(entity);
        if (!violations.isEmpty()) {
            throw new BusinessException(violations.iterator().next().getMessage());
        }
    }

    private Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                Field f = current.getDeclaredField(name);
                return f;
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }

    private Object convert(Class<?> target, String raw) {
        try {
            if (target == String.class) return raw;
            if (target == Long.class || target == long.class) return Long.parseLong(raw);
            if (target == Integer.class || target == int.class) return Integer.parseInt(raw);
            if (target == Boolean.class || target == boolean.class) return Boolean.parseBoolean(raw);
            if (target == BigDecimal.class) return new BigDecimal(raw);
            if (target == LocalDate.class) return LocalDate.parse(raw.substring(0, 10));
            if (target == LocalDateTime.class) {
                String s = raw.replace(" ", "T");
                if (s.length() == 10) s += "T00:00:00";
                return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
