package com.aurevita.api.security;

import com.aurevita.api.common.exception.ForbiddenException;
import com.aurevita.api.modules.director.entity.Director;
import com.aurevita.api.modules.director.repository.DirectorRepository;
import com.aurevita.api.modules.distributor.entity.Distributor;
import com.aurevita.api.modules.distributor.repository.DistributorRepository;
import com.aurevita.api.modules.movement.entity.Movement;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MovementScopeService {

    private final DistributorRepository distributorRepository;
    private final DirectorRepository directorRepository;

    public Specification<Movement> scopeSpec() {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || "ADMIN".equals(user.getType())) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> scopePredicate(user, root, query, cb);
    }

    public void assertCanAccess(Movement movement) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        if (user == null || "ADMIN".equals(user.getType())) {
            return;
        }
        if (!matches(user, movement)) {
            throw new ForbiddenException("Movimentação fora do seu escopo de acesso");
        }
    }

    private Predicate scopePredicate(CustomUserDetails user, Root<Movement> root,
                                     jakarta.persistence.criteria.CriteriaQuery<?> query,
                                     jakarta.persistence.criteria.CriteriaBuilder cb) {
        return switch (user.getType()) {
            case "REPRESENTANT" -> user.getIdRepresentant() != null
                    ? cb.equal(root.get("idRepresentant"), user.getIdRepresentant())
                    : cb.disjunction();
            case "DISTRIBUTOR" -> user.getIdDistributor() != null
                    ? cb.equal(root.get("idDistributor"), user.getIdDistributor())
                    : cb.disjunction();
            case "DIRECTOR" -> distributorIdsSubquery(user.getIdDirector(), null, root, query, cb);
            case "SENIOR" -> distributorIdsSubquery(null, user.getIdSeniorDirector(), root, query, cb);
            default -> cb.disjunction();
        };
    }

    private Predicate distributorIdsSubquery(Long idDirector, Long idSeniorDirector,
                                           Root<Movement> root,
                                           jakarta.persistence.criteria.CriteriaQuery<?> query,
                                           jakarta.persistence.criteria.CriteriaBuilder cb) {
        Subquery<Long> sq = query.subquery(Long.class);
        Root<Distributor> distRoot = sq.from(Distributor.class);
        sq.select(distRoot.get("id"));

        if (idDirector != null) {
            sq.where(cb.equal(distRoot.get("idDirector"), idDirector));
        } else if (idSeniorDirector != null) {
            Subquery<Long> dirSq = query.subquery(Long.class);
            Root<Director> dirRoot = dirSq.from(Director.class);
            dirSq.select(dirRoot.get("id"));
            dirSq.where(cb.equal(dirRoot.get("idSeniorDirector"), idSeniorDirector));
            sq.where(distRoot.get("idDirector").in(dirSq));
        } else {
            return cb.disjunction();
        }
        return root.get("idDistributor").in(sq);
    }

    private boolean matches(CustomUserDetails user, Movement movement) {
        if (movement == null) {
            return false;
        }
        return switch (user.getType()) {
            case "REPRESENTANT" -> user.getIdRepresentant() != null
                    && user.getIdRepresentant().equals(movement.getIdRepresentant());
            case "DISTRIBUTOR" -> user.getIdDistributor() != null
                    && user.getIdDistributor().equals(movement.getIdDistributor());
            case "DIRECTOR" -> movement.getIdDistributor() != null
                    && user.getIdDirector() != null
                    && distributorRepository.findById(movement.getIdDistributor())
                    .map(d -> user.getIdDirector().equals(d.getIdDirector()))
                    .orElse(false);
            case "SENIOR" -> movement.getIdDistributor() != null
                    && user.getIdSeniorDirector() != null
                    && distributorRepository.findById(movement.getIdDistributor())
                    .flatMap(d -> directorRepository.findById(d.getIdDirector()))
                    .map(dir -> user.getIdSeniorDirector().equals(dir.getIdSeniorDirector()))
                    .orElse(false);
            case "ADMIN" -> true;
            default -> false;
        };
    }
}
