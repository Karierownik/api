package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import io.github.perplexhub.rsql.RSQLJPASupport;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;

import java.util.List;

@Repository
@Transactional(readOnly = true, transactionManager = "moopTransactionManager")
public class TechnologyRepositoryImpl implements TechnologyRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Technology> findTechnologiesGroupedBySpecialisations(String filter, Pageable pageable) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Technology> cq = cb.createQuery(Technology.class);
        Root<Technology> root = cq.from(Technology.class);

        Join<Object, Object> jobOffer = root.join("jobOffers", JoinType.INNER);
        Join<Object, Object> specialisation = jobOffer.join("specialisation", JoinType.INNER);

        // Apply RSQL filter if provided
        Specification<Technology> spec = RSQLJPASupport.toSpecification(filter);
        Predicate predicate = (spec == null)
                ? cb.conjunction()
                : spec.toPredicate(root, cq, cb);

        cq.select(root).where(predicate).groupBy(root.get("id"));

        // Apply sorting
        if (pageable.getSort().isSorted()) {
            List<Order> orders = pageable.getSort().stream()
                    .map(order -> order.isAscending()
                            ? cb.asc(root.get(order.getProperty()))
                            : cb.desc(root.get(order.getProperty())))
                    .toList();
            cq.orderBy(orders);
        }

        TypedQuery<Technology> query = entityManager.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<Technology> results = query.getResultList();

        // Count query with distinct
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Technology> countRoot = countQuery.from(Technology.class);
        Join<Object, Object> countJoin1 = countRoot.join("jobOffers", JoinType.INNER);
        Join<Object, Object> countJoin2 = countJoin1.join("specialisation", JoinType.INNER);

        Predicate countPredicate = (spec == null)
                ? cb.conjunction()
                : spec.toPredicate(countRoot, countQuery, cb);
        countQuery.select(cb.countDistinct(countRoot.get("id"))).where(countPredicate);

        Long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(results, pageable, total);
    }

}
