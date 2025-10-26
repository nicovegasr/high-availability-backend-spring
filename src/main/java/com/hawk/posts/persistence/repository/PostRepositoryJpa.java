package com.hawk.posts.persistence.repository;

import java.time.OffsetDateTime;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.util.StringUtils;

import com.hawk.posts.persistence.entity.PostEntity;

import jakarta.persistence.criteria.Order;

public interface PostRepositoryJpa extends JpaRepository<PostEntity, Long>, JpaSpecificationExecutor<PostEntity> {

    interface Spec {
        static Specification<PostEntity> withSorting(String sort, String order) {
            return (root, query, cb) -> {
                if (StringUtils.hasText(sort)) {
                    Order orderBy = "desc".equalsIgnoreCase(order)
                            ? cb.desc(root.get(sort))
                            : cb.asc(root.get(sort));
                    query.orderBy(orderBy);
                }
                return cb.conjunction();
            };
        }

        static Specification<PostEntity> createdBetween(OffsetDateTime from, OffsetDateTime to) {
            return (root, query, cb) -> {
                if (from == null && to == null) {
                    return cb.conjunction();
                } else if (from == null) {
                    return cb.lessThanOrEqualTo(root.get("createdAt"), to);
                } else if (to == null) {
                    return cb.greaterThanOrEqualTo(root.get("createdAt"), from);
                } else {
                    return cb.between(root.get("createdAt"), from, to);
                }
            };
        }

        static Specification<PostEntity> minLikes(Long minLikes) {
            return (root, query, cb) -> {
                if (minLikes == null) {
                    return cb.conjunction();
                }
                return cb.greaterThanOrEqualTo(root.get("likes"), minLikes);
            };
        }

        static Specification<PostEntity> titleContains(String title) {
            return (root, query, cb) -> {
                if (!StringUtils.hasText(title)) {
                    return cb.conjunction();
                }
                return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
            };
        }
    }
}
