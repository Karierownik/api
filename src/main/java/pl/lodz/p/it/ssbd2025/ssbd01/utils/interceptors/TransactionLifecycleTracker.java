package pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors;

import lombok.Getter;
import lombok.Setter;
import org.springframework.transaction.support.TransactionSynchronization;

@Getter
@Setter
public class TransactionLifecycleTracker implements TransactionSynchronization {

    int status;

    @Override
    public void afterCompletion(int status) {
        this.status = status;
    }
}
